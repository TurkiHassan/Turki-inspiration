package com.ztv.player.workspace;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.ztv.player.AudioDelayPolicy;
import com.ztv.player.BuildConfig;
import com.ztv.player.data.BackupManager;
import com.ztv.player.data.KidsPolicy;
import com.ztv.player.data.KidsStore;
import com.ztv.player.data.ServerAddressPolicy;
import com.ztv.player.data.SettingsStore;
import com.ztv.player.data.XtreamContentType;
import com.ztv.player.ui.Tr;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

/**
 * `/workspace/settings/:section`: the grouped section nav (App / Library / Data + About in
 * the footer) and the section page with its heading, description and setting cards.
 */
public final class SettingsPage extends Page {
    static final String PREF_COVER_SIZE = "cover_size";
    static final String PREF_SHOW_TITLES = "show_cover_titles";
    static final String PREF_RAIL_CONTINUE = "rail_continue";
    static final String PREF_RAIL_LIVE_FAVORITES = "rail_live_favorites";
    static final String PREF_RAIL_RECENT_LIVE = "rail_recent_live";
    static final String PREF_RAIL_FAVORITE_VOD = "rail_favorite_vod";
    static final String PREF_RAIL_SOURCES = "rail_sources";
    static final String PREF_RAIL_RECENTLY_ADDED = "rail_recently_added";
    static final int REQUEST_EXPORT = 701;
    static final int REQUEST_IMPORT = 702;

    private final String[][] NAV = {
            {"APP", null, null},
            {"general", Tr.t("General", "عام"), "tune"},
            {"appearance", Tr.t("Appearance", "المظهر"), "palette"},
            {"kids", Tr.t("Family mode", "الوضع العائلي"), "family_restroom"},
            {"playback", Tr.t("Playback", "التشغيل"), "play_circle"},
            {"dashboard", Tr.t("Dashboard", "الرئيسية"), "dashboard"},
            {"LIBRARY", null, null},
            {"categories", Tr.t("Categories", "الفئات"), "movie"},
            {"DATA", null, null},
            {"backup", Tr.t("Backup & data", "النسخ الاحتياطي والبيانات"), "backup"},
    };

    private final Context context;
    private String sectionKey = "general";
    private String pendingFocusTag;
    private boolean kidsUnlocked;
    private LinearLayout nav;
    private FrameLayout body;
    private View firstControl;

    public SettingsPage(WorkspaceActivity host) {
        this(host, null, null);
    }

    public SettingsPage(WorkspaceActivity host, String initialSection, String initialFocusTag) {
        super(host);
        this.context = host;
        if (isKnownSection(initialSection)) {
            this.sectionKey = initialSection;
        }
        this.pendingFocusTag = initialFocusTag;
    }

    private static boolean isKnownSection(String key) {
        if (key == null) {
            return false;
        }
        switch (key) {
            case "general":
            case "appearance":
            case "kids":
            case "playback":
            case "dashboard":
            case "categories":
            case "backup":
            case "about":
                return true;
            default:
                return false;
        }
    }

    @Override
    public Section section() {
        return Section.SETTINGS;
    }

    @Override
    public String searchScope() {
        return "";
    }

    @Override
    public String searchPlaceholder() {
        return Tr.t("Search settings...", "ابحث في الإعدادات...");
    }

    private static final String[][] SEARCH_INDEX = {
            {"general", "general startup start language arabic english voice لغة عربي عام بدء صوت"},
            {"appearance", "appearance theme palette dark light cream mocha night owl black oled cover size titles covers screen edges overscan مظهر ثيم ألوان داكن فاتح كريمي موكا ليلي أسود أغلفة حواف"},
            {"kids", "family kids children child parental parent pin lock bedtime limit time عائلي العائلي عائلة أطفال الأطفال"},
            {"playback", "playback player auto-play autoplay next episode recently viewed history size"},
            {"dashboard", "dashboard rails continue watching favorites recently added sources live"},
            {"categories", "categories category hide hidden manage library epg guide program catalogs live movies series فئات مكتبة دليل البرامج أقسام"},
            {"backup", "backup export import restore data cache clear sign out logout"},
            {"about", "about version server interface iptvnator license"},
    };

