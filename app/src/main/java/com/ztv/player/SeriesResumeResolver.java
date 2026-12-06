package com.ztv.player;

import com.ztv.player.data.XtreamContentType;
import com.ztv.player.data.XtreamMediaItem;
import com.ztv.player.data.WatchProgressStore;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SeriesResumeResolver {
    private SeriesResumeResolver() {
    }

    public static XtreamMediaItem findResumeEpisode(
            List<XtreamMediaItem> savedProgressItems,
            List<XtreamMediaItem> seriesEpisodes
    ) {
        if (savedProgressItems == null || seriesEpisodes == null || seriesEpisodes.isEmpty()) {
            return null;
        }
        Set<Integer> episodeIds = new HashSet<>();
        for (XtreamMediaItem episode : seriesEpisodes) {
            if (episode.type() == XtreamContentType.EPISODE) {
                episodeIds.add(episode.id());
            }
        }
        for (XtreamMediaItem savedItem : savedProgressItems) {
            if (savedItem.type() == XtreamContentType.EPISODE && episodeIds.contains(savedItem.id())) {
                return savedItem;
            }
        }
        return null;
    }

    public static XtreamMediaItem findLastWatchedEpisode(
            Map<Integer, WatchProgressStore.EntrySnapshot> savedEntries,
            List<XtreamMediaItem> seriesEpisodes
    ) {
        if (savedEntries == null || savedEntries.isEmpty() || seriesEpisodes == null || seriesEpisodes.isEmpty()) {
            return null;
        }
        XtreamMediaItem lastWatched = null;
        long newestUpdate = -1L;
        for (XtreamMediaItem episode : seriesEpisodes) {
            if (episode.type() != XtreamContentType.EPISODE) {
                continue;
            }
            WatchProgressStore.EntrySnapshot snapshot = savedEntries.get(episode.id());
            if (snapshot != null && snapshot.updatedAtMs() >= newestUpdate) {
                newestUpdate = snapshot.updatedAtMs();
                lastWatched = episode;
            }
        }
        return lastWatched;
    }

    public static int findSeasonIndex(List<String> seasons, XtreamMediaItem episode) {
        if (seasons == null || seasons.isEmpty() || episode == null) {
            return 0;
        }
        for (int index = 0; index < seasons.size(); index++) {
            if (seasons.get(index).equals(episode.categoryId())) {
                return index;
            }
        }
        return 0;
    }

    public static int findEpisodeIndex(List<XtreamMediaItem> episodes, XtreamMediaItem episode) {
        if (episodes == null || episode == null) {
            return -1;
        }
        for (int index = 0; index < episodes.size(); index++) {
            if (episodes.get(index).id() == episode.id()) {
                return index;
            }
        }
        return -1;
    }

    /** True for Season 0 (extras/specials), skipped by automatic next-episode progression. */
    public static boolean isExtraSeason(String seasonKey) {
        if (seasonKey == null) {
            return false;
        }
        String trimmed = seasonKey.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        try {
            return Integer.parseInt(trimmed) == 0;
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    public enum Action {
        START,
        RESUME,
        NEXT,
        REWATCH
    }

    public static final class Target {
        public final XtreamMediaItem episode;
        public final Action action;
        public final WatchProgressStore.EntrySnapshot snapshot;

        public Target(XtreamMediaItem episode, Action action, WatchProgressStore.EntrySnapshot snapshot) {
            this.episode = episode;
            this.action = action;
            this.snapshot = snapshot;
        }
    }

    /**
     * Picks the primary episode for a series Play/Continue button (IPTVnator v0.25.0):
     * skips Season 0 extras, resumes an in-progress episode, advances past completed (>=90%)
     * episodes, and offers Rewatch after the final episode.
     */
    public static Target resolveTarget(
            Map<Integer, WatchProgressStore.EntrySnapshot> savedEntries,
            List<XtreamMediaItem> seriesEpisodes
    ) {
        if (seriesEpisodes == null || seriesEpisodes.isEmpty()) {
            return null;
        }
        java.util.List<XtreamMediaItem> regular = new java.util.ArrayList<>();
        for (XtreamMediaItem episode : seriesEpisodes) {
            if (episode.type() == XtreamContentType.EPISODE && !isExtraSeason(episode.categoryId())) {
                regular.add(episode);
            }
        }
        List<XtreamMediaItem> pool = regular.isEmpty() ? seriesEpisodes : regular;
        if (savedEntries == null || savedEntries.isEmpty()) {
            return new Target(pool.get(0), Action.START, null);
        }
        XtreamMediaItem last = findLastWatchedEpisode(savedEntries, pool);
        if (last == null) {
            return new Target(pool.get(0), Action.START, null);
        }
        WatchProgressStore.EntrySnapshot snapshot = savedEntries.get(last.id());
        if (snapshot != null && snapshot.inProgress()) {
            return new Target(last, Action.RESUME, snapshot);
        }
        int index = findEpisodeIndex(pool, last);
        if (index >= 0 && index + 1 < pool.size()) {
            return new Target(pool.get(index + 1), Action.NEXT, null);
        }
        return new Target(pool.get(0), Action.REWATCH, null);
    }
}
