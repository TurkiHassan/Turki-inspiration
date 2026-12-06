package com.ztv.player.workspace;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ztv.player.ui.Tr;

import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * IPTVnator's design system, ported value-for-value from its dark theme
 * (apps/web/src/m3-theme.scss + the component stylesheets, measured from the running app).
 *
 * <p>Every size in this class is written in IPTVnator CSS pixels as measured on a 1280x720
 * viewport. {@link #px} maps them to device pixels with K = 0.75 dp/px, so a 1080p TV
 * (960x540 dp) shows exactly the layout a 1280x720 browser window shows.
 */
public final class Nator {
    /** dp per IPTVnator CSS pixel (1280 css px -> 960 dp). */
    public static final float K = 0.75f;

    // ─── Surfaces (synced from active ThemePalette) ──────────────────────────
    public static int SHELL_BG = ThemePalette.DARK.shellBg;
    public static int RAIL_BG = ThemePalette.DARK.railBg;
    public static int HEADER_BG = ThemePalette.DARK.headerBg;
    public static int CONTENT_BG = ThemePalette.DARK.contentBg;
    public static int WIDGET_BG = ThemePalette.DARK.widgetBg;
    public static int WIDGET_HEADER_BG = ThemePalette.DARK.widgetHeaderBg;
    public static int CARD_HOVER_BG = ThemePalette.DARK.cardHoverBg;
    public static int THUMB_BG = ThemePalette.DARK.thumbBg;
    public static int REFINE_BG = ThemePalette.DARK.refineBg;
    public static int MENU_BG = ThemePalette.DARK.menuBg;
    public static int DIALOG_BG = ThemePalette.DARK.dialogBg;
    public static int SIDEBAR_BG = ThemePalette.DARK.sidebarBg;
    public static int SEGMENTED_BG = ThemePalette.DARK.segmentedBg;

    // ─── Text ───────────────────────────────────────────────────────────────
    public static int ON_SURFACE = ThemePalette.DARK.onSurface;
    public static int ON_SURFACE_VARIANT = ThemePalette.DARK.onSurfaceVariant;
    public static int HEADING = ThemePalette.DARK.heading;
    public static int BODY = ThemePalette.DARK.body;
    public static int MUTED = ThemePalette.DARK.muted;
    public static int EYEBROW = ThemePalette.DARK.eyebrow;
    public static int DESCRIPTION = ThemePalette.DARK.description;

    // ─── Selection / focus ──────────────────────────────────────────────────
    public static int SELECTION = ThemePalette.DARK.selection;
    public static int SELECTION_TEXT = ThemePalette.DARK.selectionText;
    public static int SELECTION_ON = ThemePalette.DARK.selectionOn;
    public static int SELECTION_SURFACE = ThemePalette.DARK.selectionSurface;
    public static int SELECTION_SURFACE_STRONG = ThemePalette.DARK.selectionSurfaceStrong;
    public static int SELECTION_BORDER = ThemePalette.DARK.selectionBorder;
    public static int SELECTION_GLOW = ThemePalette.DARK.selectionGlow;
    /** High-contrast focus ring so the remote's position stays distinct from selection. */
    public static int FOCUS_RING = ThemePalette.DARK.focusRing;
    public static int FOCUS_RING_INNER = ThemePalette.DARK.focusRingInner;
    public static int HOVER_OVERLAY = ThemePalette.DARK.hoverOverlay;

    // ─── Lines ──────────────────────────────────────────────────────────────
    public static int SEPARATOR = ThemePalette.DARK.separator;
    public static int CARD_BORDER = ThemePalette.DARK.cardBorder;
    public static int ROW_DIVIDER = ThemePalette.DARK.rowDivider;
    public static int OUTLINE_VARIANT = ThemePalette.DARK.outlineVariant;
    public static int OUTLINE = ThemePalette.DARK.outline;
    public static int SEARCH_BG = ThemePalette.DARK.searchBg;
    public static int SEARCH_BORDER = ThemePalette.DARK.searchBorder;

    // ─── Accents & controls ─────────────────────────────────────────────────
    public static final int RATING_GREEN = 0xFF4ADE80;
    public static int RATING_GOLD = ThemePalette.DARK.ratingGold;
    public static int CTA_BG = ThemePalette.DARK.ctaBg;
    public static int CTA_FG = ThemePalette.DARK.ctaFg;
    public static int CTA_HOVER_BG = ThemePalette.DARK.ctaHoverBg;
    public static int CTA_META = ThemePalette.DARK.ctaMeta;
    public static int LIVE_COLOR = ThemePalette.DARK.liveColor;
    public static final int LIVE_BADGE = 0xFFD32F2F;
    public static final int PLAYER_ACCENT = 0xFF3474E8;
    public static final int PLAYER_TEXT = 0xFFE7ECF3;
    public static final int PLAYER_MUTED = 0xFF8E96A8;
    public static final int TYPE_MOVIE = 0xFF42A5F5;
    public static final int TYPE_SERIES = 0xFFAB47BC;
    public static final int TYPE_LIVE = 0xFFEF5350;
    public static int BADGE_TEXT = ThemePalette.DARK.badgeText;
    public static int BADGE_BG = ThemePalette.DARK.badgeBg;
    public static int CHIP_BG = ThemePalette.DARK.chipBg;
    public static int META_CHIP_BG = ThemePalette.DARK.metaChipBg;
    public static int GHOST_BG = ThemePalette.DARK.ghostBg;
    public static int GHOST_BORDER = ThemePalette.DARK.ghostBorder;
    public static int GHOST_HOVER_BG = ThemePalette.DARK.ghostHoverBg;
    public static int GHOST_HOVER_BORDER = ThemePalette.DARK.ghostHoverBorder;
    public static int CONTROL_PRIMARY = ThemePalette.DARK.controlPrimary;
    public static int CONTROL_ON_PRIMARY = ThemePalette.DARK.controlOnPrimary;
    public static int CONTROL_PRIMARY_HOVER = ThemePalette.DARK.controlPrimaryHover;
    public static int TOGGLE_OFF_BG = ThemePalette.DARK.toggleOffBg;
    public static int SNACK_BG = ThemePalette.DARK.snackBg;
    public static int SNACK_FG = ThemePalette.DARK.snackFg;
    public static int SCRIM = ThemePalette.DARK.scrim;
    public static int SUCCESS = ThemePalette.DARK.success;
    public static int ERROR = ThemePalette.DARK.error;
    public static boolean IS_LIGHT = ThemePalette.DARK.light;

    private static ThemePalette activeTheme = ThemePalette.DARK;

    // ─── Typography ─────────────────────────────────────────────────────────
    /** Smallest text size (CSS px): anything smaller is unreadable from the sofa on a 1080p TV. */
    public static final float MIN_TEXT_CSS = 13f;

    public static final int W400 = 400;
    public static final int W500 = 500;
    public static final int W600 = 600;
    public static final int W700 = 700;

    private static Typeface regular;
    private static Typeface medium;
    private static Typeface semiBold;
    private static Typeface bold;
    private static Typeface icons;
    private static final Map<String, String> ICON_GLYPHS = new HashMap<>();

    private Nator() {
    }

    public static ThemePalette currentTheme() {
        return activeTheme;
    }

    /** Applies one of IPTVnator v0.25.0's six theme palettes to all design tokens. */
    public static void applyTheme(String themeId) {
        ThemePalette palette = ThemePalette.byId(themeId);
        activeTheme = palette;
        IS_LIGHT = palette.light;
        SHELL_BG = palette.shellBg;
        RAIL_BG = palette.railBg;
        HEADER_BG = palette.headerBg;
        CONTENT_BG = palette.contentBg;
        WIDGET_BG = palette.widgetBg;
        WIDGET_HEADER_BG = palette.widgetHeaderBg;
        CARD_HOVER_BG = palette.cardHoverBg;
        THUMB_BG = palette.thumbBg;
        REFINE_BG = palette.refineBg;
        MENU_BG = palette.menuBg;
        DIALOG_BG = palette.dialogBg;
        SIDEBAR_BG = palette.sidebarBg;
        SEGMENTED_BG = palette.segmentedBg;
        ON_SURFACE = palette.onSurface;
        ON_SURFACE_VARIANT = palette.onSurfaceVariant;
        HEADING = palette.heading;
        BODY = palette.body;
        MUTED = palette.muted;
        EYEBROW = palette.eyebrow;
        DESCRIPTION = palette.description;
        SELECTION = palette.selection;
        SELECTION_TEXT = palette.selectionText;
        SELECTION_ON = palette.selectionOn;
        SELECTION_SURFACE = palette.selectionSurface;
        SELECTION_SURFACE_STRONG = palette.selectionSurfaceStrong;
        SELECTION_BORDER = palette.selectionBorder;
        SELECTION_GLOW = palette.selectionGlow;
        FOCUS_RING = palette.focusRing;
        FOCUS_RING_INNER = palette.focusRingInner;
        HOVER_OVERLAY = palette.hoverOverlay;
        SEPARATOR = palette.separator;
        CARD_BORDER = palette.cardBorder;
        ROW_DIVIDER = palette.rowDivider;
        OUTLINE_VARIANT = palette.outlineVariant;
        OUTLINE = palette.outline;
        SEARCH_BG = palette.searchBg;
        SEARCH_BORDER = palette.searchBorder;
        RATING_GOLD = palette.ratingGold;
        CTA_BG = palette.ctaBg;
        CTA_FG = palette.ctaFg;
        CTA_HOVER_BG = palette.ctaHoverBg;
        CTA_META = palette.ctaMeta;
        LIVE_COLOR = palette.liveColor;
        BADGE_TEXT = palette.badgeText;
        BADGE_BG = palette.badgeBg;
        CHIP_BG = palette.chipBg;
        META_CHIP_BG = palette.metaChipBg;
        GHOST_BG = palette.ghostBg;
        GHOST_BORDER = palette.ghostBorder;
        GHOST_HOVER_BG = palette.ghostHoverBg;
        GHOST_HOVER_BORDER = palette.ghostHoverBorder;
        CONTROL_PRIMARY = palette.controlPrimary;
        CONTROL_ON_PRIMARY = palette.controlOnPrimary;
        CONTROL_PRIMARY_HOVER = palette.controlPrimaryHover;
        TOGGLE_OFF_BG = palette.toggleOffBg;
        SNACK_BG = palette.snackBg;
        SNACK_FG = palette.snackFg;
        SCRIM = palette.scrim;
        SUCCESS = palette.success;
        ERROR = palette.error;
    }

    /** Loads the bundled DM Sans faces and the Material Icons font + ligature map once. */
    public static synchronized void init(Context context) {
        if (regular != null) {
            return;
        }
        AssetManager assets = context.getAssets();
        regular = Typeface.createFromAsset(assets, "fonts/DMSans-Regular.ttf");
        medium = Typeface.createFromAsset(assets, "fonts/DMSans-Medium.ttf");
        semiBold = Typeface.createFromAsset(assets, "fonts/DMSans-SemiBold.ttf");
        bold = Typeface.createFromAsset(assets, "fonts/DMSans-Bold.ttf");
        icons = Typeface.createFromAsset(assets, "fonts/MaterialIcons-Regular.ttf");
        try (InputStream in = assets.open("fonts/MaterialIcons-Regular.json")) {
            byte[] bytes = new byte[in.available()];
            int read = 0;
            while (read < bytes.length) {
                int n = in.read(bytes, read, bytes.length - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
            JSONObject map = new JSONObject(new String(bytes, 0, read, StandardCharsets.UTF_8));
            Iterator<String> keys = map.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                int code = Integer.parseInt(map.getString(key), 16);
                ICON_GLYPHS.put(key, new String(Character.toChars(code)));
            }
        } catch (Exception ignored) {
            // Icons fall back to blank glyphs; text still renders.
        }
    }

    public static Typeface face(int weight) {
        if (weight >= 700) {
            return bold;
        }
        if (weight >= 600) {
            return semiBold;
        }
        if (weight >= 500) {
            return medium;
        }
        return regular;
    }

    public static Typeface iconFace() {
        return icons;
    }

    // ─── Units ──────────────────────────────────────────────────────────────

    /** IPTVnator CSS px -> device px. */
    public static int px(Context context, float css) {
        return Math.round(css * K * context.getResources().getDisplayMetrics().density);
    }

    public static float fpx(Context context, float css) {
        return css * K * context.getResources().getDisplayMetrics().density;
    }

    public static int alpha(int color, float alpha) {
        return Color.argb(Math.round(Color.alpha(color) * alpha), Color.red(color), Color.green(color), Color.blue(color));
    }

    // ─── Text & icons ───────────────────────────────────────────────────────

    public static TextView text(Context context, CharSequence value, float cssSize, int weight, int color) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setIncludeFontPadding(false);
        view.setTypeface(face(weight));
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, Math.max(cssSize, MIN_TEXT_CSS) * K);
        view.setTextColor(color);
        return view;
    }

    public static TextView line(Context context, CharSequence value, float cssSize, int weight, int color) {
        TextView view = text(context, value, cssSize, weight, color);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        // Labels start at the reading-order start edge, whatever script they are in.
        view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        return view;
    }

    /** Sets a CSS line-height (px) on a text view. */
    public static void lineHeight(TextView view, float cssLineHeight) {
        Context context = view.getContext();
        float target = fpx(context, cssLineHeight);
        float font = view.getPaint().getFontMetrics(null);
        view.setLineSpacing(Math.max(0f, target - font), 1f);
    }

    public static void letterSpacing(TextView view, float cssEm) {
        view.setLetterSpacing(cssEm);
    }

    public static String glyph(String iconName) {
        String glyph = ICON_GLYPHS.get(iconName);
        return glyph == null ? "" : glyph;
    }

    /** A Material Icons glyph rendered exactly as IPTVnator's mat-icon (font-size = box size). */
    public static TextView icon(Context context, String name, float cssSize, int color) {
        TextView view = new TextView(context);
        view.setTypeface(icons);
        view.setText(glyph(name));
        view.setIncludeFontPadding(false);
        view.setTextSize(TypedValue.COMPLEX_UNIT_DIP, cssSize * K);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        mirror(view, name);
        return view;
    }

    public static void setIcon(TextView view, String name) {
        view.setText(glyph(name));
        mirror(view, name);
    }

    private static final Set<String> DIRECTIONAL = new HashSet<>(Arrays.asList(
            "arrow_back", "arrow_forward", "chevron_left", "chevron_right", "navigate_next", "navigate_before",
            "keyboard_arrow_left", "keyboard_arrow_right", "arrow_back_ios", "arrow_forward_ios", "open_in_new",
            "playlist_play", "logout", "login", "reply", "redo", "undo", "sort", "notes", "subject", "segment"));

    /** Arrows and other pointing icons face the reading direction. */
    private static void mirror(TextView view, String name) {
        view.setScaleX(Tr.arabic() && DIRECTIONAL.contains(name) ? -1f : 1f);
    }

    // ─── Shapes ─────────────────────────────────────────────────────────────

    public static GradientDrawable rounded(Context context, int fill, float cssRadius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(fpx(context, cssRadius));
        return drawable;
    }

    public static GradientDrawable roundedStroke(Context context, int fill, float cssRadius, float cssStroke, int stroke) {
        GradientDrawable drawable = rounded(context, fill, cssRadius);
        drawable.setStroke(Math.max(1, px(context, cssStroke)), stroke);
        return drawable;
    }

    public static GradientDrawable pill(Context context, int fill) {
        return rounded(context, fill, 999f);
    }

    public static GradientDrawable oval(int fill) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(fill);
        return drawable;
    }

    /**
     * IPTVnator's shared selection recipe: 135deg gradient strong -> surface, a 1px
     * selection border, plus the inset 1px ring (drawn as a second stroke).
     */
    public static Drawable selection(Context context, float cssRadius) {
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{SELECTION_SURFACE_STRONG, SELECTION_SURFACE});
        fill.setCornerRadius(fpx(context, cssRadius));
        fill.setStroke(Math.max(1, px(context, 1.5f)), SELECTION_BORDER);
        return fill;
    }

    /** Rail-link active recipe (145deg instead of 135deg). */
    public static Drawable railSelection(Context context) {
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{SELECTION_SURFACE_STRONG, SELECTION_SURFACE});
        fill.setCornerRadius(fpx(context, 14));
        fill.setStroke(Math.max(1, px(context, 1.2f)), SELECTION_BORDER);
        return fill;
    }

    /**
     * TV focus ring, drawn inside the element: a white outer stroke with a thin dark line inside it,
     * so it reads on dark surfaces, on bright posters and on the white call-to-action button alike.
     */
    public static Drawable focusRing(Context context, float cssRadius) {
        int outer = Math.max(3, px(context, 3.5f));
        int inner = Math.max(1, px(context, 1.5f));
        GradientDrawable white = new GradientDrawable();
        white.setColor(Color.TRANSPARENT);
        white.setCornerRadius(fpx(context, cssRadius));
        white.setStroke(outer, FOCUS_RING);
        GradientDrawable dark = new GradientDrawable();
        dark.setColor(Color.TRANSPARENT);
        dark.setCornerRadius(Math.max(0f, fpx(context, cssRadius) - outer));
        dark.setStroke(inner, FOCUS_RING_INNER);
        LayerDrawable ring = new LayerDrawable(new Drawable[]{white, dark});
        ring.setLayerInset(1, outer, outer, outer, outer);
        return ring;
    }

    /** Foreground that shows the keyboard focus ring only while the view is focused. */
    public static Drawable focusForeground(Context context, float cssRadius) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focusRing(context, cssRadius));
        states.addState(new int[]{}, new GradientDrawable());
        return states;
    }

    /** Background swap between rest and focused (IPTVnator :hover == TV focus). */
    public static Drawable states(Drawable rest, Drawable focused) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_focused}, focused);
        states.addState(new int[]{}, rest);
        return states;
    }

    public static Drawable layers(Drawable... drawables) {
        return new LayerDrawable(drawables);
    }

    /** Makes a view a D-pad stop with IPTVnator's focus ring. */
    public static void focusable(View view, float cssRadius) {
        view.setFocusable(true);
        view.setFocusableInTouchMode(false);
        view.setClickable(true);
        view.setForeground(focusForeground(view.getContext(), cssRadius));
    }

    /** mat-card:hover — lift 3px and cast the soft card shadow, used as the TV focus state. */
    public static void liftOnFocus(View view, View target, float cssLift) {
        Context context = view.getContext();
        float lift = -fpx(context, cssLift);
        float z = fpx(context, 8);
        View.OnFocusChangeListener previous = view.getOnFocusChangeListener();
        view.setOnFocusChangeListener((v, focused) -> {
            target.animate().translationY(focused ? lift : 0f).translationZ(focused ? z : 0f)
                    .setDuration(180).setInterpolator(new DecelerateInterpolator()).start();
            if (previous != null) {
                previous.onFocusChange(v, focused);
            }
        });
    }

    // ─── Layout helpers ─────────────────────────────────────────────────────

    public static LinearLayout row(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    public static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    public static LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams size(Context context, float cssWidth, float cssHeight) {
        return new LinearLayout.LayoutParams(
                cssWidth < 0 ? (int) cssWidth : px(context, cssWidth),
                cssHeight < 0 ? (int) cssHeight : px(context, cssHeight));
    }

    public static LinearLayout.LayoutParams weight(float weight) {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight);
    }

    public static LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    /** Margins by reading order: "left" is the start side, so Arabic mirrors them. */
    public static <T extends LinearLayout.LayoutParams> T margins(Context context, T params,
                                                               float left, float top, float right, float bottom) {
        params.setMargins(0, px(context, top), 0, px(context, bottom));
        params.setMarginStart(px(context, left));
        params.setMarginEnd(px(context, right));
        return params;
    }

    /** Padding by reading order: "left" is the start side, so Arabic mirrors it. */
    public static void pad(View view, float left, float top, float right, float bottom) {
        Context context = view.getContext();
        view.setPaddingRelative(px(context, left), px(context, top), px(context, right), px(context, bottom));
    }

    public static View spacer(Context context) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        return view;
    }

    public static View hairline(Context context, int color) {
        View view = new View(context);
        view.setBackgroundColor(color);
        return view;
    }

    /** `app-count-badge`: 12.48px/500 muted pill. */
    public static TextView countBadge(Context context, CharSequence value) {
        TextView badge = text(context, value, 12.48f, W500, BADGE_TEXT);
        badge.setBackground(pill(context, BADGE_BG));
        pad(badge, 8, 2, 8, 2);
        badge.setGravity(Gravity.CENTER);
        return badge;
    }

    /** `category-subtitle`/`category-count` chip: 12.48px/500 on the refine surface. */
    public static TextView countChip(Context context, CharSequence value, int textColor) {
        TextView chip = text(context, value, 12.48f, W500, textColor);
        chip.setBackground(pill(context, REFINE_BG));
        pad(chip, 8, 3, 8, 3);
        chip.setGravity(Gravity.CENTER);
        return chip;
    }

    /** `app-meta-chip`: 12px/500 pill on a 10% on-surface wash. */
    public static TextView metaChip(Context context, CharSequence value, int color, int weight) {
        TextView chip = text(context, value, 12f, weight, color);
        chip.setBackground(pill(context, META_CHIP_BG));
        pad(chip, 9, 4, 9, 4);
        return chip;
    }

    public static String plural(int count, String singular, String plural) {
        return count + " " + (count == 1 ? singular : plural);
    }

    /** {@link #plural} with Arabic number agreement (see {@link Tr#count}). */
    public static String plural(int count, String singular, String plural,
                                String arOne, String arTwo, String arFew, String arMany) {
        return Tr.count(count, singular, plural, arOne, arTwo, arFew, arMany);
    }
}
