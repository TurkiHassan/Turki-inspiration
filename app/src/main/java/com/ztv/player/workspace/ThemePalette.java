package com.ztv.player.workspace;

import com.ztv.player.ui.Tr;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * IPTVnator v0.25.0 theme palettes (Dark, Light, Cream, Mocha, Night Owl, Black OLED),
 * ported value-for-value from {@code apps/web/src/_theme-palettes.scss}.
 */
public final class ThemePalette {
    public static final String DARK_ID = "dark";
    public static final String LIGHT_ID = "light";
    public static final String CREAM_ID = "cream";
    public static final String MOCHA_ID = "mocha";
    public static final String NIGHT_OWL_ID = "night_owl";
    public static final String BLACK_OLED_ID = "black_oled";

    public final String id;
    public final String englishName;
    public final String arabicName;
    public final boolean light;

    // Surfaces
    public final int shellBg;
    public final int railBg;
    public final int headerBg;
    public final int contentBg;
    public final int widgetBg;
    public final int widgetHeaderBg;
    public final int cardHoverBg;
    public final int thumbBg;
    public final int refineBg;
    public final int menuBg;
    public final int dialogBg;
    public final int sidebarBg;
    public final int segmentedBg;

    // Text
    public final int onSurface;
    public final int onSurfaceVariant;
    public final int heading;
    public final int body;
    public final int muted;
    public final int eyebrow;
    public final int description;

    // Selection & focus
    public final int selection;
    public final int selectionText;
    public final int selectionOn;
    public final int selectionSurface;
    public final int selectionSurfaceStrong;
    public final int selectionBorder;
    public final int selectionGlow;
    public final int focusRing;
    public final int focusRingInner;
    public final int hoverOverlay;

    // Lines & inputs
    public final int separator;
    public final int cardBorder;
    public final int rowDivider;
    public final int outlineVariant;
    public final int outline;
    public final int searchBg;
    public final int searchBorder;

    // Accents & controls
    public final int ratingGold;
    public final int ctaBg;
    public final int ctaFg;
    public final int ctaHoverBg;
    public final int ctaMeta;
    public final int liveColor;
    public final int badgeText;
    public final int badgeBg;
    public final int chipBg;
    public final int metaChipBg;
    public final int ghostBg;
    public final int ghostBorder;
    public final int ghostHoverBg;
    public final int ghostHoverBorder;
    public final int controlPrimary;
    public final int controlOnPrimary;
    public final int controlPrimaryHover;
    public final int toggleOffBg;
    public final int snackBg;
    public final int snackFg;
    public final int scrim;
    public final int success;
    public final int error;

