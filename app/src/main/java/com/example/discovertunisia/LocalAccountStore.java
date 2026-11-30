package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local account storage for the student demo (no online service required). */
final class LocalAccountStore {

    private static final String PREFS = "discover_tunisia_account";
    private static final String KEY_EMAILS = "registered_emails";
    private static final String KEY_CURRENT_EMAIL = "current_email";
    private static final String LEGACY_OWNER = "__legacy_owner_email";
    private static final String LEGACY_IMPORTED = "__legacy_data_imported";
    private static final String USER_PREFIX = "user_";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH_BITS = 256;

    private LocalAccountStore() { }

    static boolean hasAccount(Context context) {
        return !getEmails(preferences(context)).isEmpty();
    }

    static String getName(Context context) {
        SharedPreferences preferences = preferences(context);
        String email = preferences.getString(KEY_CURRENT_EMAIL, null);
        if (email == null) return "traveler";
        return preferences.getString(accountKey(email, "name"), "traveler");
    }

    static boolean createAccount(Context context, String name, String email, char[] password) {
        SharedPreferences preferences = preferences(context);
        String normalizedEmail = normalize(email);
        Set<String> emails = getEmails(preferences);
        if (emails.contains(normalizedEmail)) return false;

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        String saltText = Base64.encodeToString(salt, Base64.NO_WRAP);
        String hashText = Base64.encodeToString(derive(password, salt), Base64.NO_WRAP);

        emails.add(normalizedEmail);
        preferences.edit()
                .putString(accountKey(normalizedEmail, "name"), name.trim())
                .putString(accountKey(normalizedEmail, "salt"), saltText)
                .putString(accountKey(normalizedEmail, "password_hash"), hashText)
                .putStringSet(KEY_EMAILS, emails)
                .putString(KEY_CURRENT_EMAIL, normalizedEmail)
                .apply();
        return true;
    }

    static boolean verify(Context context, String email, char[] password) {
        SharedPreferences preferences = preferences(context);
        String normalizedEmail = normalize(email);
        if (!getEmails(preferences).contains(normalizedEmail)) return false;

        String savedSalt = preferences.getString(accountKey(normalizedEmail, "salt"), null);
        String savedHash = preferences.getString(accountKey(normalizedEmail, "password_hash"), null);
        if (savedSalt == null || savedHash == null) return false;

        byte[] salt = Base64.decode(savedSalt, Base64.NO_WRAP);
        byte[] expected = Base64.decode(savedHash, Base64.NO_WRAP);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }

    static void setCurrentAccount(Context context, String email) {
        preferences(context).edit().putString(KEY_CURRENT_EMAIL, normalize(email)).apply();
    }

    static SharedPreferences getAccountPreferences(Context context, String fileName) {
        SharedPreferences accounts = preferences(context);
        String email = accounts.getString(KEY_CURRENT_EMAIL, null);
        if (email == null) return context.getSharedPreferences(fileName, Context.MODE_PRIVATE);

        String scopedName = fileName + "_" + accountKey(email, "prefs");
        SharedPreferences scoped = context.getSharedPreferences(scopedName, Context.MODE_PRIVATE);
        importLegacyData(context, fileName, email, scoped);
        return scoped;
    }

    private static Set<String> getEmails(SharedPreferences preferences) {
        return new HashSet<>(preferences.getStringSet(KEY_EMAILS, new HashSet<>()));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String accountKey(String email, String field) {
        String encodedEmail = Base64.encodeToString(
                normalize(email).getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        return USER_PREFIX + encodedEmail + "_" + field;
    }

    private static byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Could not protect the local password.", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static SharedPreferences preferences(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        migrateSingleAccount(context, preferences);
        return preferences;
    }

    /** Keeps the single account created by the first version of the app. */
    private static void migrateSingleAccount(Context context, SharedPreferences preferences) {
        String oldEmail = preferences.getString("email", null);
        if (oldEmail == null) return;

        String normalizedEmail = normalize(oldEmail);
        String salt = preferences.getString("salt", null);
        String hash = preferences.getString("password_hash", null);
        String name = preferences.getString("name", "traveler");
        Set<String> emails = getEmails(preferences);
        emails.add(normalizedEmail);

        SharedPreferences.Editor editor = preferences.edit()
                .putStringSet(KEY_EMAILS, emails)
                .putString(KEY_CURRENT_EMAIL, normalizedEmail)
                .putString(accountKey(normalizedEmail, "name"), name)
                .remove("email")
                .remove("salt")
                .remove("password_hash")
                .remove("name");
        if (salt != null) editor.putString(accountKey(normalizedEmail, "salt"), salt);
        if (hash != null) editor.putString(accountKey(normalizedEmail, "password_hash"), hash);
        editor.apply();

        for (String fileName : new String[]{"MyFavorites", "MyItinerary"}) {
            context.getSharedPreferences(fileName, Context.MODE_PRIVATE).edit()
                    .putString(LEGACY_OWNER, normalizedEmail)
                    .apply();
        }
    }

    private static void importLegacyData(Context context, String fileName, String email,
                                         SharedPreferences scoped) {
        if (scoped.getBoolean(LEGACY_IMPORTED, false)) return;

        SharedPreferences legacy = context.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        String owner = legacy.getString(LEGACY_OWNER, null);
        if (owner == null) {
            owner = email;
            legacy.edit().putString(LEGACY_OWNER, owner).apply();
        }
        if (!email.equals(owner)) return;

        SharedPreferences.Editor editor = scoped.edit();
        if ("MyFavorites".equals(fileName)) {
            Set<String> favorites = legacy.getStringSet("favorites", null);
            if (favorites != null) editor.putStringSet("favorites", new HashSet<>(favorites));
        } else if ("MyItinerary".equals(fileName)) {
            Set<String> itinerary = legacy.getStringSet("itinerary", null);
            String order = legacy.getString("itinerary_order", null);
            if (itinerary != null) editor.putStringSet("itinerary", new HashSet<>(itinerary));
            if (order != null) editor.putString("itinerary_order", order);
        }
        editor.putBoolean(LEGACY_IMPORTED, true).apply();
    }
}
