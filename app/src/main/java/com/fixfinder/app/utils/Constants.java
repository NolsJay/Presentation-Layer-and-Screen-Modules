package com.fixfinder.app.utils;

/** Central place for collection names, roles and status values (avoids typos in string literals). */
public final class Constants {
    private Constants() { }

    // Firestore collections
    public static final String COL_USERS = "users";
    public static final String COL_PROVIDERS = "providers";
    public static final String COL_CATEGORIES = "categories";
    public static final String COL_SERVICES = "services";
    public static final String COL_CONCERNS = "concerns";
    public static final String COL_REVIEWS = "reviews";
    public static final String COL_FAVORITES = "favorites";
    public static final String COL_NOTIFICATIONS = "notifications";
    public static final String COL_REPORTS = "reports";
    public static final String SUB_RECENT_SEARCHES = "recentSearches";

    // Account roles
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_PROVIDER = "provider";
    public static final String ROLE_ADMIN = "admin";

    // Provider verification
    public static final String VERIFY_PENDING = "pending";
    public static final String VERIFY_APPROVED = "approved";
    public static final String VERIFY_REJECTED = "rejected";

    // Provider availability
    public static final String AVAIL_AVAILABLE = "available";
    public static final String AVAIL_UNAVAILABLE = "unavailable";
    public static final String AVAIL_TEMP_CLOSED = "temporarily_closed";

    // Repair concern workflow (in order)
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_RECEIVED = "Received";
    public static final String STATUS_IN_PROGRESS = "In Progress";
    public static final String STATUS_COMPLETED = "Completed";
    public static final String STATUS_CANCELLED = "Cancelled";

    // Notification types
    public static final String NOTIF_CONCERN = "concern";
    public static final String NOTIF_SYSTEM = "system";
    public static final String NOTIF_PROMO = "promo";

    // Report targets/status
    public static final String REPORT_TARGET_PROVIDER = "provider";
    public static final String REPORT_TARGET_REVIEW = "review";
    public static final String REPORT_PENDING = "pending";
    public static final String REPORT_RESOLVED = "resolved";
    public static final String REPORT_DISMISSED = "dismissed";

    // Validation
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;
}
