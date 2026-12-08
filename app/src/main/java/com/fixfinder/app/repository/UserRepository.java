package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.User;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.Map;
public class UserRepository {
    private final ApiService api;
    public UserRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public void getUserById(String userId, Callback<User> callback) { ApiCallback.enqueue(api.me(), callback); }
    public void updateProfile(String userId, String fullName, String phone, String address, Callback<Void> callback) {
        User body = new User(); body.setFullName(fullName); body.setPhoneNumber(phone); body.setAddress(address);
        ApiCallback.enqueue(api.updateMe(body), new Callback<User>() { @Override public void onSuccess(User result){ callback.onSuccess(null);} @Override public void onError(String message){ callback.onError(message);} });
    }
    public void updateFcmToken(String userId, String fcmToken, Callback<Void> callback) {
        User body = new User(); body.setFcmToken(fcmToken);
        ApiCallback.enqueue(api.updateMe(body), new Callback<User>() { @Override public void onSuccess(User result){ callback.onSuccess(null);} @Override public void onError(String message){ callback.onError(message);} });
    }
}
