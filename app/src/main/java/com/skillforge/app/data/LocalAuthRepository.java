package com.skillforge.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.skillforge.app.R;
import com.skillforge.app.util.PasswordHasher;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;
import java.util.Map;

/**
 * Simulated, on-device authentication (assignment: "may be simulated locally").
 *
 * Accounts live in SharedPreferences as JSON: {name, email, salt, hash}. Passwords are never
 * stored in plain text. A demo account is seeded on first run:
 * <pre>student@skillforge.com  /  Skill@123   (username: student)</pre>
 */
public class LocalAuthRepository implements AuthRepository {

    public static final String DEMO_NAME = "Demo Student";
    public static final String DEMO_EMAIL = "student@skillforge.com";
    public static final String DEMO_PASSWORD = "Skill@123";

    private static final String PREFS_NAME = "skillforge_users";
    private static final String KEY_PREFIX = "user:";

    private final Context context;
    private final SharedPreferences prefs;

    public LocalAuthRepository(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        seedDemoUser();
    }

    @Override
    public void register(String name, String email, String password, Callback<User> callback) {
        String normalizedEmail = normalize(email);
        if (readUser(normalizedEmail) != null) {
            callback.onError(context.getString(R.string.error_email_taken));
            return;
        }
        if (!storeUser(name.trim(), normalizedEmail, password)) {
            callback.onError(context.getString(R.string.error_unknown));
            return;
        }
        callback.onSuccess(new User(name.trim(), normalizedEmail));
    }

    @Override
    public void login(String identifier, String password, Callback<User> callback) {
        String email = resolveEmail(identifier);
        JSONObject json = email == null ? null : readUser(email);
        if (json == null) {
            callback.onError(context.getString(R.string.error_invalid_credentials));
            return;
        }
        String salt = json.optString("salt");
        String hash = json.optString("hash");
        if (!PasswordHasher.matches(password, salt, hash)) {
            callback.onError(context.getString(R.string.error_invalid_credentials));
            return;
        }
        callback.onSuccess(new User(json.optString("name"), json.optString("email")));
    }

    @Override
    public void emailExists(String email, Callback<Boolean> callback) {
        callback.onSuccess(readUser(normalize(email)) != null);
    }

    @Override
    public void resetPassword(String email, String newPassword, Callback<Boolean> callback) {
        String normalizedEmail = normalize(email);
        JSONObject json = readUser(normalizedEmail);
        if (json == null) {
            callback.onError(context.getString(R.string.error_email_not_found));
            return;
        }
        if (!storeUser(json.optString("name"), normalizedEmail, newPassword)) {
            callback.onError(context.getString(R.string.error_unknown));
            return;
        }
        callback.onSuccess(true);
    }

    // ------------------------------------------------------------------ helpers

    private void seedDemoUser() {
        if (readUser(DEMO_EMAIL) == null) {
            storeUser(DEMO_NAME, DEMO_EMAIL, DEMO_PASSWORD);
        }
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String key(String normalizedEmail) {
        return KEY_PREFIX + normalizedEmail;
    }

    /** Accepts an email, or a username (the part before '@'); returns the email or null. */
    private String resolveEmail(String identifier) {
        String id = normalize(identifier);
        if (id.contains("@")) {
            return id;
        }
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            String storedKey = entry.getKey();
            if (storedKey.startsWith(KEY_PREFIX)) {
                String storedEmail = storedKey.substring(KEY_PREFIX.length());
                if (storedEmail.startsWith(id + "@")) {
                    return storedEmail;
                }
            }
        }
        return null;
    }

    private boolean storeUser(String name, String normalizedEmail, String password) {
        try {
            String salt = PasswordHasher.generateSalt();
            JSONObject json = new JSONObject();
            json.put("name", name);
            json.put("email", normalizedEmail);
            json.put("salt", salt);
            json.put("hash", PasswordHasher.hash(password, salt));
            prefs.edit().putString(key(normalizedEmail), json.toString()).apply();
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private JSONObject readUser(String normalizedEmail) {
        String raw = prefs.getString(key(normalizedEmail), null);
        if (raw == null) {
            return null;
        }
        try {
            return new JSONObject(raw);
        } catch (JSONException e) {
            return null;
        }
    }
}