    private ThemePalette(Builder b) {
        this.id = b.id;
        this.englishName = b.englishName;
        this.arabicName = b.arabicName;
        this.light = b.light;
        this.shellBg = b.shellBg;
        this.railBg = b.railBg;
        this.headerBg = b.headerBg;
        this.contentBg = b.contentBg;
        this.widgetBg = b.widgetBg;
        this.widgetHeaderBg = b.widgetHeaderBg;
        this.cardHoverBg = b.cardHoverBg;
        this.thumbBg = b.thumbBg;
        this.refineBg = b.refineBg;
        this.menuBg = b.menuBg;
        this.dialogBg = b.dialogBg;
        this.sidebarBg = b.sidebarBg;
        this.segmentedBg = b.segmentedBg;
        this.onSurface = b.onSurface;
        this.onSurfaceVariant = b.onSurfaceVariant;
        this.heading = b.heading;
        this.body = b.body;
        this.muted = b.muted;
        this.eyebrow = b.eyebrow;
        this.description = b.description;
        this.selection = b.selection;
        this.selectionText = b.selectionText;
        this.selectionOn = b.selectionOn;
        this.selectionSurface = withAlpha(b.selection, b.light ? 0.14f : 0.18f);
        this.selectionSurfaceStrong = withAlpha(b.selection, b.light ? 0.22f : 0.28f);
        this.selectionBorder = withAlpha(b.selection, b.light ? 0.52f : 0.62f);
        this.selectionGlow = withAlpha(b.selection, b.light ? 0.34f : 0.44f);
        this.focusRing = b.focusRing;
        this.focusRingInner = b.focusRingInner;
        this.hoverOverlay = b.hoverOverlay;
        this.separator = b.separator;
        this.cardBorder = b.cardBorder;
        this.rowDivider = b.rowDivider;
        this.outlineVariant = b.outlineVariant;
        this.outline = b.outline;
        this.searchBg = b.searchBg;
        this.searchBorder = b.searchBorder;
        this.ratingGold = b.ratingGold;
        this.ctaBg = b.ctaBg;
        this.ctaFg = b.ctaFg;
        this.ctaHoverBg = b.ctaHoverBg;
        this.ctaMeta = b.ctaMeta;
        this.liveColor = b.liveColor;
        this.badgeText = b.muted;
        this.badgeBg = b.badgeBg;
        this.chipBg = b.chipBg;
        this.metaChipBg = b.metaChipBg;
        this.ghostBg = b.ghostBg;
        this.ghostBorder = b.ghostBorder;
        this.ghostHoverBg = b.ghostHoverBg;
        this.ghostHoverBorder = b.ghostHoverBorder;
        this.controlPrimary = b.controlPrimary;
        this.controlOnPrimary = b.controlOnPrimary;
        this.controlPrimaryHover = b.controlPrimaryHover;
        this.toggleOffBg = b.toggleOffBg;
        this.snackBg = b.snackBg;
        this.snackFg = b.snackFg;
        this.scrim = b.scrim;
        this.success = b.success;
        this.error = b.error;
    }

    public String label() {
        return Tr.t(englishName, arabicName);
    }

    /** Pure-Java ARGB alpha multiplier (safe for JVM unit tests without android.graphics.Color). */
    public static int withAlpha(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int scaled = Math.max(0, Math.min(255, Math.round(a * factor)));
        return (scaled << 24) | (argb & 0x00FFFFFF);
    }

    public static final ThemePalette DARK = new Builder(DARK_ID, "Dark", "داكن", false)
            .surfaces(0xFF0D0F12, 0xFF111318, 0xFF111318, 0xFF161A22, 0xFF1E2330,
                    0xFF232840, 0xFF252B3A, 0xFF292A2C, 0xFF1F2022, 0xFF272A31,
                    0xFF121316, 0xFF1A1F2B, 0xF52C313D)
            .text(0xFFE3E2E6, 0xFFE0E2EC, 0xFFD8DCE8, 0xFF8B93A8, 0xFF808AA2, 0xFF8D96B4, 0xFFC7CCDA)
            .selection(0xFF78ADFF, 0xFFA9CAFF, 0xFF071225)
            .focus(0xFFF5F7FC, withAlpha(0xFF0D0F12, 0.85f), 0x14FFFFFF)
            .lines(0x24FFFFFF, 0x12FFFFFF, 0x0FFFFFFF, 0xFF44474E, 0xFF8E9099, 0x0DFFFFFF, 0x17FFFFFF)
            .cta(0xFFF2F4F8, 0xFF0A0E14, 0xFFFFFFFF, 0xFF5A6274)
            .accents(0xFFFFCF5C, 0xFFFF8F8F, 0xFF4ADE80, 0xFFFFB4AB)
            .chips(withAlpha(0xFF5C6478, 0.18f), withAlpha(0xFF292A2C, 0.76f),
                    withAlpha(0xFFE6E1E5, 0.10f), withAlpha(0xFFE6E1E5, 0.12f),
                    withAlpha(0xFFE6E1E5, 0.14f), withAlpha(0xFFE6E1E5, 0.20f), withAlpha(0xFFE6E1E5, 0.24f))
            .controls(0xFFABC7FF, 0xFF002F65, 0xFFC4D7FF, 0xFF2F3036, 0xFFE3E2E6, 0xFF2F3033, 0x99000000)
            .build();

