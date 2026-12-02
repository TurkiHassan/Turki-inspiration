package com.ztv.player.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class PlaylistIndexTest {

    @Test
    public void legacyPlaylistKeepsTheOriginalLists() {
        assertNull(PlaylistIndex.profile(PlaylistIndex.LEGACY_ID, false));
        assertEquals("kids", PlaylistIndex.profile(PlaylistIndex.LEGACY_ID, true));
        assertNull(PlaylistIndex.scope(PlaylistIndex.LEGACY_ID));
    }

    @Test
    public void noActivePlaylistBehavesLikeTheLegacyOne() {
        assertNull(PlaylistIndex.profile(null, false));
        assertEquals("kids", PlaylistIndex.profile(null, true));
    }

    @Test
    public void addedPlaylistsGetTheirOwnListsAndFamilyLists() {
        assertEquals("pl_abc", PlaylistIndex.profile("abc", false));
        assertEquals("pl_abc_kids", PlaylistIndex.profile("abc", true));
        assertEquals("pl_abc", PlaylistIndex.scope("abc"));
    }

    @Test
    public void newIdsNeverCollideWithTakenOrLegacyIds() {
        long now = 1_700_000_000_000L;
        String base = Long.toString(now, 36);
        assertEquals(base, PlaylistIndex.newId(now, Collections.emptyList()));
        String second = PlaylistIndex.newId(now, Arrays.asList(base));
        assertFalse(second.equals(base));
        assertFalse(PlaylistIndex.LEGACY_ID.equals(second));
    }
}
