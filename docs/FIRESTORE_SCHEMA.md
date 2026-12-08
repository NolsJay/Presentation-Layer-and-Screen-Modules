# FixFinder - Firestore Database (Implemented)

This project uses **Firebase Auth + Cloud Firestore + Firebase Storage** (see `app/build.gradle`).

## Collections (match code)

| Collection | Doc ID | Purpose |
|---|---|---|
| `users` | Auth UID | User profile + role (`customer/provider/admin`) |
| `providers` | owner UID (1:1 with provider user) | Public provider listing + rating aggregates |
| `categories` | slug/auto | Service categories (admin-seeded) |
| `services` | auto | Provider services (future/optional) |
| `concerns` | auto | Repair concern workflow |
| `reviews` | `${providerId}_${userId}` | One review per user per provider |
| `favorites` | `${userId}_${providerId}` | Saved providers |
| `notifications` | auto | In-app notifications |
| `reports` | auto | Moderation reports |

### Key constraints
- `reviews` deterministic ID prevents duplicate reviews and supports atomic aggregate updates.
- `favorites` deterministic ID makes save/unsave idempotent.
- `providers` stores denormalized `averageRating`, `reviewCount`, `ratingTotal` for fast listing reads.
- `concerns` stores denormalized names (`customerName`, `providerName`, `categoryName`) for inbox rendering.

## Files in this repo
- `firestore.rules` - Firestore RBAC/validation rules (aligned with app code)
- `firestore.indexes.json` - composite indexes for common queries
- `storage.rules` - Storage image access rules

## Deploy (Firebase CLI)
```bash
firebase deploy --only firestore:rules
firebase deploy --only firestore:indexes
firebase deploy --only storage
```

## Atomic review rating logic
`ReviewRepository.saveReview()` / `deleteReview()` use a Firestore transaction to update the review doc and provider rating aggregates together (`ratingTotal`, `reviewCount`, `averageRating`) to avoid race conditions. For production hardening, move aggregate recalculation to a Cloud Function (Admin SDK) and keep client writes limited by rules.
