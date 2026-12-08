package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List;
public class ProviderRepository {
    private final ApiService api;
    public ProviderRepository(Context context){ api = ApiClient.get(new SessionManager(context.getApplicationContext())).create(ApiService.class); }
    public ProviderRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public void getProviderById(String providerId, Callback<ServiceProvider> callback){
        ApiCallback.enqueue(api.provider(providerId), new Callback<ServiceProvider>() {
            @Override public void onSuccess(ServiceProvider result){ callback.onSuccess(result); }
            @Override public void onError(String message){
                ApiCallback.enqueue(api.providerMe(), new Callback<ServiceProvider>() {
                    @Override public void onSuccess(ServiceProvider result){ callback.onSuccess(result); }
                    @Override public void onError(String message2){ callback.onError(message); }
                });
            }
        });
    }
    public void getAllProviders(Callback<ArrayList<ServiceProvider>> callback){ list(null,null,null,callback); }
    public void getProvidersByCategory(String categoryId, Callback<ArrayList<ServiceProvider>> callback){ list(null,null,categoryId,callback); }
    public void getTopRatedProviders(int limit, Callback<ArrayList<ServiceProvider>> callback){
        ApiCallback.enqueue(api.providers(null,null,null), new Callback<List<ServiceProvider>>() {
            @Override public void onSuccess(List<ServiceProvider> result){ ArrayList<ServiceProvider> out = new ArrayList<>(); if(result!=null){ out.addAll(result.subList(0, Math.min(limit, result.size()))); } callback.onSuccess(out); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
    public void search(String q, String location, Callback<ArrayList<ServiceProvider>> callback){ list(q,location,null,callback); }
    public void updateStatus(String providerId, String status, Callback<Void> callback){
        ApiCallback.enqueue(api.updateProviderStatus(providerId, new ApiService.StatusRequest(status)), new Callback<ServiceProvider>() { @Override public void onSuccess(ServiceProvider r){ callback.onSuccess(null);} @Override public void onError(String m){ callback.onError(m);} });
    }
    public void verifyProvider(String providerId, String verificationStatus, boolean verified, Callback<Void> callback){
        ApiCallback.enqueue(api.verifyProvider(providerId, new ApiService.VerifyRequest(verificationStatus, verified)), new Callback<ServiceProvider>() { @Override public void onSuccess(ServiceProvider r){ callback.onSuccess(null);} @Override public void onError(String m){ callback.onError(m);} });
    }
    private void list(String q, String location, String categoryId, Callback<ArrayList<ServiceProvider>> callback){
        ApiCallback.enqueue(api.providers(q,location,categoryId), new Callback<List<ServiceProvider>>() {
            @Override public void onSuccess(List<ServiceProvider> result){ callback.onSuccess(result==null?new ArrayList<>():new ArrayList<>(result)); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
}
