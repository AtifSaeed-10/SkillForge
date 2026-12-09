package com.skillforge.app.data;

import java.util.Locale;

/** Simple immutable model for the signed-in user. */
public class User {

    private final String name;
    private final String email;

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    /** Username = the part of the email before '@' (e.g. student@skillforge.com -> student). */
    public String getUsername() {
        int at = email.indexOf('@');
        return at > 0 ? email.substring(0, at) : email;
    }

    /** First letter of the name, used for the avatar circle. */
    public String getInitial() {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) {
            return "?";
        }
        return trimmed.substring(0, 1).toUpperCase(Locale.getDefault());
    }
}
