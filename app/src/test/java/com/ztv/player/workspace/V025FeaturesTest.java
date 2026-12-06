package com.ztv.player.workspace;

import com.ztv.player.ContinueWatchingPolicy;
import com.ztv.player.SeriesResumeResolver;
import com.ztv.player.data.BackupManager;
import com.ztv.player.data.WatchProgressStore;
import com.ztv.player.data.XtreamContentType;
import com.ztv.player.data.XtreamMediaItem;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public final class V025FeaturesTest {

    @Test
    public void treatsNinetyPercentWatchedAsCompletedAndDropsFromContinueWatching() {
        XtreamMediaItem movie89 = new XtreamMediaItem(XtreamContentType.MOVIE, "Almost", 1, "", "", "", "mp4");
        XtreamMediaItem movie90 = new XtreamMediaItem(XtreamContentType.MOVIE, "Credits", 2, "", "", "", "mp4");

        WatchProgressStore.EntrySnapshot snap89 = new WatchProgressStore.EntrySnapshot(movie89, 89_000L, 100_000L, false, 100L);
        WatchProgressStore.EntrySnapshot snap90 = new WatchProgressStore.EntrySnapshot(movie90, 90_000L, 100_000L, false, 200L);

        assertFalse(snap89.completed());
        assertTrue(snap89.inProgress());
        assertTrue(snap90.completed());
        assertFalse(snap90.inProgress());

        List<WatchProgressStore.EntrySnapshot> rail = ContinueWatchingPolicy.rail(Arrays.asList(snap89, snap90), null, 10);
        assertEquals(1, rail.size());
        assertEquals(1, rail.get(0).item().id());
    }

    @Test
    public void seriesResolveTargetSkipsSeasonZeroAndAdvancesAfterNinetyPercent() {
        XtreamMediaItem extra = new XtreamMediaItem(XtreamContentType.EPISODE, "Special", 10, "0", "", "", "mp4");
        XtreamMediaItem ep1 = new XtreamMediaItem(XtreamContentType.EPISODE, "Pilot", 11, "1", "", "", "mp4");
        XtreamMediaItem ep2 = new XtreamMediaItem(XtreamContentType.EPISODE, "Second", 12, "1", "", "", "mp4");
        List<XtreamMediaItem> all = Arrays.asList(extra, ep1, ep2);

        // Fresh series starts on Season 1 Episode 1, skipping Season 0 extras.
        SeriesResumeResolver.Target start = SeriesResumeResolver.resolveTarget(Collections.emptyMap(), all);
        assertNotNull(start);
        assertEquals(SeriesResumeResolver.Action.START, start.action);
        assertEquals(11, start.episode.id());

        // Watching 92% of Episode 1 advances Continue to Episode 2.
        Map<Integer, WatchProgressStore.EntrySnapshot> snaps = new LinkedHashMap<>();
        snaps.put(11, new WatchProgressStore.EntrySnapshot(ep1, 92_000L, 100_000L, false, 1000L));
        SeriesResumeResolver.Target next = SeriesResumeResolver.resolveTarget(snaps, all);
        assertNotNull(next);
        assertEquals(SeriesResumeResolver.Action.NEXT, next.action);
        assertEquals(12, next.episode.id());

        // Finishing the final episode offers Rewatch on Episode 1.
        snaps.put(12, new WatchProgressStore.EntrySnapshot(ep2, 100_000L, 100_000L, true, 2000L));
        SeriesResumeResolver.Target rewatch = SeriesResumeResolver.resolveTarget(snaps, all);
        assertNotNull(rewatch);
        assertEquals(SeriesResumeResolver.Action.REWATCH, rewatch.action);
        assertEquals(11, rewatch.episode.id());
    }

    @Test
    public void cleansSeasonMarkersFromDashboardHeroTitles() {
        assertEquals("Breaking Bad", DashboardPage.cleanHeroTitle("Breaking Bad (Season 1)"));
        assertEquals("Severance", DashboardPage.cleanHeroTitle("Severance (S02)"));
        assertEquals("Dune", DashboardPage.cleanHeroTitle("Dune"));
        assertEquals("", DashboardPage.cleanHeroTitle(null));
    }

    @Test
    public void backupValidationRejectsMalformedPayloadsBeforeWriting() throws Exception {
        assertNotNull(BackupManager.validatePayload("{\"version\":1,\"favorites\":{},\"progress\":[],\"settings\":{}}"));
        String[] badPayloads = {
                "",
                "{not json",
                "{\"version\":99}",
                "{\"version\":1,\"favorites\":[]}",
                "{\"version\":1,\"progress\":{}}",
                "{\"version\":1,\"settings\":\"bad\"}"
        };
        for (String payload : badPayloads) {
            try {
                BackupManager.validatePayload(payload);
                fail("Expected invalid backup to be rejected: " + payload);
            } catch (Exception expected) {
                // Expected rejection.
            }
        }
    }

    @Test
    public void menuPlacementStaysInsideViewportInArabicRtlAndEnglishLtr() {
        int w = 1200;
        int h = 680;
        int edge = 16;
        int gap = 4;

        // Arabic RTL: Refine button sits at the far left edge — menu must not escape left or right.
        WorkspaceActivity.MenuBounds refineRtl = WorkspaceActivity.placeMenu(
                w, h, 24, 90, 96, 40, 280, 520, gap, edge, true);
        assertTrue(refineRtl.left >= edge);
        assertTrue(refineRtl.left + refineRtl.width <= w - edge);
        assertTrue(refineRtl.top >= edge);
        assertTrue(refineRtl.top + refineRtl.height <= h - edge);

        // Arabic RTL: Detail More (⋯) near lower half — tall menu flips above or scrolls inside bounds.
        WorkspaceActivity.MenuBounds moreRtl = WorkspaceActivity.placeMenu(
                w, h, 860, 400, 44, 44, 280, 420, gap, edge, true);
        assertTrue(moreRtl.left >= edge);
        assertTrue(moreRtl.left + moreRtl.width <= w - edge);
        assertTrue(moreRtl.top >= edge);
        assertTrue(moreRtl.top + moreRtl.height <= h - edge);
        assertTrue(moreRtl.scrollable);

        // Arabic RTL: anchor near far right edge — must not escape right edge.
        WorkspaceActivity.MenuBounds farRightRtl = WorkspaceActivity.placeMenu(
                w, h, 1140, 80, 50, 40, 260, 200, gap, edge, true);
        assertTrue(farRightRtl.left >= edge);
        assertTrue(farRightRtl.left + farRightRtl.width <= w - edge);

        // English LTR: Refine button at far right edge — must shift left to stay inside viewport.
        WorkspaceActivity.MenuBounds refineLtr = WorkspaceActivity.placeMenu(
                w, h, 1080, 90, 96, 40, 280, 520, gap, edge, false);
        assertTrue(refineLtr.left >= edge);
        assertTrue(refineLtr.left + refineLtr.width <= w - edge);
        assertTrue(refineLtr.top >= edge);
        assertTrue(refineLtr.top + refineLtr.height <= h - edge);

        // Full-width episode row long-press anchor (1000px wide) must keep natural menu width, not stretch to half screen.
        WorkspaceActivity.MenuBounds rowLongPress = WorkspaceActivity.placeMenu(
                w, h, 40, 500, 1000, 96, 260, 240, gap, edge, true);
        assertEquals(260, rowLongPress.width);
        assertTrue(rowLongPress.left >= edge);
        assertTrue(rowLongPress.left + rowLongPress.width <= w - edge);
        assertTrue(rowLongPress.top >= edge);
        assertTrue(rowLongPress.top + rowLongPress.height <= h - edge);
    }
}
