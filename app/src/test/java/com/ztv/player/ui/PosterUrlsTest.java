package com.ztv.player.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PosterUrlsTest {
    @Test
    public void acceptsHttpUrlsOnly() {
        assertTrue(PosterUrls.isUsable("https://img.example/poster.jpg"));
        assertTrue(PosterUrls.isUsable(" http://img.example/a.png "));
        assertFalse(PosterUrls.isUsable(""));
        assertFalse(PosterUrls.isUsable(null));
        assertFalse(PosterUrls.isUsable("{\"movie_image\":\"https://x\"}"));
    }

    @Test
    public void resolvesEpisodePictureFromInfoJson() {
        assertEquals("https://img.example/e1.jpg",
                PosterUrls.resolve("{\"plot\":\"x\",\"movie_image\": \"https:\\/\\/img.example\\/e1.jpg\",\"duration\":\"00:42:00\"}"));
        assertEquals("https://img.example/p.jpg", PosterUrls.resolve(" https://img.example/p.jpg "));
        assertEquals("", PosterUrls.resolve("{\"movie_image\":\"\"}"));
        assertEquals("", PosterUrls.resolve("{\"plot\":\"no image\"}"));
        assertEquals("", PosterUrls.resolve(null));
    }
}
