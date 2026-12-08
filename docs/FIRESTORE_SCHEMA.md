# FixFinder Firestore Schema

This schema is aligned to the current Android codebase (`models/`, `repository/`, `utils/Constants.java`) and Firestore rules/indexes in this repo.

## Conventions
- Firestore is the source of truth for app data; Firebase Auth holds credentials only (no passwords in Firestore).
- Timestamps use Firestore server timestamps (`@ServerTimestamp` / `FieldValue.serverTimestamp()`).
- `active` soft-delete flag is used where applicable.
- `updatedAt` is maintained on mutable documents.
- Denormalized fields are used for cheap list rendering (names, counts, rating aggregates) and are protected by rules where needed.

## Collections

### `users` (`users/{userId}`)
- **Doc ID:** Firebase Auth UID (same as `userId`).
- **Key fields:** `userId`, `fullName`, `email`, `phoneNumber`, `address`, `role` (`customer|provider|admin`), `profileImageUrl`, `fcmToken`, `active`, `createdAt`, `updatedAt`.
- **Notes:** `role`/`active`/identity fields are client-protected by rules. Admin role is assigned manually (Console/Admin SDK).
- **Subcollection:** `recentSearches/{searchId}` (owner-only).

### `providers` (`providers/{providerId}`)
- **Doc ID:** owner user UID (`providerId == userId`, 1:1 with provider user).
- **Key fields:** `providerId`, `userId`, `providerName`, `description`, `location`, `latitude`, `longitude`, `contactNumber`, `operatingHours`, `openMinutes`, `closeMinutes`, `openDays`, `status` (`available|unavailable|temporarily_closed`), `verificationStatus` (`pending|approved|rejected`), `verified`, `active`, `profileImageUrl`, `categoryIds[]`, `serviceNames[]` (denormalized), `averageRating`, `reviewCount`, `ratingTotal`, `createdAt`, `updatedAt`.
- **Notes:** Provider can edit profile fields; verification/rating aggregate fields are protected. Rating aggregates are updated only by review transaction (bounded delta) or admin.

### `categories` (`categories/{categoryId}`)
- **Doc ID:** stable slug/id (e.g. `phone_repair`).
- **Key fields:** `categoryId`, `categoryName`, `description`, `iconKey`, `sortOrder`, `active`, `createdAt`, `updatedAt`.
- **Notes:** Read by active users; writes admin-only (seed uses batch).

### `services` (`services/{serviceId}`)
- **Doc ID:** auto ID.
- **Key fields:** `serviceId`, `providerId`, `categoryId`, `serviceName`, `description`, `active`, `createdAt`, `updatedAt`.
- **Notes:** Provider owns their service records; admin can moderate.

### `concerns` (`concerns/{concernId}`)
- **Doc ID:** auto ID (`concernId` stored in document; `concernCode` is human-readable).
- **Key fields:** `concernId`, `concernCode`, `userId`, `customerName`, `categoryId`, `categoryName`, `providerId`, `providerName`, `concernTitle`, `description`, `imageUrl`, `preferredLocation`, `contactInfo`, `status` (`Pending|Received|In Progress|Completed|Cancelled`), `dateSubmitted`, `updatedAt`.
- **Notes:** Customer creates as `Pending`. Customer may cancel own concern (limited statuses/fields). Provider/admin can progress workflow.

### `reviews` (`reviews/{reviewId}`)
- **Doc ID:** deterministic `${providerId}_${userId}` (enforces one review per customer per provider).
- **Key fields:** `reviewId`, `userId`, `userName`, `providerId`, `rating` (1-5), `comment`, `hidden`, `reported`, `reviewDate`, `updatedAt`.
- **Notes:** Owner can edit/delete own review. Active users can flag (`reported=true`). Admin can moderate.

### `favorites` (`favorites/{favoriteId}`)
- **Doc ID:** deterministic `${userId}_${providerId}` (enforces uniqueness).
- **Key fields:** `favoriteId`, `userId`, `providerId`, `dateAdded`, `updatedAt`.
- **Notes:** Immutable except delete/recreate; owner-only access.

### `notifications` (`notifications/{notificationId}`)
- **Doc ID:** auto ID.
- **Key fields:** `notificationId`, `userId`, `type` (`concern|system|promo`), `title`, `message`, `referenceId`, `read`, `createdAt`.
- **Notes:** Client can create concern/system notifications and mark own as read. Promo/broadcast should be sent by trusted backend (Admin SDK/Cloud Function).

### `reports` (`reports/{reportId}`)
- **Doc ID:** auto ID.
- **Key fields:** `reportId`, `reporterUserId`, `reportedItemType` (`provider|review`), `reportedItemId`, `reason`, `details`, `status` (`pending|resolved|dismissed`), `createdAt`, `updatedAt`, `resolvedBy`, `resolvedAt`, `adminNotes`.
- **Notes:** Reporter creates pending report; only admin resolves/updates/deletes. Legacy alias getters/setters kept in model (`reporterId/targetType/targetId`).

## Denormalization / Index Rationale
- Provider keeps `serviceNames`, `categoryIds`, and rating aggregates for fast list/search rendering without extra reads.
- Concern/review store display names to avoid joins in lists.
- Composite indexes support real query shapes:
  - `providers`: `categoryIds` (array-contains) + `active`; top-rated active provider listings; category + verified + rating.
  - `reviews`: `providerId + reviewDate desc` (and hidden-filter variant).
  - `concerns`: `userId + dateSubmitted desc`, `providerId + dateSubmitted desc`, provider queue/status.
  - `notifications`: `userId + createdAt desc`, unread filter.
  - `favorites`: `userId + dateAdded desc`.
  - `reports`: `status + createdAt desc` for admin moderation queue.

## Atomic Review/Rating Transaction
Implemented in `ReviewRepository.saveReview()` / `deleteReview()` using `FirebaseFirestore.runTransaction(...)`:
1. Read review doc (`providers/{providerId}_{userId}`) and provider doc in the transaction.
2. Compute new `ratingTotal`/`reviewCount` from current provider aggregates and old/new review rating.
3. Create/update/delete review doc and update provider `averageRating`, `reviewCount`, `ratingTotal`, `updatedAt` atomically.
4. Average is rounded to 1 decimal; counts/totals are clamped at >= 0.

This prevents lost updates when multiple users submit/edit/delete reviews concurrently. Firestore rules also bound aggregate deltas for customer review transactions.

## Deploy Commands
Run from project root (Firebase CLI configured for the correct project):

```bash
firebase deploy --only firestore:rules
firebase deploy --only firestore:indexes
# or both
firebase deploy --only firestore:rules,firestore:indexes
```

## Manual Firebase Console / Ops Steps
- Promote an admin by setting `users/{uid}.role = "admin"` via Console/Admin SDK (do not expose in app).
- Ensure Authentication providers (Email/Password) are enabled.
- Create Firebase project config (`google-services.json`) for the Android app if not already present.
- Deploy rules/indexes after schema changes; wait for composite indexes to finish building before production traffic.
- For promo/broadcast notifications, use Admin SDK/Cloud Function (client rules intentionally disallow promo creates).
