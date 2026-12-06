package com.ztv.player.workspace;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class ThemePaletteTest {

    @Test
    public void exposesAllSixIptvnatorThemesWithUniqueIds() {
        assertEquals(6, ThemePalette.ALL.size());
        Set<String> ids = new HashSet<>();
        for (ThemePalette palette : ThemePalette.ALL) {
            assertTrue("Duplicate theme id: " + palette.id, ids.add(palette.id));
            assertFalse(palette.englishName.isEmpty());
            assertFalse(palette.arabicName.isEmpty());
        }
        assertTrue(ids.contains(ThemePalette.DARK_ID));
        assertTrue(ids.contains(ThemePalette.LIGHT_ID));
        assertTrue(ids.contains(ThemePalette.CREAM_ID));
        assertTrue(ids.contains(ThemePalette.MOCHA_ID));
        assertTrue(ids.contains(ThemePalette.NIGHT_OWL_ID));
        assertTrue(ids.contains(ThemePalette.BLACK_OLED_ID));
    }

    @Test
    public void normalizesUnknownNullAndUpperCaseIdsToValidPalettes() {
        assertEquals(ThemePalette.DARK, ThemePalette.byId(null));
        assertEquals(ThemePalette.DARK, ThemePalette.byId(""));
        assertEquals(ThemePalette.DARK, ThemePalette.byId("unknown-theme"));
        assertEquals(ThemePalette.CREAM, ThemePalette.byId(" CREAM "));
        assertEquals(ThemePalette.NIGHT_OWL, ThemePalette.byId("NIGHT_OWL"));
        assertEquals(ThemePalette.BLACK_OLED_ID, ThemePalette.normalizeId("black_oled"));
        assertEquals(ThemePalette.DARK_ID, ThemePalette.normalizeId("invalid"));
    }

    @Test
    public void matchesIptvnatorV025PaletteSurfaceTokens() {
        assertEquals(0xFF0D0F12, ThemePalette.DARK.shellBg);
        assertEquals(0xFF161A22, ThemePalette.DARK.contentBg);

        assertEquals(0xFFEEF0F3, ThemePalette.LIGHT.shellBg);
        assertEquals(0xFFF5F6F8, ThemePalette.LIGHT.contentBg);
        assertEquals(0xFFFFFFFF, ThemePalette.LIGHT.widgetBg);

        assertEquals(0xFFE9E1D4, ThemePalette.CREAM.shellBg);
        assertEquals(0xFFF3EEE4, ThemePalette.CREAM.contentBg);
        assertEquals(0xFFFCF8F0, ThemePalette.CREAM.widgetBg);

        assertEquals(0xFF171310, ThemePalette.MOCHA.shellBg);
        assertEquals(0xFF251F1B, ThemePalette.MOCHA.contentBg);
        assertEquals(0xFF302823, ThemePalette.MOCHA.widgetBg);

        assertEquals(0xFF011627, ThemePalette.NIGHT_OWL.shellBg);
        assertEquals(0xFF071D2B, ThemePalette.NIGHT_OWL.contentBg);
        assertEquals(0xFF102A3A, ThemePalette.NIGHT_OWL.widgetBg);

        assertEquals(0xFF000000, ThemePalette.BLACK_OLED.shellBg);
        assertEquals(0xFF000000, ThemePalette.BLACK_OLED.contentBg);
        assertEquals(0xFF121212, ThemePalette.BLACK_OLED.widgetBg);
    }

    @Test
    public void classifiesLightAndDarkThemesAndKeepsReadableContrast() {
        for (ThemePalette palette : ThemePalette.ALL) {
            boolean expectedLight = palette == ThemePalette.LIGHT || palette == ThemePalette.CREAM;
            assertEquals("Light flag mismatch for " + palette.id, expectedLight, palette.light);

            double headingOnContent = contrastRatio(palette.heading, palette.contentBg);
            double onSurfaceOnWidget = contrastRatio(palette.onSurface, palette.widgetBg);
            double ctaContrast = contrastRatio(palette.ctaFg, palette.ctaBg);

            assertTrue(palette.id + " heading/content contrast too low: " + headingOnContent, headingOnContent >= 7.0);
            assertTrue(palette.id + " onSurface/widget contrast too low: " + onSurfaceOnWidget, onSurfaceOnWidget >= 7.0);
            assertTrue(palette.id + " ctaFg/ctaBg contrast too low: " + ctaContrast, ctaContrast >= 7.0);
        }
    }

    @Test
    public void applyThemeUpdatesNatorTokensAndRestoresDark() {
        try {
            Nator.applyTheme(ThemePalette.BLACK_OLED_ID);
            assertEquals(ThemePalette.BLACK_OLED, Nator.currentTheme());
            assertEquals(0xFF000000, Nator.SHELL_BG);
            assertEquals(0xFF121212, Nator.WIDGET_BG);
            assertFalse(Nator.IS_LIGHT);

            Nator.applyTheme(ThemePalette.CREAM_ID);
            assertEquals(ThemePalette.CREAM, Nator.currentTheme());
            assertEquals(0xFFE9E1D4, Nator.SHELL_BG);
            assertEquals(0xFF8A5A3B, Nator.SELECTION);
            assertTrue(Nator.IS_LIGHT);
        } finally {
            Nator.applyTheme(ThemePalette.DARK_ID);
        }
        assertEquals(ThemePalette.DARK, Nator.currentTheme());
        assertEquals(0xFF0D0F12, Nator.SHELL_BG);
    }

    private static double contrastRatio(int foreground, int background) {
        double l1 = relativeLuminance(foreground);
        double l2 = relativeLuminance(background);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(((argb >> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}
