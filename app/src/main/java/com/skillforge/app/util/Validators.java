package com.skillforge.app.util;

import android.util.Patterns;

import androidx.annotation.StringRes;

import com.skillforge.app.R;

import java.util.regex.Pattern;

/**
 * Input validation rules in one place. Every method returns the string resource id of the
 * error message, or 0 when the value is valid.
 */
public final class Validators {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,49}$");
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 64;
    private static final int MIN_USERNAME_LENGTH = 3;

    private Validators() {
    }

    @StringRes
    public static int nameError(String name) {
        if (name == null || name.trim().isEmpty()) {
            return R.string.error_name_required;
        }
        if (!NAME_PATTERN.matcher(name.trim()).matches()) {
            return R.string.error_name_invalid;
        }
        return 0;
    }

    @StringRes
    public static int emailError(String email) {
        if (email == null || email.trim().isEmpty()) {
            return R.string.error_email_required;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return R.string.error_email_invalid;
        }
        return 0;
    }

    /** Login field: either a valid email or a username of at least 3 characters. */
    @StringRes
    public static int identifierError(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return R.string.error_identifier_required;
        }
        String value = identifier.trim();
        if (value.contains("@")) {
            return emailError(value);
        }
        if (value.length() < MIN_USERNAME_LENGTH) {
            return R.string.error_username_invalid;
        }
        return 0;
    }

    /** Login only checks that something was typed; the strength rules apply when choosing one. */
    @StringRes
    public static int loginPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return R.string.error_password_required;
        }
        return 0;
    }

    /** Strength rules for registering and resetting: 8-64 chars, upper + lower + digit. */
    @StringRes
    public static int newPasswordError(String password) {
        if (password == null || password.isEmpty()) {
            return R.string.error_password_required;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            return R.string.error_password_short;
        }
        if (password.length() > MAX_PASSWORD_LENGTH) {
            return R.string.error_password_long;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                hasUpper = true;
            } else if (Character.isLowerCase(c)) {
                hasLower = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        if (!(hasUpper && hasLower && hasDigit)) {
            return R.string.error_password_weak;
        }
        return 0;
    }

    @StringRes
    public static int confirmPasswordError(String password, String confirm) {
        if (confirm == null || confirm.isEmpty()) {
            return R.string.error_confirm_required;
        }
        if (!confirm.equals(password)) {
            return R.string.error_password_mismatch;
        }
        return 0;
    }
}
