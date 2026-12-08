package com.fixfinder.app.utils;
import org.json.JSONObject;
import retrofit2.Response;
public final class ErrorMessages {
    private ErrorMessages(){}
    public static String firestore(Exception e){ return e!=null && e.getMessage()!=null ? e.getMessage() : "Request failed."; }
    public static String network(Throwable t){ return "Network error. Please check your connection."; }
    public static String http(Response<?> response){
        try {
            if (response.errorBody()!=null){
                String s = response.errorBody().string();
                JSONObject o = new JSONObject(s);
                if (o.has("message")) return o.getString("message");
            }
        } catch (Exception ignored) {}
        return "Request failed (" + response.code() + ").";
    }
}