    public static final ThemePalette LIGHT = new Builder(LIGHT_ID, "Light", "فاتح", true)
            .surfaces(0xFFEEF0F3, 0xFFEEF0F3, 0xFFEEF0F3, 0xFFF5F6F8, 0xFFFFFFFF,
                    0xFFFAFBFC, 0xFFF0F2F5, 0xFFE2E5EB, 0xFFE6E9EF, 0xFFFFFFFF,
                    0xFFFFFFFF, 0xFFECEFF4, 0xFFE5E8EE)
            .text(0xFF1D1B1E, 0xFF2D323D, 0xFF1A1D23, 0xFF4A5060, 0xFF535D6D, 0xFF535D6D, 0xFF3E4452)
            .selection(0xFF2F7BFF, 0xFF164FA3, 0xFFEEF4FF)
            .focus(0xFF1D63E0, withAlpha(0xFFFFFFFF, 0.90f), 0x0F000000)
            .lines(0x24000000, 0x1A000000, 0x14000000, 0xFFC4C7D0, 0xFF74777F, 0xB3FFFFFF, 0x1A000000)
            .cta(0xFF1A1D23, 0xFFF5F6F8, 0xFF2A2F3A, withAlpha(0xFFF5F6F8, 0.68f))
            .accents(0xFF7A4A00, 0xFFD12C2C, 0xFF15803D, 0xFFB3261E)
            .chips(withAlpha(0xFF1A1D23, 0.08f), withAlpha(0xFF1A1D23, 0.08f),
                    withAlpha(0xFF1A1D23, 0.08f), withAlpha(0xFF1A1D23, 0.07f),
                    withAlpha(0xFF1A1D23, 0.14f), withAlpha(0xFF1A1D23, 0.13f), withAlpha(0xFF1A1D23, 0.22f))
            .controls(0xFF2F7BFF, 0xFFFFFFFF, 0xFF1D63E0, 0xFFD9DCE3, 0xFF1A1D23, 0xFFF5F6F8, 0x47141820)
            .build();

    public static final ThemePalette CREAM = new Builder(CREAM_ID, "Cream", "كريمي", true)
            .surfaces(0xFFE9E1D4, 0xFFE9E1D4, 0xFFE9E1D4, 0xFFF3EEE4, 0xFFFCF8F0,
                    0xFFF7F1E7, 0xFFEAE1D4, 0xFFE2D8C8, 0xFFE7DFD1, 0xFFFCF8F0,
                    0xFFFCF8F0, 0xFFEDE6DA, 0xFFE6DDD0)
            .text(0xFF302923, 0xFF473D34, 0xFF302923, 0xFF5E5148, 0xFF6D5E51, 0xFF6D5E51, 0xFF4D4239)
            .selection(0xFF8A5A3B, 0xFF74482E, 0xFFFFF8F0)
            .focus(0xFF74482E, withAlpha(0xFFFCF8F0, 0.90f), 0x0F3F2B18)
            .lines(0x293F2B18, 0x1F3F2B18, 0x143F2B18, 0xFFC9BCAD, 0xFF837466, 0xCCFCF8F0, 0x293F2B18)
            .cta(0xFF382B23, 0xFFFCF8F0, 0xFF4B382B, withAlpha(0xFFFCF8F0, 0.75f))
            .accents(0xFF754600, 0xFFD12C2C, 0xFF15803D, 0xFFB3261E)
            .chips(withAlpha(0xFF3F2B18, 0.08f), withAlpha(0xFF3F2B18, 0.09f),
                    withAlpha(0xFF3F2B18, 0.08f), withAlpha(0xFF3F2B18, 0.07f),
                    withAlpha(0xFF3F2B18, 0.16f), withAlpha(0xFF3F2B18, 0.13f), withAlpha(0xFF3F2B18, 0.24f))
            .controls(0xFF8A5A3B, 0xFFFFF8F0, 0xFF74482E, 0xFFDED4C5, 0xFF382B23, 0xFFFCF8F0, 0x47302217)
            .build();

