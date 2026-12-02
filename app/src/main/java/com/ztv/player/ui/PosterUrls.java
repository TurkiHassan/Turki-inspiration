package com.ztv.player.ui;

/** Whether an Xtream "image" field is an actual picture URL (some carry JSON or nothing). */
public final class PosterUrls {
    private static final int MAX_URL_LENGTH = 1024;

    private PosterUrls() {
    }

    /**
     * The picture to show for an item: its image URL, or for an episode (whose image field carries
     * Xtream's {@code info} object as JSON) the {@code movie_image} inside it; "" when there is none.
     */
    public static String resolve(String raw) {
        if (isUsable(raw)) {
            return raw.trim();
        }
        if (raw == null || !raw.trim().startsWith("{")) {
            return "";
        }
        String image = jsonString(raw, "movie_image");
        return isUsable(image) ? image : "";
    }

    /** Reads one string field without org.json, so it stays cheap inside list binding. */
    static String jsonString(String json, String key) {
        String needle = "\"" + key + "\"";
        int at = json.indexOf(needle);
        if (at < 0) {
            return "";
        }
        int colon = json.indexOf(':', at + needle.length());
        int open = colon < 0 ? -1 : json.indexOf('"', colon + 1);
        if (open < 0 || json.substring(colon + 1, open).trim().length() > 0) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = open + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(++i);
                out.append(next == '/' ? '/' : next == '"' ? '"' : next == '\\' ? '\\' : next);
                continue;
            }
            if (c == '"') {
                return out.toString();
            }
            out.append(c);
        }
        return "";
    }

    public static boolean isUsable(String url) {
        if (url == null) {
            return false;
        }
        String trimmed = url.trim();
        return trimmed.length() <= MAX_URL_LENGTH
                && (trimmed.startsWith("http://") || trimmed.startsWith("https://"));
    }
}
