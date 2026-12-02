package com.ztv.player.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public final class XtreamSessionStore {
    private static final String TAG = "ZTV";
    private static final String PREFS_NAME = "ztv_session";
    private static final String SECURE_PREFS_NAME = "ztv_session_secure";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    private final SharedPreferences preferences;
    private final ServerConfigStore serverConfigStore;

    public XtreamSessionStore(Context context) {
        Context appContext = context.getApplicationContext();
        preferences = createPreferences(appContext);
        serverConfigStore = new ServerConfigStore(appContext);
    }

    private static SharedPreferences createPreferences(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            return EncryptedSharedPreferences.create(
                    context,
                    SECURE_PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception exception) {
            // Some devices (older TV boxes) have an unreliable keystore. Fall back to
            // plain preferences so the app stays usable instead of crashing on launch.
            Log.w(TAG, "Encrypted storage unavailable, falling back to plain preferences", exception);
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    /** The account saved before multi-playlist support (stored under the original keys). */
    public XtreamCredentials load() {
        return load(PlaylistIndex.LEGACY_ID, serverConfigStore.effectiveHost());
    }

    /** One playlist's username and password, paired with its server {@code host}. */
    public XtreamCredentials load(String playlistId, String host) {
        try {
            return new XtreamCredentials(
                    host,
                    preferences.getString(key(KEY_USERNAME, playlistId), ""),
                    preferences.getString(key(KEY_PASSWORD, playlistId), "")
            );
        } catch (Exception exception) {
            // A device keystore hiccup can make previously-saved encrypted values
            // undecryptable; treat that as "no saved session" instead of crashing,
            // and wipe the unreadable entries so this doesn't repeat every launch.
            Log.w(TAG, "Saved session unreadable, clearing it", exception);
            preferences.edit().clear().apply();
            return new XtreamCredentials(host, "", "");
        }
    }

    public void save(String playlistId, XtreamCredentials credentials) {
        preferences.edit()
                .putString(key(KEY_USERNAME, playlistId), credentials.username())
                .putString(key(KEY_PASSWORD, playlistId), credentials.password())
                .apply();
    }

    public void remove(String playlistId) {
        preferences.edit()
                .remove(key(KEY_USERNAME, playlistId))
                .remove(key(KEY_PASSWORD, playlistId))
                .apply();
    }

    public void clear() {
        preferences.edit().clear().apply();
    }

    /** The legacy playlist keeps the original keys, so updating never loses a saved account. */
    private static String key(String field, String playlistId) {
        return playlistId == null || PlaylistIndex.LEGACY_ID.equals(playlistId) ? field : field + "_" + playlistId;
    }
}
