package com.ztv.player.data;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The viewer's playlists (Xtream accounts) and which one is active. Only non-secret metadata
 * lives here (title, server, date added) in plain preferences, so it is safe to read on the main
 * thread; usernames and passwords stay in {@link XtreamSessionStore}'s encrypted storage.
 *
 * <p>The account that existed before multi-playlist support keeps the id {@link #LEGACY_ID}, its
 * original credential keys and its original favorites/history/progress, so nothing is lost on
 * update. Every playlist added later gets its own scope for those lists.
 */
public final class PlaylistIndex {
    public static final String LEGACY_ID = "main";

    private static final String PREFS_NAME = "ztv_playlists";
    private static final String KEY_IDS = "ids";
    private static final String KEY_ACTIVE = "active";
    private static final String KEY_TITLE = "title_";
    private static final String KEY_HOST = "host_";
    private static final String KEY_ADDED = "added_";

    public static final class Entry {
        public final String id;
        public final String title;
        public final String host;
        public final long addedAt;

        Entry(String id, String title, String host, long addedAt) {
            this.id = id;
            this.title = title == null ? "" : title;
            this.host = host == null ? "" : host;
            this.addedAt = addedAt;
        }

        /** The title the viewer typed, or the server address when they left it blank. */
        public String displayTitle() {
            if (!title.isEmpty()) {
                return title;
            }
            return host.isEmpty() ? "ZTV" : ServerAddressPolicy.display(host);
        }
    }

    private final SharedPreferences preferences;

    public PlaylistIndex(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        for (String id : ids()) {
            out.add(entry(id));
        }
        return out;
    }

    public int size() {
        return ids().size();
    }

    public boolean isEmpty() {
        return ids().isEmpty();
    }

    public Entry entry(String id) {
        if (id == null || !ids().contains(id)) {
            return null;
        }
        return new Entry(id,
                preferences.getString(KEY_TITLE + id, ""),
                preferences.getString(KEY_HOST + id, ""),
                preferences.getLong(KEY_ADDED + id, 0L));
    }

    /** The active playlist's id, falling back to the first one; null when there are none. */
    public String activeId() {
        List<String> ids = ids();
        if (ids.isEmpty()) {
            return null;
        }
        String active = preferences.getString(KEY_ACTIVE, "");
        return ids.contains(active) ? active : ids.get(0);
    }

    public Entry active() {
        return entry(activeId());
    }

    public void setActive(String id) {
        if (ids().contains(id)) {
            preferences.edit().putString(KEY_ACTIVE, id).apply();
        }
    }

    /** Adds a playlist (not yet active) and returns its id. */
    public String add(String title, String host, long now) {
        List<String> ids = ids();
        String id = ids.isEmpty() && !legacyRetired() ? LEGACY_ID : newId(now, ids);
        ids.add(id);
        preferences.edit()
                .putString(KEY_IDS, join(ids))
                .putString(KEY_TITLE + id, clean(title))
                .putString(KEY_HOST + id, host == null ? "" : host)
                .putLong(KEY_ADDED + id, now)
                .apply();
        return id;
    }

    /** Registers the account saved before multi-playlist support, keeping its id and data. */
    public void adoptLegacy(String title, String host, long addedAt) {
        List<String> ids = ids();
        if (ids.contains(LEGACY_ID)) {
            return;
        }
        ids.add(0, LEGACY_ID);
        preferences.edit()
                .putString(KEY_IDS, join(ids))
                .putString(KEY_ACTIVE, LEGACY_ID)
                .putString(KEY_TITLE + LEGACY_ID, clean(title))
                .putString(KEY_HOST + LEGACY_ID, host == null ? "" : host)
                .putLong(KEY_ADDED + LEGACY_ID, addedAt)
                .apply();
    }

    public void update(String id, String title, String host) {
        if (!ids().contains(id)) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit().putString(KEY_TITLE + id, clean(title));
        if (host != null && !host.isEmpty()) {
            editor.putString(KEY_HOST + id, host);
        }
        editor.apply();
    }

    public void rename(String id, String title) {
        if (ids().contains(id)) {
            preferences.edit().putString(KEY_TITLE + id, clean(title)).apply();
        }
    }

    public void remove(String id) {
        List<String> ids = ids();
        if (!ids.remove(id)) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit()
                .putString(KEY_IDS, join(ids))
                .remove(KEY_TITLE + id)
                .remove(KEY_HOST + id)
                .remove(KEY_ADDED + id);
        if (id.equals(preferences.getString(KEY_ACTIVE, ""))) {
            editor.putString(KEY_ACTIVE, ids.isEmpty() ? "" : ids.get(0));
        }
        if (LEGACY_ID.equals(id)) {
            // The legacy lists belong to the deleted account; a playlist added later starts clean.
            editor.putBoolean("legacy_retired", true);
        }
        editor.apply();
    }

    /**
     * The suffix that keeps one playlist's favorites, history and progress apart from another's,
     * combined with Family mode's own profile. The legacy playlist keeps the original lists.
     */
    public static String profile(String playlistId, boolean family) {
        String scope = scope(playlistId);
        if (scope == null) {
            return family ? "kids" : null;
        }
        return family ? scope + "_kids" : scope;
    }

    /** Null for the legacy playlist, otherwise a key suffix unique to the playlist. */
    public static String scope(String playlistId) {
        if (playlistId == null || LEGACY_ID.equals(playlistId)) {
            return null;
        }
        return "pl_" + playlistId;
    }

    private boolean legacyRetired() {
        return preferences.getBoolean("legacy_retired", false);
    }

    private List<String> ids() {
        List<String> out = new ArrayList<>();
        String raw = preferences.getString(KEY_IDS, "");
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (!id.isEmpty() && !out.contains(id)) {
                out.add(id);
            }
        }
        return out;
    }

    static String newId(long now, List<String> taken) {
        String base = Long.toString(now, 36).toLowerCase(Locale.ROOT);
        String id = base;
        int n = 1;
        while (taken.contains(id) || LEGACY_ID.equals(id)) {
            id = base + n++;
        }
        return id;
    }

    private static String join(List<String> ids) {
        StringBuilder out = new StringBuilder();
        for (String id : ids) {
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(id);
        }
        return out.toString();
    }

    private static String clean(String title) {
        return title == null ? "" : title.trim();
    }
}
