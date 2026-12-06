package com.ztv.player.workspace;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.leanback.widget.VerticalGridView;

import com.ztv.player.data.PlaylistIndex;
import com.ztv.player.data.ServerAddressPolicy;
import com.ztv.player.ui.Tr;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * `/workspace/sources`: every saved Xtream playlist, the active one marked, each with open, edit
 * and delete. OK on a row switches to that playlist.
 */
public final class SourcesPage extends Page {
    /** Legacy single-playlist "date added"; read once when that playlist is migrated. */
    static final String PREF_ADDED_AT = "source_added_at";

    private final Context context;
    private String typeFilter = "all";
    private boolean sortByName;
    private String query = "";
    private LinearLayout list;
    private TextView countChip;
    private TextView sortLabel;
    private View firstFocus;

    public SourcesPage(WorkspaceActivity host) {
        super(host);
        this.context = host;
    }

    @Override
    public Section section() {
        return Section.SOURCES;
    }

    @Override
    public String searchScope() {
        return Tr.t("Playlists", "الاشتراكات");
    }

    @Override
    public String searchPlaceholder() {
        return Tr.t("Search playlists...", "ابحث في الاشتراكات...");
    }

    @Override
    public void onSearch(String query) {
        this.query = query == null ? "" : query.trim();
        render();
    }

    /** Called after a playlist was added, edited, switched or deleted. */
    void refresh() {
        render();
        if (firstFocus != null) {
            firstFocus.requestFocus();
        }
    }

