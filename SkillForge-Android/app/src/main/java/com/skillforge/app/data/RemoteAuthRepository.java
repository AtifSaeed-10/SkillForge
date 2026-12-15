package com.skillforge.app.data;

import android.content.Context;
import android.util.Log;

import com.skillforge.app.models.AuthResponse;
import com.skillforge.app.models.ForgotPasswordRequest;
import com.skillforge.app.models.LoginRequest;
import com.skillforge.app.models.MessageResponse;
import com.skillforge.app.models.RegisterRequest;
import com.skillforge.app.models.ResetPasswordRequest;
import com.skillforge.app.network.ApiService;
import com.skillforge.app.network.RetrofitClient;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Real Remote Authentication Repository using FastAPI REST API endpoints.
 */
public class RemoteAuthRepository implements AuthRepository {

    private final ApiService apiService;
    private final SessionManager sessionManager;

    public RemoteAuthRepository(Context context) {
        this.apiService = RetrofitClient.getInstance(context).getApi();
        this.sessionManager = new SessionManager(context);
    }

    @Override
    public void register(String name, String email, String password, Callback<User> callback) {
        // Generate a valid username from email prefix (e.g. alice@example.com -> alice)
        String username = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
        username = username.replaceAll("[^A-Za-z0-9_.]", "");
        if (username.length() < 3) {
            username = username + "user";
        }

        RegisterRequest request = new RegisterRequest(name, username, email, password);
        apiService.register(request).enqueue(new retrofit2.Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse res = response.body();
                    User user = new User(res.getFullName(), res.getEmail());
                    sessionManager.saveSession(user, res.getAccessToken(), res.getUserId(), res.getUsername());
                    callback.onSuccess(user);
                } else {
                    callback.onError(parseErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    @Override
    public void login(String identifier, String password, Callback<User> callback) {
        LoginRequest request = new LoginRequest(identifier, password);
        apiService.login(request).enqueue(new retrofit2.Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse res = response.body();
                    User user = new User(res.getFullName(), res.getEmail());
                    sessionManager.saveSession(user, res.getAccessToken(), res.getUserId(), res.getUsername());
                    callback.onSuccess(user);
                } else {
                    callback.onError(parseErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                Log.e("SkillForge_Auth", "Login network failure for " + call.request().url(), t);
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    @Override
    public void emailExists(String email, Callback<Boolean> callback) {
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.forgotPassword(request).enqueue(new retrofit2.Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    callback.onError(parseErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    @Override
    public void resetPassword(String email, String newPassword, Callback<Boolean> callback) {
        // FastApi reset password endpoint requires the token returned or printed during forgot-password
        // Here we call the reset-password API with the token
        ResetPasswordRequest request = new ResetPasswordRequest(email, newPassword);
        apiService.resetPassword(request).enqueue(new retrofit2.Callback<MessageResponse>() {
            @Override
            public void onResponse(Call<MessageResponse> call, Response<MessageResponse> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(true);
                } else {
                    callback.onError(parseErrorMessage(response));
                }
            }

            @Override
            public void onFailure(Call<MessageResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getLocalizedMessage());
            }
        });
    }

    private String parseErrorMessage(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                JSONObject obj = new JSONObject(errorJson);
                if (obj.has("detail")) {
                    return obj.getString("detail");
                }
            }
        } catch (Exception ignored) {
        }
        return "Authentication failed. Code: " + response.code();
    }
}
