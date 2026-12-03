package com.fixfinder.app.auth;

import android.content.Context;
import android.content.Intent;
import com.fixfinder.app.models.User;
import com.fixfinder.app.ui.admin.AdminDashboardActivity;
import com.fixfinder.app.ui.customer.CustomerMainActivity;
import com.fixfinder.app.ui.provider.ProviderDashboardActivity;
import com.fixfinder.app.utils.Constants;

/** Chooses the dashboard that matches the account role. */
public final class RoleRouter {
    private RoleRouter() { }

    public static Intent intentFor(Context context, User user) {
        Class<?> target;
        if (Constants.ROLE_ADMIN.equals(user.getRole())) {
            target = AdminDashboardActivity.class;
        } else if (Constants.ROLE_PROVIDER.equals(user.getRole())) {
            target = ProviderDashboardActivity.class;
        } else {
            target = CustomerMainActivity.class;
        }
        Intent intent = new Intent(context, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }
}
