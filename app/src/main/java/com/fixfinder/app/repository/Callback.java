package com.fixfinder.app.repository;

/** Result callback used by all repositories. Exactly one of the two methods is called, on the main thread. */
public interface Callback<T> {
    void onSuccess(T result);

    void onError(String message);
}
