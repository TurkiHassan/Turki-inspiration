package com.ztv.player.workspace;

import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.ztv.player.data.ServerAddressPolicy;
import com.ztv.player.data.XtreamAccountInfo;
import com.ztv.player.ui.Tr;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Xtream account info dialog (status pill, expiry with the warn/expired tints, server, user). */
final class AccountInfoDialog {
    private final WorkspaceActivity host;
    private final Context context;
    private LinearLayout rows;

    AccountInfoDialog(WorkspaceActivity host) {
        this.host = host;
        this.context = host;
    }

    void show() {
        if (!host.hasSource()) {
            return;
        }
        LinearLayout card = Nator.column(context);
        card.setBackground(Nator.rounded(context, Nator.DIALOG_BG, 28));
        Nator.pad(card, 24, 22, 24, 18);
        card.addView(Nator.text(context, Tr.t("Account info", "معلومات الحساب"), 20, Nator.W600, Nator.HEADING));
        card.addView(Nator.text(context, host.playlistTitle(), 13, Nator.W400, Nator.BODY), Nator.margins(context, Nator.wrap(), 0, 4, 0, 0));
        rows = Nator.column(context);
        rows.setBackground(Nator.roundedStroke(context, Nator.WIDGET_BG, 12, 1, Nator.CARD_BORDER));
        card.addView(rows, Nator.margins(context, Nator.matchWidth(), 0, 18, 0, 0));
        row(Tr.t("Server", "الخادم"), ServerAddressPolicy.display(host.credentials().host()), Nator.HEADING, 0);
        row(Tr.t("Username", "اسم المستخدم"), host.credentials().username(), Nator.HEADING, 0);
        row(Tr.t("Status", "الحالة"), Tr.t("Loading...", "جارٍ التحميل..."), Nator.BODY, 0);
        LinearLayout actions = Nator.row(context);
        actions.setGravity(Gravity.END);
        TextView close = host.dialogTextButton(Tr.t("Close", "إغلاق"), host::dismissTopOverlay);
        actions.addView(close);
        card.addView(actions, Nator.margins(context, Nator.matchWidth(), 0, 18, 0, 0));
        host.showDialog(card, 520, null);
        close.requestFocus();
        host.catalog.loadAccountInfo(this::render);
    }

    private void render(XtreamAccountInfo info) {
        if (rows == null || rows.getChildCount() < 5) {
            return;
        }
        while (rows.getChildCount() > 3) {
            rows.removeViewAt(rows.getChildCount() - 1);
        }
        if (info == null) {
            row(Tr.t("Status", "الحالة"), Tr.t("Unavailable", "غير متاح"), Nator.ERROR, 0);
            return;
        }
        boolean active = "Active".equalsIgnoreCase(info.status());
        String status = info.status().isEmpty() ? Tr.t("Unknown", "غير معروف") : active ? Tr.t(info.status(), "فعّال") : info.status();
        row(Tr.t("Status", "الحالة"), status, active ? Nator.SUCCESS : Nator.LIVE_COLOR,
                active ? Nator.alpha(Nator.SUCCESS, 0.14f) : Nator.alpha(Nator.LIVE_COLOR, 0.14f));
        if (info.hasExpiry()) {
            long days = (info.expiryEpochSeconds() * 1000L - System.currentTimeMillis()) / 86_400_000L;
            String date = new SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(new Date(info.expiryEpochSeconds() * 1000L));
            int color = days < 0 ? Nator.LIVE_COLOR : days <= 14 ? Nator.RATING_GOLD : Nator.HEADING;
            int tint = days < 0 ? Nator.alpha(Nator.LIVE_COLOR, 0.14f) : days <= 14 ? Nator.alpha(Nator.RATING_GOLD, 0.16f) : 0;
            row(Tr.t("Expires", "ينتهي"), date + (days >= 0
                    ? "  ·  " + Tr.t(days + " days left", "باقي " + Tr.count((int) days, "day", "days", "يوم واحد", "يومان", "أيام", "يومًا"))
                    : "  ·  " + Tr.t("expired", "منتهٍ")), color, tint);
        } else {
            row(Tr.t("Expires", "ينتهي"), Tr.t("Unlimited", "بلا حد"), Nator.HEADING, 0);
        }
    }

    private void row(String label, String value, int color, int tint) {
        if (rows.getChildCount() > 0) {
            rows.addView(Nator.hairline(context, Nator.ROW_DIVIDER), new LinearLayout.LayoutParams(-1, Math.max(1, Nator.px(context, 1))));
        }
        LinearLayout line = Nator.row(context);
        Nator.pad(line, 16, 13, 16, 13);
        line.addView(Nator.text(context, label, 13.5f, Nator.W500, Nator.BODY), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView text = Nator.text(context, value, 13.5f, Nator.W500, color);
        if (tint != 0) {
            text.setBackground(Nator.pill(context, tint));
            Nator.pad(text, 10, 3, 10, 3);
        }
        line.addView(text);
        rows.addView(line);
    }
}
