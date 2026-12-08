package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List;
public class CategoryRepository {
    private final ApiService api;
    public CategoryRepository(Context context){ api = ApiClient.get(new SessionManager(context.getApplicationContext())).create(ApiService.class); }
    public CategoryRepository(){ api = ApiClient.get(null).create(ApiService.class); }
    public void getAll(Callback<ArrayList<ServiceCategory>> callback){
        ApiCallback.enqueue(api.categories(), new Callback<List<ServiceCategory>>() {
            @Override public void onSuccess(List<ServiceCategory> result){ callback.onSuccess(result==null?new ArrayList<>():new ArrayList<>(result)); }
            @Override public void onError(String message){ callback.onError(message); }
        });
    }
    public void seedDefaultsIfEmpty(Callback<Integer> callback){ callback.onSuccess(0); } // handled by backend migrations/seed
}
