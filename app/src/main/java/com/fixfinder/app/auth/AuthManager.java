package com.fixfinder.app.auth;
import android.content.Context;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;
import com.fixfinder.app.network.ApiClient;
import com.fixfinder.app.network.ApiService;
import com.fixfinder.app.repository.ApiCallback;
import com.fixfinder.app.repository.Callback;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.fixfinder.app.utils.SessionManager;

public class AuthManager {
    private static AuthManager instance;
    private final SessionManager session;
    private final ApiService api;
    private User currentSessionUser;

    private AuthManager(Context context){
        session = new SessionManager(context.getApplicationContext());
        api = ApiClient.get(session).create(ApiService.class);
    }
    public static synchronized AuthManager getInstance(Context context){ if(instance==null) instance=new AuthManager(context); return instance; }
    /** Legacy zero-arg for existing call sites. */
    public static synchronized AuthManager getInstance(){
        if(instance==null) {
            android.content.Context ctx = com.fixfinder.app.FixFinderApp.getContext();
            if (ctx == null) throw new IllegalStateException("AuthManager not initialized");
            instance = new AuthManager(ctx);
        }
        return instance;
    }

    public boolean isLoggedIn(){ return session.isLoggedIn() || currentSessionUser!=null; }
    public SessionManager session(){ return session; }

    public void logout(){
        String token = session.getToken();
        session.clear(); currentSessionUser=null; ApiClient.reset();
        if (token != null) { try { api.logout().enqueue(new retrofit2.Callback<java.util.Map<String,String>>() { public void onResponse(retrofit2.Call<java.util.Map<String,String>> c, retrofit2.Response<java.util.Map<String,String>> r){} public void onFailure(retrofit2.Call<java.util.Map<String,String>> c, Throwable t){} }); } catch(Exception ignored){} }
    }

    public void register(String fullName, String email, String password, String phone, String address,
                         String requestedRole, String businessName, Callback<User> callback) {
        ApiService.RegisterRequest req = new ApiService.RegisterRequest();
        req.fullName=fullName; req.email=email; req.password=password; req.phoneNumber=phone; req.address=address; req.businessName=businessName;
        retrofit2.Call<ApiService.AuthResponse> call = Constants.ROLE_PROVIDER.equals(requestedRole) ? api.registerProvider(req) : api.registerCustomer(req);
        ApiCallback.enqueue(call, new Callback<ApiService.AuthResponse>() {
            @Override public void onSuccess(ApiService.AuthResponse result) {
                if (result!=null && result.token!=null && result.user!=null){ session.save(result.token, result.user.getUserId(), result.user.getRole()); ApiClient.reset(); currentSessionUser=result.user; callback.onSuccess(result.user); }
                else callback.onError("Registration failed.");
            }
            @Override public void onError(String message) { callback.onError(message); }
        });
    }

    public void login(String email, String password, Callback<User> callback) {
        ApiCallback.enqueue(api.login(new ApiService.LoginRequest(email,password)), new Callback<ApiService.AuthResponse>() {
            @Override public void onSuccess(ApiService.AuthResponse result) {
                if (result!=null && result.token!=null && result.user!=null){ session.save(result.token, result.user.getUserId(), result.user.getRole()); ApiClient.reset(); currentSessionUser=result.user; callback.onSuccess(result.user); }
                else callback.onError("Login failed.");
            }
            @Override public void onError(String message) { callback.onError(message); }
        });
    }

    public void loadCurrentUser(Callback<User> callback) {
        if (currentSessionUser != null) { callback.onSuccess(currentSessionUser); return; }
        if (!session.isLoggedIn()) { callback.onError("Please log in to continue."); return; }
        api.me().enqueue(new retrofit2.Callback<User>() {
            @Override
            public void onResponse(retrofit2.Call<User> call, retrofit2.Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentSessionUser = response.body();
                    callback.onSuccess(currentSessionUser);
                    return;
                }
                int code = response.code();
                if (code == 401 || code == 403 || code == 404) {
                    session.clear();
                    currentSessionUser = null;
                }
                callback.onError(ErrorMessages.http(response));
            }

            @Override
            public void onFailure(retrofit2.Call<User> call, Throwable t) {
                callback.onError(ErrorMessages.network(t));
            }
        });
    }
    public void sendPasswordReset(String email, Callback<Void> callback){ callback.onError("Password reset via API is not configured yet."); }
}