    @Override
    protected View buildContextPanel() {
        LinearLayout panel = Nator.column(context);
        LinearLayout heading = Nator.column(context);
        Nator.pad(heading, 6, 4, 0, 0);
        heading.addView(Nator.text(context, Tr.t("Playlists", "الاشتراكات"), 15.04f, Nator.W600, Nator.ON_SURFACE));
        heading.addView(Nator.text(context, Tr.t("Switch, add and edit accounts", "بدّل الاشتراكات وأضفها وعدّلها"), 12.48f, Nator.W400, Nator.ON_SURFACE_VARIANT),
                Nator.margins(context, Nator.wrap(), 0, 4, 0, 0));
        panel.addView(heading);
        panel.addView(Nator.hairline(context, Nator.OUTLINE_VARIANT), Nator.margins(context, new LinearLayout.LayoutParams(-1, Math.max(1, Nator.px(context, 1))), 0, 10, 0, 6));
        TextView sectionTitle = Nator.text(context, Tr.t("TYPE", "النوع"), 11.52f, Nator.W600, Nator.ON_SURFACE_VARIANT);
        sectionTitle.setLetterSpacing(0.06f);
        Nator.pad(sectionTitle, 18, 10, 10, 6);
        panel.addView(sectionTitle);

        CategoryAdapter adapter = new CategoryAdapter(context, true, (row, position) -> {
            typeFilter = row.key;
            ((CategoryAdapter) ((VerticalGridView) panel.getChildAt(panel.getChildCount() - 1)).getAdapter()).setSelectedKey(row.key);
            render();
        });
        int count = host.playlistEntries().size();
        List<CategoryAdapter.Row> rows = new ArrayList<>();
        rows.add(new CategoryAdapter.Row("all", Tr.t("All", "الكل"), count, "layers"));
        rows.add(new CategoryAdapter.Row("xtream", "Xtream", count, "cloud"));
        adapter.setRows(rows);
        adapter.setSelectedKey(typeFilter);
        VerticalGridView grid = Widgets.verticalGrid(context, 1, 2, 0);
        Nator.pad(grid, 8, 0, 8, 0);
        grid.setAdapter(adapter);
        panel.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1f));
        return panel;
    }

    @Override
    protected View buildContent() {
        LinearLayout column = Nator.column(context);
        Nator.pad(column, 16, 6, 26, 16);
        LinearLayout header = Nator.row(context);
        header.addView(Nator.text(context, Tr.t("Your playlists", "اشتراكاتك"), 15.2f, Nator.W600, Nator.HEADING));
        countChip = Nator.countChip(context, "", Nator.BODY);
        header.addView(countChip, Nator.margins(context, Nator.wrap(), 10, 0, 0, 0));
        header.addView(Nator.spacer(context));

        LinearLayout sort = Nator.row(context);
        sort.setBackground(Nator.states(Nator.roundedStroke(context, 0, 9999, 1, Nator.OUTLINE),
                Nator.roundedStroke(context, Nator.alpha(Nator.SELECTION, 0.16f), 9999, 2, Nator.SELECTION)));
        Nator.pad(sort, 16, 0, 20, 0);
        Nator.focusable(sort, 9999);
        sort.addView(Nator.icon(context, "sort", 18, Nator.SELECTION), Nator.margins(context, Nator.size(context, 18, 18), 0, 0, 10, 0));
        sortLabel = Nator.text(context, "", 13.6f, Nator.W500, Nator.SELECTION);
        sort.addView(sortLabel);
        sort.setOnClickListener(v -> {
            sortByName = !sortByName;
            updateSortLabel();
            render();
        });
        updateSortLabel();
        header.addView(sort, Nator.size(context, -2, 40));

        TextView add = host.dialogFilledButton(Tr.t("Add playlist", "إضافة اشتراك"), () -> host.showAddPlaylist(null));
        header.addView(add, Nator.margins(context, Nator.wrap(), 10, 0, 0, 0));
        column.addView(header, new LinearLayout.LayoutParams(-1, Nator.px(context, 52)));

        list = Nator.column(context);
        column.addView(list, Nator.margins(context, Nator.matchWidth(), 0, 10, 0, 0));
        render();
        return column;
    }

    private void updateSortLabel() {
        sortLabel.setText(sortByName
                ? Tr.t("Name (A to Z)", "الاسم (أ إلى ي)")
                : Tr.t("Date added (newest first)", "تاريخ الإضافة (الأحدث أولًا)"));
    }

    @Override
    public void requestInitialFocus() {
        if (firstFocus != null) {
            firstFocus.requestFocus();
        } else {
            super.requestInitialFocus();
        }
    }

    private void render() {
        if (list == null) {
            return;
        }
        list.removeAllViews();
        firstFocus = null;
        List<PlaylistIndex.Entry> all = host.playlistEntries();
        List<PlaylistIndex.Entry> shown = new ArrayList<>();
        String needle = query.toLowerCase(Locale.ROOT);
        if ("all".equals(typeFilter) || "xtream".equals(typeFilter)) {
            for (PlaylistIndex.Entry entry : all) {
                if (needle.isEmpty()
                        || entry.displayTitle().toLowerCase(Locale.ROOT).contains(needle)
                        || entry.host.toLowerCase(Locale.ROOT).contains(needle)) {
                    shown.add(entry);
                }
            }
        }
        if (sortByName) {
            Collections.sort(shown, (a, b) -> a.displayTitle().compareToIgnoreCase(b.displayTitle()));
        } else {
            Collections.sort(shown, (a, b) -> Long.compare(b.addedAt, a.addedAt));
        }
        countChip.setText(Nator.plural(shown.size(), "playlist", "playlists", "اشتراك واحد", "اشتراكان", "اشتراكات", "اشتراك"));
        if (shown.isEmpty()) {
            LinearLayout empty = Widgets.emptyState(context, "playlist_add",
                    all.isEmpty() ? Tr.t("No playlists yet", "لا اشتراكات بعد") : Tr.t("No playlists here", "لا اشتراكات هنا"),
                    all.isEmpty() ? Tr.t("Add an Xtream account to get started. You can add as many as you like and switch between them from the header.",
                            "أضف حساب Xtream للبدء. يمكنك إضافة أكثر من اشتراك والتبديل بينها من أعلى الشاشة.")
                            : Tr.t("No playlist matches this search.", "لا اشتراك يطابق هذا البحث."));
            TextView add = host.dialogFilledButton(Tr.t("Add playlist", "إضافة اشتراك"), () -> host.showAddPlaylist(null));
            empty.addView(add, Nator.margins(context, Nator.wrap(), 0, 20, 0, 0));
            list.addView(empty, Nator.margins(context, Nator.matchWidth(), 0, 80, 0, 0));
            firstFocus = add;
            return;
        }
        String activeId = host.hasSource() ? host.activePlaylistId() : null;
        for (PlaylistIndex.Entry entry : shown) {
            boolean active = entry.id.equals(activeId);
            View row = sourceRow(entry, active);
            list.addView(row, Nator.margins(context, Nator.matchWidth(), 0, 0, 0, 8));
        }
    }

    private View sourceRow(PlaylistIndex.Entry entry, boolean active) {
        LinearLayout row = Nator.row(context);
        GradientDrawable rest = active
                ? Nator.roundedStroke(context, Nator.SELECTION_SURFACE, 12, 1, Nator.SELECTION_BORDER)
                : Nator.roundedStroke(context, Nator.alpha(Nator.ON_SURFACE, 0.03f), 12, 1, Nator.alpha(Nator.ON_SURFACE, 0.06f));
        GradientDrawable focused = Nator.roundedStroke(context, Nator.SELECTION_SURFACE_STRONG, 12, 2, Nator.SELECTION);
        row.setBackground(Nator.states(rest, focused));
        Nator.focusable(row, 12);
        Nator.pad(row, 16, 10, 10, 10);
        row.setMinimumHeight(Nator.px(context, 72));
        row.setContentDescription(entry.displayTitle());
        row.setOnClickListener(v -> host.switchPlaylist(entry.id));

        FrameLayout iconBox = new FrameLayout(context);
        iconBox.setBackground(Nator.rounded(context, active ? Nator.alpha(Nator.SELECTION, 0.22f) : Nator.alpha(Nator.ON_SURFACE, 0.06f), 10));
        int iconColor = active ? Nator.SELECTION : Nator.ON_SURFACE_VARIANT;
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(Nator.px(context, 24), Nator.px(context, 24), Gravity.CENTER);
        iconBox.addView(Nator.icon(context, active ? "cloud_done" : "cloud", 24, iconColor), iconParams);
        row.addView(iconBox, Nator.margins(context, Nator.size(context, 44, 44), 0, 0, 14, 0));

        LinearLayout texts = Nator.column(context);
        LinearLayout titleLine = Nator.row(context);
        titleLine.addView(Nator.line(context, entry.displayTitle(), 16, Nator.W600, active ? Nator.SELECTION : Nator.HEADING),
                new LinearLayout.LayoutParams(0, -2, 1f));
        texts.addView(titleLine);
        if (active) {
            TextView badge = Nator.line(context, Tr.t("Active", "النشط"), 11.5f, Nator.W600, Nator.SELECTION_ON);
            badge.setBackground(Nator.rounded(context, Nator.SELECTION, 9999));
            Nator.pad(badge, 8, 2, 8, 2);
            titleLine.addView(badge, Nator.margins(context, Nator.wrap(), 8, 0, 0, 0));
        }
        String meta = "Xtream  ·  " + Tr.t("Added ", "أُضيف ") + addedDate(entry.addedAt)
                + "  ·  ⁨" + ServerAddressPolicy.display(entry.host) + "⁩";
        texts.addView(Nator.line(context, meta, 13, Nator.W400, Nator.BODY), Nator.margins(context, Nator.wrap(), 0, 3, 0, 0));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        List<View> actions = new ArrayList<>();
        if (active) {
            actions.add(host.iconButton("info_outline", 22, Tr.t("Account info", "معلومات الحساب"), v -> host.showAccountInfo()));
        }
        actions.add(host.iconButton("edit", 22, Tr.t("Edit playlist", "تعديل الاشتراك"), v -> host.editPlaylist(entry.id)));
        actions.add(host.iconButton("delete", 22, Tr.t("Delete playlist", "حذف الاشتراك"), v -> confirmDelete(entry)));
        for (View action : actions) {
            ((TextView) ((FrameLayout) action).getChildAt(0)).setTextColor(Nator.ON_SURFACE_VARIANT);
            row.addView(action, Nator.margins(context, Nator.size(context, 44, 44), 4, 0, 0, 0));
        }
        if (firstFocus == null || active) {
            firstFocus = row;
        }
        return row;
    }

    private static String addedDate(long at) {
        long when = at <= 0 ? System.currentTimeMillis() : at;
        Locale locale = Tr.arabic() ? new Locale("ar") : Locale.ENGLISH;
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(new Date(when));
    }

    private void confirmDelete(PlaylistIndex.Entry entry) {
        LinearLayout card = Nator.column(context);
        card.setBackground(Nator.rounded(context, Nator.DIALOG_BG, 28));
        Nator.pad(card, 24, 24, 24, 18);
        card.addView(Nator.text(context, Tr.t("Delete playlist?", "حذف الاشتراك؟"), 20, Nator.W600, Nator.HEADING));
        boolean last = host.playlistEntries().size() <= 1;
        String title = entry.displayTitle();
        TextView body = Nator.text(context, last
                        ? Tr.t("\"" + title + "\" will be removed from ZTV and you will be signed out.",
                        "سيُحذف «" + title + "» من ZTV وسيُسجَّل خروجك.")
                        : Tr.t("\"" + title + "\" will be removed from ZTV. Your other playlists stay as they are.",
                        "سيُحذف «" + title + "» من ZTV، وتبقى اشتراكاتك الأخرى كما هي."),
                13.5f, Nator.W400, Nator.BODY);
        Nator.lineHeight(body, 20);
        card.addView(body, Nator.margins(context, Nator.matchWidth(), 0, 12, 0, 0));
        LinearLayout actions = Nator.row(context);
        actions.setGravity(Gravity.END);
        TextView cancel = host.dialogTextButton(Tr.t("Cancel", "إلغاء"), host::dismissTopOverlay);
        actions.addView(cancel, Nator.margins(context, Nator.wrap(), 0, 0, 8, 0));
        actions.addView(host.dialogFilledButton(Tr.t("Delete", "حذف"), () -> {
            host.dismissTopOverlay();
            host.removeSource(entry.id);
        }));
        card.addView(actions, Nator.margins(context, Nator.matchWidth(), 0, 22, 0, 0));
        host.showDialog(card, 440, null);
        cancel.requestFocus();
    }
}
