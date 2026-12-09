package com.skillforge.app.network;

/**
 * Global API Network Configuration.
 *
 * For Android Emulator: "http://10.0.2.2:8000/"
 * For Physical Device on same Wi-Fi: "http://YOUR_LAPTOP_IP:8000/"
 * For Local Desktop: "http://127.0.0.1:8000/"
 */
public final class ApiConfig {

    public static final String DEFAULT_BASE_URL = "http://127.0.0.1:8000/";

    private static String customBaseUrl = null;

    private ApiConfig() {
    }

    public static String getBaseUrl() {
        if (customBaseUrl != null && !customBaseUrl.isEmpty()) {
            return customBaseUrl;
        }
        return DEFAULT_BASE_URL;
    }

    public static void setBaseUrl(String url) {
        if (url != null && !url.endsWith("/")) {
            url += "/";
        }
        customBaseUrl = url;
    }
}