    @Override
    public void onSearch(String query) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.length() < 2) {
            return;
        }
        for (String[] entry : SEARCH_INDEX) {
            if (entry[1].contains(needle) && !entry[0].equals(sectionKey)) {
                sectionKey = entry[0];
                restyleNav();
                renderSection();
                return;
            }
        }
    }

    @Override
    public void onShown() {
        // Coming back from the Kids content picker: refresh its summary.
        if ("kids".equals(sectionKey) && body != null) {
            renderSection();
        }
    }

    @Override
    public void requestInitialFocus() {
        if (pendingFocusTag != null && body != null) {
            View target = body.findViewWithTag(pendingFocusTag);
            pendingFocusTag = null;
            if (target != null) {
                target.requestFocus();
                return;
            }
        }
        View selected = nav == null ? null : nav.findViewWithTag("nav-" + sectionKey);
        if (selected != null) {
            selected.requestFocus();
        }
    }

    // ─── Nav panel ──────────────────────────────────────────────────────────

    @Override
    protected View buildContextPanel() {
        LinearLayout panel = Nator.column(context);
        TextView title = Nator.text(context, Tr.t("Settings", "الإعدادات"), 20, Nator.W600, Nator.HEADING);
        Nator.pad(title, 6, 2, 6, 14);
        panel.addView(title);
        nav = Nator.column(context);
        Nator.pad(nav, 8, 0, 8, 0);
        for (String[] entry : NAV) {
            if (entry[1] == null) {
                TextView group = Nator.text(context, groupLabel(entry[0]), 11, Nator.W600, Nator.MUTED);
                group.setLetterSpacing(0.06f);
                Nator.pad(group, 10, nav.getChildCount() == 0 ? 0 : 14, 10, 6);
                nav.addView(group);
            } else {
                nav.addView(navItem(entry[0], entry[1], entry[2], null), Nator.margins(context, new LinearLayout.LayoutParams(-1, Nator.px(context, 34)), 0, 0, 0, 2));
            }
        }
        panel.addView(nav, new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout footer = Nator.column(context);
        footer.addView(Nator.hairline(context, Nator.SEPARATOR), new LinearLayout.LayoutParams(-1, Math.max(1, Nator.px(context, 1))));
        LinearLayout footerItems = Nator.column(context);
        Nator.pad(footerItems, 8, 8, 8, 4);
        footerItems.addView(navItem("about", Tr.t("About", "حول التطبيق"), "info", BuildConfig.VERSION_NAME), new LinearLayout.LayoutParams(-1, Nator.px(context, 34)));
        footer.addView(footerItems);
        panel.addView(footer);
        return panel;
    }

    private View navItem(String key, String label, String icon, String meta) {
        LinearLayout item = Nator.row(context);
        item.setTag("nav-" + key);
        Nator.pad(item, 10, 0, 10, 0);
        Nator.focusable(item, 8);
        TextView glyph = Nator.icon(context, icon, 18, Nator.MUTED);
        item.addView(glyph, Nator.margins(context, Nator.size(context, 18, 18), 0, 0, 10, 0));
        TextView text = Nator.line(context, label, 14, Nator.W500, Nator.ON_SURFACE_VARIANT);
        item.addView(text, new LinearLayout.LayoutParams(0, -2, 1f));
        if (meta != null) {
            item.addView(Nator.text(context, meta, 11, Nator.W500, Nator.MUTED));
        }
        Runnable style = () -> {
            boolean active = key.equals(sectionKey);
            boolean focused = item.isFocused();
            item.setBackground(active ? Nator.rounded(context, Nator.SELECTION_SURFACE, 8)
                    : focused ? Nator.rounded(context, Nator.HOVER_OVERLAY, 8) : null);
            glyph.setTextColor(active ? Nator.SELECTION : Nator.MUTED);
            text.setTextColor(active ? Nator.SELECTION_TEXT : focused ? Nator.ON_SURFACE : Nator.ON_SURFACE_VARIANT);
        };
        item.setOnFocusChangeListener((v, focused) -> style.run());
        item.setOnClickListener(v -> {
            sectionKey = key;
            restyleNav();
            renderSection();
        });
        // → goes to the open section's first control rather than the nearest view.
        item.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == Widgets.forwardKey()
                    && firstControl != null && firstControl.isShown()) {
                firstControl.requestFocus();
                return true;
            }
            return false;
        });
        item.setTag(R_STYLE, style);
        style.run();
        return item;
    }

    private static final int R_STYLE = 0x7f0e0001;

    private void restyleNav() {
        restyle(nav);
        View footer = nav.getRootView();
        View about = footer == null ? null : footer.findViewWithTag("nav-about");
        if (about != null && about.getTag(R_STYLE) instanceof Runnable) {
            ((Runnable) about.getTag(R_STYLE)).run();
        }
    }

    private void restyle(LinearLayout group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            Object style = group.getChildAt(i).getTag(R_STYLE);
            if (style instanceof Runnable) {
                ((Runnable) style).run();
            }
        }
    }

    // ─── Section body ───────────────────────────────────────────────────────

    @Override
    protected View buildContent() {
        body = new FrameLayout(context);
        renderSection();
        return body;
    }

    private void renderSection() {
        body.removeAllViews();
        firstControl = null;
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout page = Nator.column(context);
        Nator.pad(page, 30, 28, 30, 40);
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
        switch (sectionKey) {
            case "playback":
                heading(page, Tr.t("Playback", "التشغيل"), Tr.t("How streams start, continue and what the player remembers.", "كيف يبدأ البث ويستمر، وما يتذكره المشغّل."));
                LinearLayout player = card(page, Tr.t("Player", "المشغّل"));
                toggleRow(player, Tr.t("Auto-play next episode", "تشغيل الحلقة التالية تلقائيًا"), Tr.t("When an episode ends, the next one in the season starts automatically.", "عند انتهاء الحلقة تبدأ الحلقة التالية من الموسم تلقائيًا."),
                        host.settings.autoPlayNextEpisode(), value -> host.settings.setAutoPlayNextEpisode(value));
                toggleRow(player, Tr.t("Match frame rate", "مطابقة معدل الإطارات"), Tr.t("Switch the TV refresh rate to the video's (e.g. 50 Hz for sports) for smoother motion. Some TVs blank briefly when it switches.", "يضبط معدل تحديث الشاشة على معدل الفيديو (مثل 50 هرتز للرياضة) لحركة أنعم. قد تُظلم بعض الشاشات لحظةً عند التبديل."),
                        host.settings.matchFrameRate(), value -> host.settings.setMatchFrameRate(value));
                toggleRow(player, Tr.t("Stay close to live", "البقاء قريبًا من البث المباشر"), Tr.t("After a live channel stalls, play slightly faster until it catches back up to live.", "بعد توقف القناة المباشرة يُسرَّع التشغيل قليلًا حتى يلحق بالبث المباشر."),
                        host.settings.stayNearLive(), value -> host.settings.setStayNearLive(value));
                toggleRow(player, Tr.t("Tunneled playback", "التشغيل النفقي"), Tr.t("Let the TV hardware keep audio and video in sync. Turn off if you get a black screen or no sound.", "يترك للجهاز مزامنة الصوت والصورة. أوقفه إن ظهرت شاشة سوداء أو انقطع الصوت."),
                        host.settings.tunneledPlayback(), value -> host.settings.setTunneledPlayback(value));
                segmentedRow(player, Tr.t("Live buffer", "ذاكرة البث المباشر"), Tr.t("Large waits a little longer to start but stalls less on weak connections.", "«كبيرة» تتأخر قليلًا في البدء، لكنها تتوقف أقل مع الاتصال الضعيف."),
                        new String[]{SettingsStore.LIVE_BUFFER_NORMAL, SettingsStore.LIVE_BUFFER_LARGE},
                        new String[]{"speed", "storage"},
                        host.settings.liveBuffer(), value -> host.settings.setLiveBuffer(value));
                segmentedRow(player, Tr.t("Audio decoder", "مفكك الصوت"), Tr.t("FFmpeg decodes audio in software. Try it if a channel has no sound or crackles.", "FFmpeg يفك الصوت برمجيًا. جرّبه إن كانت القناة بلا صوت أو فيها تقطيع."),
                        new String[]{SettingsStore.AUDIO_DECODER_DEVICE, SettingsStore.AUDIO_DECODER_FFMPEG},
                        new String[]{"memory", "graphic_eq"},
                        host.settings.audioDecoder(), value -> host.settings.setAudioDecoder(value));
                String[] delayIcons = new String[AudioDelayPolicy.OPTIONS.length];
                Arrays.fill(delayIcons, "sync");
                segmentedRow(player, Tr.t("Audio delay (ms)", "تأخير الصوت (ملّي ثانية)"), Tr.t("Shift the sound if it is out of sync with the picture. Positive plays audio later.", "أزِح الصوت إن لم يتزامن مع الصورة. القيمة الموجبة تؤخر الصوت."),
                        AudioDelayPolicy.OPTIONS, delayIcons, AudioDelayPolicy.label(host.settings.audioDelayMs()),
                        value -> host.settings.setAudioDelayMs(AudioDelayPolicy.parse(value)));
                segmentedRow(player, Tr.t("Recently viewed size", "عدد «شوهد مؤخرًا»"), Tr.t("How many channels and titles Recently viewed keeps per type.", "عدد القنوات والعناوين التي يحتفظ بها «شوهد مؤخرًا» لكل نوع."),
                        new String[]{"10", "15", "30"}, new String[]{"history", "history", "history"},
                        String.valueOf(host.settings.recentChannelsCount()), value -> host.settings.setRecentChannelsCount(Integer.parseInt(value)));
                break;
            case "dashboard":
                heading(page, Tr.t("Dashboard", "الرئيسية"), Tr.t("Choose which rails the dashboard shows. Empty rails hide themselves.", "اختر الصفوف التي تظهر في الرئيسية. الصفوف الفارغة تختفي تلقائيًا."));
                LinearLayout rails = card(page, Tr.t("Rails", "الصفوف"));
                railToggle(rails, PREF_RAIL_CONTINUE, Tr.t("Continue Watching", "تابع المشاهدة"), Tr.t("Unfinished movies and episodes.", "الأفلام والحلقات التي لم تكتمل."));
                railToggle(rails, PREF_RAIL_LIVE_FAVORITES, Tr.t("Live now on your favorites", "الآن على قنواتك المفضلة"), Tr.t("Your favorite channels.", "قنواتك المفضلة."));
                railToggle(rails, PREF_RAIL_RECENT_LIVE, Tr.t("Recently watched live TV", "قنوات شوهدت مؤخرًا"), Tr.t("Channels you opened lately.", "القنوات التي فتحتها مؤخرًا."));
                railToggle(rails, PREF_RAIL_FAVORITE_VOD, Tr.t("Favorite movies & series", "الأفلام والمسلسلات المفضلة"), Tr.t("Titles you marked as favorites.", "العناوين التي أضفتها إلى المفضلة."));
                railToggle(rails, PREF_RAIL_SOURCES, Tr.t("Recently Used Sources", "المصادر المستخدمة مؤخرًا"), Tr.t("Your Xtream playlist.", "اشتراك Xtream الخاص بك."));
                railToggle(rails, PREF_RAIL_RECENTLY_ADDED, Tr.t("Recently Added on Xtream", "أُضيف حديثًا"), Tr.t("The newest movies and series.", "أحدث الأفلام والمسلسلات."));
                break;
            case "categories":
                heading(page, Tr.t("Library & Categories", "المكتبة والفئات"), Tr.t("Choose which Xtream catalogs to load, control EPG, and hide categories you never watch.", "اختر أقسام Xtream التي يتم تحميلها، وتحكم في دليل البرامج، وأخفِ الفئات التي لا تشاهدها."));
                LinearLayout catalogs = card(page, Tr.t("Xtream catalogs", "أقسام المكتبة"));
                toggleRow(catalogs, Tr.t("Live TV", "القنوات المباشرة"),
                        Tr.t("Show the Live TV section and load live channels. Turning it off keeps your saved favorites and history.", "إظهار قسم القنوات وتحميل البث المباشر. إيقافه يحتفظ بمفضلتك وسجلك."),
                        host.settings.isCatalogEnabled(XtreamContentType.LIVE), value -> {
                            host.settings.setCatalogEnabled(XtreamContentType.LIVE, value);
                            host.applyCatalogSettings();
                        });
                toggleRow(catalogs, Tr.t("Movies", "الأفلام"),
                        Tr.t("Show the Movies section and load VOD titles. Disabling preserves watch progress.", "إظهار قسم الأفلام وتحميل المكتبة. إيقافه يحتفظ بتقدم المشاهدة."),
                        host.settings.isCatalogEnabled(XtreamContentType.MOVIE), value -> {
                            host.settings.setCatalogEnabled(XtreamContentType.MOVIE, value);
                            host.applyCatalogSettings();
                        });
                toggleRow(catalogs, Tr.t("Series", "المسلسلات"),
                        Tr.t("Show the Series section and load TV shows. Disabling preserves episode progress.", "إظهار قسم المسلسلات وتحميل المواسم. إيقافه يحتفظ بتقدم الحلقات."),
                        host.settings.isCatalogEnabled(XtreamContentType.SERIES), value -> {
                            host.settings.setCatalogEnabled(XtreamContentType.SERIES, value);
                            host.applyCatalogSettings();
                        });
                LinearLayout epgCard = card(page, Tr.t("Programme guide (EPG)", "دليل البرامج (EPG)"));
                toggleRow(epgCard, Tr.t("Show programme guide (EPG)", "إظهار دليل البرامج (EPG)"),
                        Tr.t("Turn off to stop EPG network requests and hide current programme previews under channels. Logos and playback stay untouched.", "أوقفه لإيقاف طلبات دليل البرامج وإخفاء اسم البرنامج الحالي تحت القنوات، مع بقاء الشعارات والتشغيل كما هما."),
                        host.settings.epgEnabled(), value -> {
                            host.settings.setEpgEnabled(value);
                            host.applyCatalogSettings();
                        });
                LinearLayout cats = card(page, Tr.t("Manage categories", "إدارة الفئات"));
                actionRow(cats, Tr.t("Live TV categories", "فئات القنوات"), hiddenSummary(XtreamContentType.LIVE), Tr.t("Manage", "إدارة"), () -> manage(XtreamContentType.LIVE));
                actionRow(cats, Tr.t("Movie categories", "فئات الأفلام"), hiddenSummary(XtreamContentType.MOVIE), Tr.t("Manage", "إدارة"), () -> manage(XtreamContentType.MOVIE));
                actionRow(cats, Tr.t("Series categories", "فئات المسلسلات"), hiddenSummary(XtreamContentType.SERIES), Tr.t("Manage", "إدارة"), () -> manage(XtreamContentType.SERIES));
                break;
            case "backup":
                heading(page, Tr.t("Backup & data", "النسخ الاحتياطي والبيانات"), Tr.t("Export or restore favorites, history, watch progress and settings. Credentials are never included.", "صدّر أو استعد المفضلة والسجل وتقدم المشاهدة والإعدادات. بيانات الدخول لا تُضمَّن أبدًا."));
                LinearLayout backup = card(page, Tr.t("Backup", "النسخ الاحتياطي"));
                actionRow(backup, Tr.t("Export backup", "تصدير نسخة احتياطية"), Tr.t("Save a JSON file with your library data.", "احفظ ملف JSON ببيانات مكتبتك."), Tr.t("Export", "تصدير"), this::startExport);
                actionRow(backup, Tr.t("Import backup", "استيراد نسخة احتياطية"), Tr.t("Replace current data with a saved backup.", "استبدل البيانات الحالية بنسخة محفوظة."), Tr.t("Import", "استيراد"), this::startImport);
                LinearLayout data = card(page, Tr.t("Data", "البيانات"));
                actionRow(data, Tr.t("Clear catalog cache", "مسح ذاكرة القوائم"), Tr.t("Re-download channel, movie and series lists on next open.", "إعادة تنزيل قوائم القنوات والأفلام والمسلسلات عند الفتح التالي."), Tr.t("Clear", "مسح"), () -> {
                    host.catalog.clearDisk();
                    host.snack(Tr.t("Catalog cache cleared", "تم مسح ذاكرة القوائم"));
                });
                actionRow(data, Tr.t("Sign out", "تسجيل الخروج"), Tr.t("Remove the Xtream account from this device.", "إزالة حساب Xtream من هذا الجهاز."), Tr.t("Sign out", "تسجيل الخروج"), () -> host.openSection(Section.SOURCES));
                break;
            case "kids":
                renderKids(page);
                break;
            case "about":
                heading(page, Tr.t("About", "حول التطبيق"), Tr.t("ZTV for Android TV.", "ZTV لأجهزة Android TV."));
                LinearLayout about = card(page, Tr.t("Application", "التطبيق"));
                infoRow(about, Tr.t("Version", "الإصدار"), BuildConfig.VERSION_NAME + (BuildConfig.DEBUG ? " (debug)" : ""));
                infoRow(about, Tr.t("Server", "الخادم"), host.hasSource() ? ServerAddressPolicy.display(host.credentials().host()) : "—");
                infoRow(about, Tr.t("Interface", "الواجهة"), Tr.t("Based on IPTVnator by 4gray (MIT License)", "مبنية على IPTVnator من 4gray (رخصة MIT)"));
                break;
            case "appearance":
                renderAppearance(page);
                break;
            case "general":
            default:
                heading(page, Tr.t("General", "عام"), Tr.t("Language, startup and voice search.", "اللغة وطريقة البدء والبحث الصوتي."));
                LinearLayout language = card(page, Tr.t("Language", "اللغة"));
                segmentedRow(language, Tr.t("App language", "لغة التطبيق"),
                        Tr.t("Arabic switches the whole interface to Arabic, right to left.",
                                "العربية تحوّل الواجهة كلها إلى العربية من اليمين إلى اليسار."),
                        new String[]{"English", "العربية"}, new String[]{"translate", "translate"},
                        "ar".equals(host.settings.appLanguage()) ? "العربية" : "English",
                        value -> host.switchLanguage("العربية".equals(value) ? "ar" : "en"));
                LinearLayout startup = card(page, Tr.t("Startup", "البدء"));
                segmentedRow(startup, Tr.t("Startup view", "شاشة البدء"),
                        Tr.t("Choose whether ZTV opens the dashboard or restores your last section-level view.", "اختر هل يفتح ZTV على الرئيسية أم على آخر قسم كنت فيه."),
                        new String[]{"Dashboard", "Last view"}, new String[]{"dashboard", "restore"},
                        host.settings.startupHome() ? "Dashboard" : "Last view",
                        value -> host.settings.setStartupHome("Dashboard".equals(value)));
                if (host.voiceSearchAvailable()) {
                    LinearLayout voice = card(page, Tr.t("Voice search", "البحث الصوتي"));
                    String[] languages = {"Auto", "Arabic", "English", "TV language"};
                    String[] tags = {SettingsStore.VOICE_BILINGUAL, SettingsStore.VOICE_ARABIC, SettingsStore.VOICE_ENGLISH, SettingsStore.VOICE_DEVICE};
                    String current = languages[0];
                    for (int i = 0; i < tags.length; i++) {
                        if (tags[i].equals(host.settings.voiceLanguage())) {
                            current = languages[i];
                        }
                    }
                    segmentedRow(voice, Tr.t("Voice language", "لغة البحث الصوتي"),
                            Tr.t("Auto hears you once and searches what you said in both Arabic and English. Pick one language to make it a little faster.", "«تلقائي» يسمعك مرة واحدة ويبحث بما قلته بالعربية والإنجليزية معًا. اختر لغة واحدة ليكون أسرع قليلًا."),
                            languages, new String[]{"translate", "translate", "translate", "tv"}, current,
                            value -> {
                                for (int i = 0; i < languages.length; i++) {
                                    if (languages[i].equals(value)) {
                                        host.settings.setVoiceLanguage(tags[i]);
                                    }
                                }
                            });
                }
                break;
        }
        body.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
    }

    // ─── Appearance (IPTVnator v0.25.0 six-theme palette picker + covers) ───

    private void renderAppearance(LinearLayout page) {
        heading(page, Tr.t("Appearance", "المظهر"),
                Tr.t("Choose a theme palette, adjust cover size, and fit the interface to your screen.",
                        "اختر لوحة الألوان واضبط حجم الأغلفة وتناسب الواجهة مع شاشتك."));

        LinearLayout themeCard = card(page, Tr.t("Theme", "الثيم"));
        LinearLayout themeSection = Nator.column(context);
        Nator.pad(themeSection, 16, 14, 16, 16);
        themeSection.addView(Nator.text(context, Tr.t("Color palette", "لوحة الألوان"), 13.5f, Nator.W500, Nator.HEADING));
        TextView themeDesc = Nator.text(context,
                Tr.t("Switch between Dark, Light, Cream, Mocha, Night Owl and Black OLED.",
                        "بدّل بين الداكن والفاتح والكريمي والموكا والكحلي الليلي وأسود OLED."),
                12.5f, Nator.W400, Nator.alpha(Nator.ON_SURFACE, 0.68f));
        Nator.lineHeight(themeDesc, 18.75f);
        themeSection.addView(themeDesc, Nator.margins(context, Nator.matchWidth(), 0, 3, 0, 14));

        String activeTheme = host.settings.appTheme();
        int perRow = 3;
        int total = ThemePalette.ALL.size();
        for (int rowStart = 0; rowStart < total; rowStart += perRow) {
            LinearLayout gridRow = Nator.row(context);
            for (int col = 0; col < perRow; col++) {
                int idx = rowStart + col;
                if (idx >= total) {
                    gridRow.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1f));
                    continue;
                }
                ThemePalette palette = ThemePalette.ALL.get(idx);
                View tile = buildThemeTile(palette, palette.id.equals(activeTheme));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                Nator.margins(context, lp, col == 0 ? 0 : 12, 0, 0, 0);
                gridRow.addView(tile, lp);
                if (firstControl == null) {
                    firstControl = tile;
                }
            }
            themeSection.addView(gridRow, Nator.margins(context, Nator.matchWidth(), 0, rowStart == 0 ? 0 : 12, 0, 0));
        }
        themeCard.addView(themeSection, Nator.matchWidth());

        LinearLayout covers = card(page, Tr.t("Covers", "الأغلفة"));
        segmentedRow(covers, Tr.t("Cover size", "حجم الأغلفة"),
                Tr.t("Adjust the size of poster cards across grids and rails. Larger sizes are easier to see on TVs; smaller sizes show more content per row.",
                        "اضبط حجم بطاقات الأغلفة في الشبكات والصفوف. الأحجام الكبيرة أوضح على التلفاز، والصغيرة تعرض محتوى أكثر في الصف."),
                new String[]{"Small", "Medium", "Large"}, new String[]{"view_module", "view_comfy", "view_quilt"},
                capitalize(host.prefs.string(PREF_COVER_SIZE, "medium")),
                value -> host.prefs.put(PREF_COVER_SIZE, value.toLowerCase(Locale.ROOT)));
        toggleRow(covers, Tr.t("Show titles under covers", "إظهار العناوين تحت الأغلفة"),
                Tr.t("Turn off for a posters-only wall in movie and series grids: the title appears on the cover when you focus it. Live channels, search results and dashboard rails keep their labels.",
                        "أوقفه لعرض الأغلفة وحدها في شبكات الأفلام والمسلسلات، ويظهر العنوان على الغلاف عند تحديده. القنوات ونتائج البحث وصفوف الرئيسية تبقى بعناوينها."),
                host.prefs.bool(PREF_SHOW_TITLES, true), value -> host.prefs.put(PREF_SHOW_TITLES, value));

        LinearLayout display = card(page, Tr.t("Display", "الشاشة"));
        segmentedRow(display, Tr.t("Screen edges", "حواف الشاشة"),
                Tr.t("If your TV cuts off icons at the edges, make the margin bigger.",
                        "إن كان تلفازك يقص الأيقونات عند الحواف، كبّر الهامش."),
                new String[]{SettingsStore.EDGES_NONE, SettingsStore.EDGES_SMALL, SettingsStore.EDGES_MEDIUM, SettingsStore.EDGES_LARGE},
                new String[]{"fullscreen", "crop_free", "crop_free", "crop_free"},
                host.settings.screenEdges(), value -> {
                    host.settings.setScreenEdges(value);
                    host.applyScreenEdges();
                });
    }

    /** Mini workspace preview swatch + theme label + check icon (IPTVnator `.theme-palette`). */
    private View buildThemeTile(ThemePalette palette, boolean active) {
        LinearLayout tile = Nator.column(context);
        tile.setTag("theme-" + palette.id);
        Nator.pad(tile, 10, 10, 10, 10);
        Nator.focusable(tile, 12);

        // Mini preview painted strictly in this palette's own colors.
        LinearLayout preview = Nator.row(context);
        preview.setBackground(Nator.roundedStroke(context, palette.shellBg, 8, 1, palette.cardBorder));
        Nator.pad(preview, 4, 4, 4, 4);

        LinearLayout miniRail = Nator.column(context);
        miniRail.setGravity(Gravity.CENTER_HORIZONTAL);
        miniRail.setBackground(Nator.rounded(context, palette.railBg, 5));
        Nator.pad(miniRail, 3, 6, 3, 6);
        for (int i = 0; i < 3; i++) {
            View dot = new View(context);
            dot.setBackground(Nator.oval(i == 0 ? palette.selection : ThemePalette.withAlpha(palette.muted, 0.55f)));
            miniRail.addView(dot, Nator.margins(context, Nator.size(context, 6, 6), 0, i == 0 ? 0 : 6, 0, 0));
        }
        preview.addView(miniRail, Nator.size(context, 18, 56));

        LinearLayout miniPage = Nator.column(context);
        miniPage.setBackground(Nator.rounded(context, palette.contentBg, 5));
        Nator.pad(miniPage, 7, 7, 7, 6);
        View headingBar = new View(context);
        headingBar.setBackground(Nator.pill(context, palette.heading));
        miniPage.addView(headingBar, Nator.size(context, 48, 5));
        View mutedBar = new View(context);
        mutedBar.setBackground(Nator.pill(context, ThemePalette.withAlpha(palette.muted, 0.7f)));
        miniPage.addView(mutedBar, Nator.margins(context, Nator.size(context, 34, 4), 0, 5, 0, 0));
        LinearLayout miniTiles = Nator.row(context);
        for (int i = 0; i < 2; i++) {
            View miniCard = new View(context);
            miniCard.setBackground(Nator.roundedStroke(context, palette.widgetBg, 4, 1, palette.cardBorder));
            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0, Nator.px(context, 22), 1f);
            Nator.margins(context, cardLp, i == 0 ? 0 : 5, 0, 0, 0);
            miniTiles.addView(miniCard, cardLp);
        }
        miniPage.addView(miniTiles, Nator.margins(context, Nator.matchWidth(), 0, 7, 0, 0));
        LinearLayout.LayoutParams pageLp = new LinearLayout.LayoutParams(0, Nator.px(context, 56), 1f);
        Nator.margins(context, pageLp, 5, 0, 0, 0);
        preview.addView(miniPage, pageLp);
        tile.addView(preview, Nator.matchWidth());

        LinearLayout footer = Nator.row(context);
        TextView label = Nator.line(context, palette.label(), 13, active ? Nator.W600 : Nator.W500,
                active ? Nator.SELECTION_TEXT : Nator.HEADING);
        footer.addView(label, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView check = Nator.icon(context, active ? "check_circle" : "radio_button_unchecked", 16,
                active ? Nator.SELECTION : Nator.MUTED);
        footer.addView(check, Nator.margins(context, Nator.size(context, 16, 16), 6, 0, 0, 0));
        tile.addView(footer, Nator.margins(context, Nator.matchWidth(), 2, 10, 2, 0));

        Runnable style = () -> {
            if (active) {
                tile.setBackground(Nator.selection(context, 12));
            } else {
                tile.setBackground(tile.isFocused()
                        ? Nator.roundedStroke(context, Nator.CARD_HOVER_BG, 12, 1, Nator.OUTLINE_VARIANT)
                        : Nator.roundedStroke(context, Nator.CONTENT_BG, 12, 1, Nator.CARD_BORDER));
            }
        };
        tile.setOnFocusChangeListener((v, focused) -> style.run());
        tile.setOnClickListener(v -> host.switchTheme(palette.id));
        style.run();
        return tile;
    }

    // ─── Family mode ──────────────────────────────────────────────────────────

    private static final int[] LIMIT_MINUTES = {KidsPolicy.UNLIMITED, 60, 120, 180, 240};
    private static final int[] BEDTIME_STARTS = {19 * 60, 20 * 60, 21 * 60, 22 * 60};
    private static final int[] BEDTIME_ENDS = {6 * 60, 7 * 60, 8 * 60};

    private void renderKids(LinearLayout page) {
        KidsStore kids = host.kids;
        heading(page, Tr.t("Family mode", "الوضع العائلي"), Tr.t(
                "Hand the TV to the family: everyone sees only the channels, movies and series you allow, within the time you set.",
                "سلّم التلفاز للعائلة: يرى الجميع فقط القنوات والأفلام والمسلسلات التي تسمح بها، وفي الوقت الذي تحدده."));
        if (!kids.hasPin()) {
            LinearLayout setup = card(page, Tr.t("Get started", "البداية"));
            actionRow(setup, Tr.t("Create a parent PIN", "أنشئ رمز الوالدين"),
                    Tr.t("The PIN protects Family mode settings and is needed to leave Family mode.",
                            "الرمز يحمي إعدادات الوضع العائلي، ويُطلب للخروج من الوضع العائلي."),
                    Tr.t("Create PIN", "إنشاء الرمز"), () -> PinDialog.create(host, () -> {
                        kidsUnlocked = true;
                        renderSectionAndFocus();
                    }));
            return;
        }
        if (!kidsUnlocked) {
            LinearLayout locked = card(page, Tr.t("Locked", "مقفل"));
            actionRow(locked, Tr.t("Enter the parent PIN", "أدخل رمز الوالدين"),
                    Tr.t("Family mode settings are protected.", "إعدادات الوضع العائلي محمية."),
                    Tr.t("Unlock", "فتح"), () -> PinDialog.verify(host, Tr.t("Parent PIN", "رمز الوالدين"), () -> {
                        kidsUnlocked = true;
                        renderSectionAndFocus();
                    }));
            return;
        }
        KidsPolicy policy = kids.policy();
        LinearLayout mode = card(page, Tr.t("Mode", "الوضع"));
        actionRow(mode, Tr.t("Start Family mode now", "شغّل الوضع العائلي الآن"),
                Tr.t("Settings, sources and adding playlists are hidden until the PIN is entered.",
                        "تُخفى الإعدادات والمصادر وإضافة الاشتراكات حتى يُدخل الرمز."),
                Tr.t("Start", "تشغيل"), host::enterKidsMode);
        toggleRow(mode, Tr.t("Always start in Family mode", "افتح دائمًا على الوضع العائلي"),
                Tr.t("Turning the TV on opens ZTV in Family mode.", "عند تشغيل التطبيق يفتح على الوضع العائلي."),
                kids.autoStart(), kids::setAutoStart);

        LinearLayout content = card(page, Tr.t("Allowed content", "المحتوى المسموح"));
        actionRow(content, Tr.t("Choose channels, movies and series", "اختر القنوات والأفلام والمسلسلات"),
                kidsSummary(policy), Tr.t("Choose", "اختيار"), () -> host.push(new KidsContentPage(host)));

        LinearLayout limits = card(page, Tr.t("Time", "الوقت"));
        String[] limitLabels = new String[LIMIT_MINUTES.length];
        String[] limitIcons = new String[LIMIT_MINUTES.length];
        String currentLimit = null;
        for (int i = 0; i < LIMIT_MINUTES.length; i++) {
            limitLabels[i] = LIMIT_MINUTES[i] == KidsPolicy.UNLIMITED ? Tr.t("Off", "بلا حد")
                    : Tr.t((LIMIT_MINUTES[i] / 60) + " h", (LIMIT_MINUTES[i] / 60) + " س");
            limitIcons[i] = "timer";
            if (LIMIT_MINUTES[i] == policy.dailyMinutes()) {
                currentLimit = limitLabels[i];
            }
        }
        segmentedRow(limits, Tr.t("Daily limit", "الحد اليومي"),
                Tr.t("Watching stops when the time is used up and starts again tomorrow.",
                        "تتوقف المشاهدة عند انتهاء الوقت، وتعود في اليوم التالي."),
                limitLabels, limitIcons, currentLimit == null ? limitLabels[0] : currentLimit,
                value -> kids.setDailyMinutes(LIMIT_MINUTES[indexOf(limitLabels, value)]));
        toggleRow(limits, Tr.t("Bedtime", "وقت النوم"),
                Tr.t("No watching between the hours below.", "لا مشاهدة بين الساعتين أدناه."),
                policy.bedtimeEnabled(), value -> kids.setBedtime(value, kids.policy().bedtimeStart(), kids.policy().bedtimeEnd()));
        String[] starts = clockLabels(BEDTIME_STARTS);
        segmentedRow(limits, Tr.t("Bedtime starts", "يبدأ وقت النوم"), null, starts, repeat("bedtime", starts.length),
                clockLabel(policy.bedtimeStart()), value -> kids.setBedtime(kids.policy().bedtimeEnabled(),
                        BEDTIME_STARTS[indexOf(starts, value)], kids.policy().bedtimeEnd()));
        String[] ends = clockLabels(BEDTIME_ENDS);
        segmentedRow(limits, Tr.t("Bedtime ends", "ينتهي وقت النوم"), null, ends, repeat("wb_sunny", ends.length),
                clockLabel(policy.bedtimeEnd()), value -> kids.setBedtime(kids.policy().bedtimeEnabled(),
                        kids.policy().bedtimeStart(), BEDTIME_ENDS[indexOf(ends, value)]));

        LinearLayout pin = card(page, Tr.t("Parent PIN", "رمز الوالدين"));
        actionRow(pin, Tr.t("Change PIN", "تغيير الرمز"), null, Tr.t("Change", "تغيير"),
                () -> PinDialog.create(host, () -> host.snack(Tr.t("PIN changed", "تم تغيير الرمز"))));
    }

    private void renderSectionAndFocus() {
        renderSection();
        body.post(() -> {
            if (firstControl != null) {
                firstControl.requestFocus();
            }
        });
    }

    private String kidsSummary(KidsPolicy policy) {
        int categories = policy.categories().size();
        int items = policy.allowedItems().size();
        if (categories == 0 && items == 0) {
            return Tr.t("Nothing is allowed yet: Family mode would show an empty library.",
                    "لا شيء مسموح بعد: سيظهر الوضع العائلي بلا محتوى.");
        }
        return Tr.t("Allowed: " + Nator.plural(categories, "category", "categories")
                        + " and " + Nator.plural(items, "single item", "single items"),
                "مسموح: " + (categories == 0 ? "لا فئات" : Tr.count(categories, "", "", "فئة واحدة", "فئتان", "فئات", "فئة"))
                        + "، و" + (items == 0 ? "لا عناصر منفردة"
                        : Tr.count(items, "", "", "عنصر منفرد واحد", "عنصران منفردان", "عناصر منفردة", "عنصرًا منفردًا")));
    }

    private static String[] clockLabels(int[] minutes) {
        String[] labels = new String[minutes.length];
        for (int i = 0; i < minutes.length; i++) {
            labels[i] = clockLabel(minutes[i]);
        }
        return labels;
    }

    private static String clockLabel(int minuteOfDay) {
        int hour = minuteOfDay / 60;
        int twelve = hour % 12 == 0 ? 12 : hour % 12;
        return Tr.t(twelve + (hour < 12 ? " AM" : " PM"), twelve + (hour < 12 ? " ص" : " م"));
    }

    private static String[] repeat(String value, int count) {
        String[] out = new String[count];
        Arrays.fill(out, value);
        return out;
    }

    private static int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equals(value)) {
                return i;
            }
        }
        return 0;
    }

    private static String groupLabel(String group) {
        switch (group) {
            case "APP": return Tr.t(group, "التطبيق");
            case "LIBRARY": return Tr.t(group, "المكتبة");
            case "DATA": return Tr.t(group, "البيانات");
            default: return group;
        }
    }

    /** Segmented options keep English values; only what's shown is translated. */
    private static String optionLabel(String option) {
        switch (option) {
            case "None": return Tr.t(option, "بلا");
            case "Small": return Tr.t(option, "صغير");
            case "Medium": return Tr.t(option, "متوسط");
            case "Large": return Tr.t(option, "كبير");
            case "Normal": return Tr.t(option, "عادي");
            case "Dashboard": return Tr.t(option, "الرئيسية");
            case "Last view": return Tr.t(option, "آخر قسم");
            case "Device": return Tr.t(option, "الجهاز");
            case "Auto": return Tr.t(option, "تلقائي");
            case "Arabic": return Tr.t(option, "العربية");
            case "TV language": return Tr.t(option, "لغة الجهاز");
            default: return option;
        }
    }

    private static String capitalize(String value) {
        return value.isEmpty() ? value : Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private String hiddenSummary(XtreamContentType type) {
        int hidden = host.settings.hiddenSections(type).size();
        return hidden == 0 ? Tr.t("All categories visible", "كل الفئات ظاهرة")
                : Tr.t(Nator.plural(hidden, "category", "categories") + " hidden",
                "مخفي: " + Nator.plural(hidden, "category", "categories", "فئة واحدة", "فئتان", "فئات", "فئة"));
    }

    private void manage(XtreamContentType type) {
        host.catalog.load(type, false, new Catalog.LibraryListener() {
            private boolean opened;

            @Override
            public void onLibrary(XtreamContentType loaded, java.util.List<com.ztv.player.data.XtreamMediaSection> sections, boolean fromNetwork) {
                if (!opened) {
                    opened = true;
                    new ManageCategoriesDialog(host, type, sections, () -> renderSection()).show();
                }
            }

            @Override
            public void onLibraryError(XtreamContentType loaded, Exception error) {
                host.snack(Tr.t("Categories could not be loaded", "تعذّر تحميل الفئات"));
            }
        });
    }

    private void heading(LinearLayout page, String title, String description) {
        page.addView(Nator.text(context, title, 26, Nator.W600, Nator.HEADING));
        TextView desc = Nator.text(context, description, 13.5f, Nator.W400, Nator.BODY);
        Nator.lineHeight(desc, 19.6f);
        page.addView(desc, Nator.margins(context, Nator.matchWidth(), 0, 6, 0, 0));
    }

    private LinearLayout card(LinearLayout page, String title) {
        page.addView(Nator.text(context, title, 14, Nator.W600, Nator.HEADING), Nator.margins(context, Nator.wrap(), 2, 34, 0, 0));
        LinearLayout card = Nator.column(context);
        card.setBackground(Nator.roundedStroke(context, Nator.WIDGET_BG, 12, 1, Nator.CARD_BORDER));
        page.addView(card, Nator.margins(context, Nator.matchWidth(), 0, 14, 0, 0));
        return card;
    }

    private LinearLayout settingRow(LinearLayout card, String title, String description) {
        if (card.getChildCount() > 0) {
            card.addView(Nator.hairline(context, Nator.ROW_DIVIDER), new LinearLayout.LayoutParams(-1, Math.max(1, Nator.px(context, 1))));
        }
        LinearLayout row = Nator.row(context);
        Nator.pad(row, 16, 14, 16, 14);
        LinearLayout texts = Nator.column(context);
        texts.addView(Nator.text(context, title, 13.5f, Nator.W500, Nator.HEADING));
        if (description != null && !description.isEmpty()) {
            TextView desc = Nator.text(context, description, 12.5f, Nator.W400, Nator.alpha(Nator.ON_SURFACE, 0.68f));
            Nator.lineHeight(desc, 18.75f);
            texts.addView(desc, Nator.margins(context, Nator.matchWidth(), 0, 3, 0, 0));
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        card.addView(row, Nator.matchWidth());
        return row;
    }

    private interface Setter<T> {
        void set(T value);
    }

    /** mat-slide-toggle: 52x32 track themed via Nator control tokens. */
    private void toggleRow(LinearLayout card, String title, String description, boolean initial, Setter<Boolean> setter) {
        LinearLayout row = settingRow(card, title, description);
        FrameLayout toggle = new FrameLayout(context);
        View handle = new View(context);
        boolean[] state = {initial};
        Runnable style = () -> {
            toggle.setBackground(state[0] ? Nator.pill(context, Nator.CONTROL_PRIMARY)
                    : Nator.roundedStroke(context, Nator.TOGGLE_OFF_BG, 999, 2, Nator.OUTLINE));
            handle.setBackground(Nator.oval(state[0] ? Nator.CONTROL_ON_PRIMARY : Nator.OUTLINE));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    Nator.px(context, state[0] ? 24 : 16), Nator.px(context, state[0] ? 24 : 16),
                    Gravity.CENTER_VERTICAL | (state[0] ? Gravity.END : Gravity.START));
            params.setMargins(0, 0, 0, 0);
            params.setMarginStart(Nator.px(context, state[0] ? 0 : 8));
            params.setMarginEnd(Nator.px(context, state[0] ? 4 : 0));
            handle.setLayoutParams(params);
        };
        toggle.addView(handle);
        style.run();
        Nator.focusable(toggle, 999);
        toggle.setOnClickListener(v -> {
            state[0] = !state[0];
            style.run();
            setter.set(state[0]);
        });
        row.addView(toggle, Nator.margins(context, Nator.size(context, 52, 32), 16, 0, 0, 0));
        if (firstControl == null) {
            firstControl = toggle;
        }
    }

    private void railToggle(LinearLayout card, String key, String title, String description) {
        toggleRow(card, title, description, host.prefs.bool(key, true), value -> host.prefs.put(key, value));
    }

    /** `.theme-switcher`: pill group, active option on the selection-surface tint. */
    private void segmentedRow(LinearLayout card, String title, String description, String[] options, String[] icons,
                              String current, Setter<String> setter) {
        LinearLayout row = settingRow(card, title, description);
        LinearLayout group = Nator.row(context);
        group.setBackground(Nator.roundedStroke(context, Nator.SEGMENTED_BG, 999, 1, Nator.SEPARATOR));
        Nator.pad(group, 3, 3, 3, 3);
        String[] selected = {current};
        for (int i = 0; i < options.length; i++) {
            String option = options[i];
            LinearLayout button = Nator.row(context);
            button.setGravity(Gravity.CENTER);
            Nator.pad(button, 12, 0, 12, 0);
            Nator.focusable(button, 999);
            TextView glyph = Nator.icon(context, icons[i], 14, Nator.BODY);
            TextView text = Nator.text(context, optionLabel(option), 12.5f, Nator.W500, Nator.BODY);
            button.addView(glyph, Nator.margins(context, Nator.size(context, 14, 14), 0, 0, 6, 0));
            button.addView(text);
            Runnable style = () -> {
                boolean active = option.equals(selected[0]);
                button.setBackground(active ? Nator.pill(context, Nator.SELECTION_SURFACE)
                        : button.isFocused() ? Nator.pill(context, Nator.HOVER_OVERLAY) : null);
                glyph.setTextColor(active ? Nator.SELECTION : Nator.BODY);
                text.setTextColor(active ? Nator.SELECTION_TEXT : button.isFocused() ? Nator.ON_SURFACE : Nator.BODY);
            };
            button.setTag(R_STYLE, style);
            button.setOnFocusChangeListener((v, focused) -> style.run());
            button.setOnClickListener(v -> {
                selected[0] = option;
                setter.set(option);
                restyle(group);
            });
            style.run();
            group.addView(button, Nator.size(context, -2, 28));
            if (firstControl == null) {
                firstControl = button;
            }
        }
        row.addView(group, Nator.margins(context, Nator.wrap(), 16, 0, 0, 0));
    }

    private void actionRow(LinearLayout card, String title, String description, String action, Runnable run) {
        LinearLayout row = settingRow(card, title, description);
        TextView button = Widgets.outlinedPill(context, null, action, run);
        row.addView(button, Nator.margins(context, Nator.wrap(), 16, 0, 0, 0));
        if (firstControl == null) {
            firstControl = button;
        }
    }

    private void infoRow(LinearLayout card, String title, String value) {
        LinearLayout row = settingRow(card, title, null);
        row.addView(Nator.text(context, value, 13, Nator.W400, Nator.BODY));
    }

    // ─── Backup (SAF) ───────────────────────────────────────────────────────

    private void startExport() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        String stamp = new SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US).format(new Date());
        intent.putExtra(Intent.EXTRA_TITLE, "ztv_backup_" + stamp + ".json");
        try {
            host.startActivityForResult(intent, REQUEST_EXPORT);
        } catch (Exception exception) {
            host.snack(Tr.t("No file app available to save the backup", "لا يوجد تطبيق ملفات لحفظ النسخة الاحتياطية"));
        }
    }

    private void startImport() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        try {
            host.startActivityForResult(intent, REQUEST_IMPORT);
        } catch (Exception exception) {
            host.snack(Tr.t("No file app available to pick a backup", "لا يوجد تطبيق ملفات لاختيار نسخة احتياطية"));
        }
    }

    void onDocument(int requestCode, Uri uri) {
        BackupManager backup = new BackupManager(context);
        if (requestCode == REQUEST_EXPORT) {
            new Thread(() -> {
                String result;
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) {
                        throw new IOException("Could not open destination file");
                    }
                    out.write(backup.export().getBytes(StandardCharsets.UTF_8));
                    result = Tr.t("Backup saved", "تم حفظ النسخة الاحتياطية");
                } catch (Exception exception) {
                    result = Tr.t("Export failed: ", "فشل التصدير: ") + exception.getMessage();
                }
                String message = result;
                host.runOnUiThread(() -> host.snack(message));
            }, "ztv-backup-export").start();
        } else if (requestCode == REQUEST_IMPORT) {
            new Thread(() -> {
                String result;
                try (InputStream in = context.getContentResolver().openInputStream(uri)) {
                    if (in == null) {
                        throw new IOException("Could not open backup file");
                    }
                    StringBuilder builder = new StringBuilder();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                    char[] buffer = new char[4096];
                    int read;
                    while ((read = reader.read(buffer)) != -1) {
                        builder.append(buffer, 0, read);
                    }
                    backup.restoreFrom(builder.toString());
                    result = Tr.t("Backup restored", "تمت استعادة النسخة الاحتياطية");
                } catch (Exception exception) {
                    result = Tr.t("Restore failed: ", "فشلت الاستعادة: ") + exception.getMessage();
                }
                String message = result;
                host.runOnUiThread(() -> {
                    host.snack(message);
                    renderSection();
                });
            }, "ztv-backup-import").start();
        }
    }
}