    public static final ThemePalette MOCHA = new Builder(MOCHA_ID, "Mocha", "موكا", false)
            .surfaces(0xFF171310, 0xFF1E1916, 0xFF1E1916, 0xFF251F1B, 0xFF302823,
                    0xFF382F29, 0xFF40352D, 0xFF342C26, 0xFF2B2420, 0xFF352D27,
                    0xFF1E1916, 0xFF221C18, 0xF53A312B)
            .text(0xFFEADDCE, 0xFFE4D6C6, 0xFFF0E3D2, 0xFFC0AD9D, 0xFFC9B6A5, 0xFFC9B6A5, 0xFFD6C5B4)
            .selection(0xFFD5AD89, 0xFFE1BC9B, 0xFF2B1C11)
            .focus(0xFFEDC49E, withAlpha(0xFF171310, 0.85f), 0x14F0E3D2)
            .lines(0x29F0E3D2, 0x18F0E3D2, 0x12F0E3D2, 0xFF56493F, 0xFF9C8B7D, 0x0DF0E3D2, 0x1FF0E3D2)
            .cta(0xFFECDFCD, 0xFF251F1B, 0xFFFFF5E8, 0xFF625345)
            .accents(0xFFEDC485, 0xFFFF8F8F, 0xFF4ADE80, 0xFFFFB4AB)
            .chips(withAlpha(0xFFC9B6A5, 0.16f), withAlpha(0xFF3A312B, 0.82f),
                    withAlpha(0xFFF0E3D2, 0.10f), withAlpha(0xFFF0E3D2, 0.12f),
                    withAlpha(0xFFF0E3D2, 0.16f), withAlpha(0xFFF0E3D2, 0.20f), withAlpha(0xFFF0E3D2, 0.26f))
            .controls(0xFFD5AD89, 0xFF2B1C11, 0xFFEDC49E, 0xFF3E342D, 0xFFF0E3D2, 0xFF251F1B, 0x800F0A06)
            .build();

    public static final ThemePalette NIGHT_OWL = new Builder(NIGHT_OWL_ID, "Night Owl", "كحلي ليلي", false)
            .surfaces(0xFF011627, 0xFF0B2232, 0xFF0B2232, 0xFF071D2B, 0xFF102A3A,
                    0xFF102A3A, 0xFF17384B, 0xFF153246, 0xFF0E2636, 0xFF153246,
                    0xFF0B2232, 0xFF0C2536, 0xF5153246)
            .text(0xFFD6DEEB, 0xFFCFE0F0, 0xFFD6DEEB, 0xFFB8C8D9, 0xFFA5B8CA, 0xFFA5B8CA, 0xFFC2D3E3)
            .selection(0xFF82AAFF, 0xFFB3CCFF, 0xFF011627)
            .focus(0xFFF5F7FC, withAlpha(0xFF011627, 0.85f), 0x14FFFFFF)
            .lines(0x24FFFFFF, 0x14FFFFFF, 0x10FFFFFF, 0xFF2B495D, 0xFF7694AA, 0x0DFFFFFF, 0x17FFFFFF)
            .cta(0xFFD6DEEB, 0xFF011627, 0xFFEDF3FC, 0xFF43586C)
            .accents(0xFFFFCF5C, 0xFFFF8F8F, 0xFF4ADE80, 0xFFFFB4AB)
            .chips(withAlpha(0xFF7694AA, 0.20f), withAlpha(0xFF153246, 0.82f),
                    withAlpha(0xFFD6DEEB, 0.10f), withAlpha(0xFFD6DEEB, 0.12f),
                    withAlpha(0xFFD6DEEB, 0.16f), withAlpha(0xFFD6DEEB, 0.20f), withAlpha(0xFFD6DEEB, 0.24f))
            .controls(0xFF82AAFF, 0xFF011627, 0xFFA7C5FF, 0xFF1B3A4D, 0xFFD6DEEB, 0xFF011627, 0x80011627)
            .build();

