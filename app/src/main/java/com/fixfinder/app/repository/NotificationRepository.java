package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.*;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List; import java.util.Map;
public class NotificationRepository {
    private final ApiService api;
    public NotificationRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public void getUserNotifications(String userId, Callback<ArrayList<AppNotification>> callback){ ApiCallback.enqueue(api.notifications(), new ListCb<>(callback)); }
    public void sendNotification(AppNotification notification, Callback<Void> callback){ callback.onError("Sending notifications is server-side in this version."); }
    public void markAsRead(String notificationId, Callback<Void> callback){ ApiCallback.enqueue(api.markRead(notificationId), new MapCb(callback)); }
    public void clearAllNotifications(String userId, Callback<Void> callback){ ApiCallback.enqueue(api.markAllRead(), new MapCb(callback)); }
    static class ListCb<T> implements Callback<List<T>> { private final Callback<ArrayList<T>> cb; ListCb(Callback<ArrayList<T>> cb){this.cb=cb;} public void onSuccess(List<T> r){ cb.onSuccess(r==null?new ArrayList<>():new ArrayList<>(r)); } public void onError(String m){ cb.onError(m);} }
    static class MapCb implements Callback<Map<String,String>> { private final Callback<Void> cb; MapCb(Callback<Void> cb){this.cb=cb;} public void onSuccess(Map<String,String> r){ cb.onSuccess(null);} public void onError(String m){ cb.onError(m);} }
}
