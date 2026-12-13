package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List;
public class ConcernRepository {
    private final ApiService api;
    public ConcernRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public void submitConcern(RepairConcern concern, Callback<String> callback){
        ApiService.ConcernRequest req = new ApiService.ConcernRequest();
        req.concernTitle=concern.getConcernTitle(); req.description=concern.getDescription(); req.providerId=concern.getProviderId(); req.providerName=concern.getProviderName();
        req.categoryId=concern.getCategoryId(); req.categoryName=concern.getCategoryName(); req.preferredLocation=concern.getPreferredLocation(); req.contactInfo=concern.getContactInfo(); req.imageUrl=concern.getImageUrl();
        ApiCallback.enqueue(api.createConcern(req), new Callback<RepairConcern>() {
            @Override public void onSuccess(RepairConcern result){ callback.onSuccess(result!=null && result.getConcernCode()!=null?result.getConcernCode():"Submitted"); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
    public void uploadPhoto(String dataUrl, Callback<String> callback){
        ApiCallback.enqueue(api.uploadConcernPhoto(new ApiService.PhotoRequest(dataUrl, "concern.jpg")), new Callback<ApiService.PhotoResponse>() {
            @Override public void onSuccess(ApiService.PhotoResponse result){ callback.onSuccess(result != null ? result.imageUrl : null); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
    public void getUserConcerns(String userId, Callback<ArrayList<RepairConcern>> callback){ ApiCallback.enqueue(api.myConcerns(), new ListCb<>(callback)); }
    public void getProviderConcerns(String providerId, Callback<ArrayList<RepairConcern>> callback){ ApiCallback.enqueue(api.providerConcerns(), new ListCb<>(callback)); }
    public void getConcern(String concernId, Callback<RepairConcern> callback){ ApiCallback.enqueue(api.concern(concernId), callback); }
    public void updateConcernStatus(String concernId, String status, Callback<Void> callback){ updateConcernStatus(concernId,status,null,null,callback); }
    public void updateConcernStatus(String concernId, String status, String providerId, String providerName, Callback<Void> callback){
        ApiService.StatusRequest req = new ApiService.StatusRequest(status); req.providerId=providerId; req.providerName=providerName;
        ApiCallback.enqueue(api.updateConcernStatus(concernId, req), new Callback<RepairConcern>() { @Override public void onSuccess(RepairConcern result){ callback.onSuccess(null);} @Override public void onError(String message){ callback.onError(message);} });
    }
    static class ListCb<T> implements Callback<List<T>> { private final Callback<ArrayList<T>> cb; ListCb(Callback<ArrayList<T>> cb){this.cb=cb;} public void onSuccess(List<T> r){ cb.onSuccess(r==null?new ArrayList<>():new ArrayList<>(r)); } public void onError(String m){ cb.onError(m);} }
}