    public static final ThemePalette BLACK_OLED = new Builder(BLACK_OLED_ID, "Black OLED", "أسود OLED", false)
            .surfaces(0xFF000000, 0xFF080808, 0xFF080808, 0xFF000000, 0xFF121212,
                    0xFF121212, 0xFF1C1C1C, 0xFF1C1C1C, 0xFF141414, 0xFF1A1A1A,
                    0xFF0E0E0E, 0xFF0D0D0D, 0xF51A1A1A)
            .text(0xFFDEDEDE, 0xFFD4D4D4, 0xFFDEDEDE, 0xFFB8B8B8, 0xFFA3A3A3, 0xFFA3A3A3, 0xFFC6C6C6)
            .selection(0xFF8AB4F8, 0xFFAECBFA, 0xFF000000)
            .focus(0xFFF5F7FC, withAlpha(0xFF000000, 0.85f), 0x14FFFFFF)
            .lines(0x24FFFFFF, 0x16FFFFFF, 0x12FFFFFF, 0xFF303030, 0xFF8E8E8E, 0x0DFFFFFF, 0x1AFFFFFF)
            .cta(0xFFDEDEDE, 0xFF000000, 0xFFEEEEEE, 0xFF505050)
            .accents(0xFFFFCF5C, 0xFFFF8F8F, 0xFF4ADE80, 0xFFFFB4AB)
            .chips(withAlpha(0xFF707070, 0.22f), withAlpha(0xFF202020, 0.85f),
                    withAlpha(0xFFDEDEDE, 0.10f), withAlpha(0xFFDEDEDE, 0.12f),
                    withAlpha(0xFFDEDEDE, 0.16f), withAlpha(0xFFDEDEDE, 0.20f), withAlpha(0xFFDEDEDE, 0.24f))
            .controls(0xFF8AB4F8, 0xFF000000, 0xFFAECBFA, 0xFF242424, 0xFFDEDEDE, 0xFF000000, 0x80000000)
            .build();

    public static final List<ThemePalette> ALL = Collections.unmodifiableList(Arrays.asList(
            DARK, LIGHT, CREAM, MOCHA, NIGHT_OWL, BLACK_OLED));

    public static ThemePalette byId(String id) {
        if (id == null) {
            return DARK;
        }
        String normalized = id.trim().toLowerCase(Locale.ROOT);
        for (ThemePalette palette : ALL) {
            if (palette.id.equals(normalized)) {
                return palette;
            }
        }
        return DARK;
    }

    public static String normalizeId(String id) {
        return byId(id).id;
    }

    private static final class Builder {
        final String id;
        final String englishName;
        final String arabicName;
        final boolean light;
        int shellBg, railBg, headerBg, contentBg, widgetBg, widgetHeaderBg, cardHoverBg,
                thumbBg, refineBg, menuBg, dialogBg, sidebarBg, segmentedBg;
        int onSurface, onSurfaceVariant, heading, body, muted, eyebrow, description;
        int selection, selectionText, selectionOn;
        int focusRing, focusRingInner, hoverOverlay;
        int separator, cardBorder, rowDivider, outlineVariant, outline, searchBg, searchBorder;
        int ctaBg, ctaFg, ctaHoverBg, ctaMeta;
        int ratingGold, liveColor, success, error;
        int badgeBg, chipBg, metaChipBg, ghostBg, ghostBorder, ghostHoverBg, ghostHoverBorder;
        int controlPrimary, controlOnPrimary, controlPrimaryHover, toggleOffBg, snackBg, snackFg, scrim;

