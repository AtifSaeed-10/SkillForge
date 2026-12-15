package com.skillforge.app.network;

import android.content.Context;
import android.util.Log;

import com.skillforge.app.data.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * OkHttp Interceptor that attaches the JWT Bearer token to all outbound requests
 * when the user is logged in.
 */
public class AuthInterceptor implements Interceptor {

    private static final String TAG = "SkillForge_AuthInt";
    private final SessionManager sessionManager;

    public AuthInterceptor(Context context) {
        this.sessionManager = new SessionManager(context.getApplicationContext());
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        String token = sessionManager.getAuthToken();

        Request requestToSend;
        if (token != null && !token.trim().isEmpty()) {
            requestToSend = original.newBuilder()
                    .header("Authorization", "Bearer " + token)
                    .build();
        } else {
            requestToSend = original;
        }

        Log.d(TAG, "Sending request to: " + requestToSend.url());
        try {
            Response response = chain.proceed(requestToSend);
            Log.d(TAG, "Response code from " + requestToSend.url() + ": " + response.code());
            return response;
        } catch (IOException e) {
            Log.e(TAG, "Request failed for " + requestToSend.url() + ": " + e.getMessage(), e);
            throw e;
        }
    }
}
