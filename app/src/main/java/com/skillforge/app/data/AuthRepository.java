package com.skillforge.app.data;

/**
 * Contract for everything the UI needs from the authentication back-end.
 *
 * Today it is implemented by {@link LocalAuthRepository} (hard-coded / on-device, as allowed by
 * the assignment). Later a RemoteAuthRepository can implement the same interface with Retrofit
 * calls to FastAPI (POST /auth/register, POST /auth/login ...) and NO activity code has to change.
 * That is why the methods use callbacks: real network calls are asynchronous.
 */
public interface AuthRepository {

    interface Callback<T> {
        void onSuccess(T result);

        void onError(String message);
    }

    void register(String name, String email, String password, Callback<User> callback);

    /** @param identifier email or username */
    void login(String identifier, String password, Callback<User> callback);

    /** Used by the "Forgot password" screen. */
    void emailExists(String email, Callback<Boolean> callback);

    void resetPassword(String email, String newPassword, Callback<Boolean> callback);
}