        Builder(String id, String englishName, String arabicName, boolean light) {
            this.id = id;
            this.englishName = englishName;
            this.arabicName = arabicName;
            this.light = light;
        }

        Builder surfaces(int shellBg, int railBg, int headerBg, int contentBg, int widgetBg,
                         int widgetHeaderBg, int cardHoverBg, int thumbBg, int refineBg, int menuBg,
                         int dialogBg, int sidebarBg, int segmentedBg) {
            this.shellBg = shellBg;
            this.railBg = railBg;
            this.headerBg = headerBg;
            this.contentBg = contentBg;
            this.widgetBg = widgetBg;
            this.widgetHeaderBg = widgetHeaderBg;
            this.cardHoverBg = cardHoverBg;
            this.thumbBg = thumbBg;
            this.refineBg = refineBg;
            this.menuBg = menuBg;
            this.dialogBg = dialogBg;
            this.sidebarBg = sidebarBg;
            this.segmentedBg = segmentedBg;
            return this;
        }

        Builder text(int onSurface, int onSurfaceVariant, int heading, int body, int muted, int eyebrow, int description) {
            this.onSurface = onSurface;
            this.onSurfaceVariant = onSurfaceVariant;
            this.heading = heading;
            this.body = body;
            this.muted = muted;
            this.eyebrow = eyebrow;
            this.description = description;
            return this;
        }

        Builder selection(int selection, int selectionText, int selectionOn) {
            this.selection = selection;
            this.selectionText = selectionText;
            this.selectionOn = selectionOn;
            return this;
        }

        Builder focus(int focusRing, int focusRingInner, int hoverOverlay) {
            this.focusRing = focusRing;
            this.focusRingInner = focusRingInner;
            this.hoverOverlay = hoverOverlay;
            return this;
        }

        Builder lines(int separator, int cardBorder, int rowDivider, int outlineVariant, int outline, int searchBg, int searchBorder) {
            this.separator = separator;
            this.cardBorder = cardBorder;
            this.rowDivider = rowDivider;
            this.outlineVariant = outlineVariant;
            this.outline = outline;
            this.searchBg = searchBg;
            this.searchBorder = searchBorder;
            return this;
        }

        Builder cta(int ctaBg, int ctaFg, int ctaHoverBg, int ctaMeta) {
            this.ctaBg = ctaBg;
            this.ctaFg = ctaFg;
            this.ctaHoverBg = ctaHoverBg;
            this.ctaMeta = ctaMeta;
            return this;
        }

        Builder accents(int ratingGold, int liveColor, int success, int error) {
            this.ratingGold = ratingGold;
            this.liveColor = liveColor;
            this.success = success;
            this.error = error;
            return this;
        }

        Builder chips(int badgeBg, int chipBg, int metaChipBg, int ghostBg, int ghostBorder, int ghostHoverBg, int ghostHoverBorder) {
            this.badgeBg = badgeBg;
            this.chipBg = chipBg;
            this.metaChipBg = metaChipBg;
            this.ghostBg = ghostBg;
            this.ghostBorder = ghostBorder;
            this.ghostHoverBg = ghostHoverBg;
            this.ghostHoverBorder = ghostHoverBorder;
            return this;
        }

        Builder controls(int controlPrimary, int controlOnPrimary, int controlPrimaryHover,
                         int toggleOffBg, int snackBg, int snackFg, int scrim) {
            this.controlPrimary = controlPrimary;
            this.controlOnPrimary = controlOnPrimary;
            this.controlPrimaryHover = controlPrimaryHover;
            this.toggleOffBg = toggleOffBg;
            this.snackBg = snackBg;
            this.snackFg = snackFg;
            this.scrim = scrim;
            return this;
        }

        ThemePalette build() {
            return new ThemePalette(this);
        }
    }
}
