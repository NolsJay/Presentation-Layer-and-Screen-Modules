package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.*;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List; import java.util.Map;
public class FavoriteRepository {
    private final ApiService api;
    public FavoriteRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public void addFavorite(String userId, String providerId, Callback<Void> callback){
        ApiCallback.enqueue(api.addFavorite(providerId), new Callback<Favorite>() { @Override public void onSuccess(Favorite r){ callback.onSuccess(null);} @Override public void onError(String m){ callback.onError(m);} });
    }
    public void removeFavorite(String userId, String providerId, Callback<Void> callback){
        ApiCallback.enqueue(api.removeFavorite(providerId), new Callback<Map<String,String>>() { @Override public void onSuccess(Map<String,String> r){ callback.onSuccess(null);} @Override public void onError(String m){ callback.onError(m);} });
    }
    public void isFavorite(String userId, String providerId, Callback<Boolean> callback){
        ApiCallback.enqueue(api.favorites(), new Callback<List<Favorite>>() {
            @Override public void onSuccess(List<Favorite> result){ boolean found=false; if(result!=null){ for(Favorite f:result){ if(providerId!=null && providerId.equals(f.getProviderId())){found=true;break;} } } callback.onSuccess(found); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
    public void getUserFavoriteProviders(String userId, Callback<ArrayList<ServiceProvider>> callback){
        ApiCallback.enqueue(api.favorites(), new Callback<List<Favorite>>() {
            @Override public void onSuccess(List<Favorite> favs){ ApiCallback.enqueue(api.providers(null,null,null), new Callback<List<ServiceProvider>>() {
                @Override public void onSuccess(List<ServiceProvider> providers){ ArrayList<ServiceProvider> out=new ArrayList<>(); if(favs!=null && providers!=null){ for(Favorite f:favs){ for(ServiceProvider p:providers){ if(f.getProviderId()!=null && f.getProviderId().equals(p.getProviderId())) { out.add(p); break; } } } } callback.onSuccess(out); }
                @Override public void onError(String message){ callback.onError(message); }
            }); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
}
