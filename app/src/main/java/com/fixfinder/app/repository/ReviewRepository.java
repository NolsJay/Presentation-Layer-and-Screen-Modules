package com.fixfinder.app.repository;
import android.content.Context;
import com.fixfinder.app.FixFinderApp;
import com.fixfinder.app.models.Review;
import com.fixfinder.app.network.ApiClient; import com.fixfinder.app.network.ApiService; import com.fixfinder.app.utils.SessionManager;
import java.util.ArrayList; import java.util.List; import java.util.Map;
public class ReviewRepository {
    private final ApiService api;
    public ReviewRepository(){ Context c=FixFinderApp.getContext(); api = ApiClient.get(c==null?null:new SessionManager(c)).create(ApiService.class); }
    public static String docId(String providerId, String userId){ return providerId+"_"+userId; }
    public void getReviewsForProvider(String providerId, Callback<ArrayList<Review>> callback){ ApiCallback.enqueue(api.providerReviews(providerId), new ListCb<>(callback)); }
    public void getUserReviewForProvider(String providerId, String userId, Callback<Review> callback){ callback.onSuccess(null); }
    public void saveReview(Review review, Callback<Void> callback){
        ApiCallback.enqueue(api.saveReview(review.getProviderId(), new ApiService.ReviewRequest(review.getRating(), review.getComment(), review.getUserName())), new Callback<Review>() {
            @Override public void onSuccess(Review result){ callback.onSuccess(null);} @Override public void onError(String message){ callback.onError(message);} });
    }
    public void addReview(Review review, Callback<Void> callback){ saveReview(review, callback); }
    public void deleteReview(String providerId, String userId, Callback<Void> callback){ ApiCallback.enqueue(api.deleteReview(providerId), new Callback<Map<String,String>>() { @Override public void onSuccess(Map<String,String> r){ callback.onSuccess(null);} @Override public void onError(String m){ callback.onError(m);} }); }
    public void reportReview(String reviewId, Callback<Void> callback){ callback.onError("Report review is not available in this API yet."); }
    static class ListCb<T> implements Callback<List<T>> { private final Callback<ArrayList<T>> cb; ListCb(Callback<ArrayList<T>> cb){this.cb=cb;} public void onSuccess(List<T> r){ cb.onSuccess(r==null?new ArrayList<>():new ArrayList<>(r)); } public void onError(String m){ cb.onError(m);} }
}
