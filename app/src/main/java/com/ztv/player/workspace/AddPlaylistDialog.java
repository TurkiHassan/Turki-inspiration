package com.ztv.player.workspace;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.ztv.player.data.ServerAddressPolicy;
import com.ztv.player.data.XtreamApiClient;
import com.ztv.player.data.XtreamCredentials;
import com.ztv.player.ui.Tr;

/**
 * IPTVnator's "Add playlist" dialog: the six connection methods (Xtream credentials is the
 * one ZTV speaks), the outlined fields, the cleartext note and Clear / Cancel /
 * Test HTTPS and HTTP / Add playlist.
 */
final class AddPlaylistDialog {
    private final WorkspaceActivity host;
    private final Context context;
    private final XtreamCredentials prefill;
    /** The playlist being edited, or null when adding a new one. */
    private final String editingId;
    private EditText title;
    private EditText server;
    private EditText username;
    private EditText password;
    private TextView status;
    private TextView addButton;
    private boolean busy;

    AddPlaylistDialog(WorkspaceActivity host, XtreamCredentials prefill, String editingId) {
        this.host = host;
        this.context = host;
        this.prefill = prefill;
        this.editingId = prefill == null ? null : editingId;
    }

    void show() {
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setBackground(Nator.rounded(context, Nator.DIALOG_BG, 28));
        LinearLayout card = Nator.column(context);
        Nator.pad(card, 24, 20, 24, 20);
        scroll.addView(card, new ScrollView.LayoutParams(-1, -2));

        card.addView(Nator.text(context, prefill != null ? Tr.t("Edit playlist", "تعديل الاشتراك") : Tr.t("Add playlist", "إضافة اشتراك"), 20, Nator.W600, Nator.HEADING));
        card.addView(Nator.text(context, Tr.t("Enter the Xtream details your provider sent you.",
                        "أدخل بيانات Xtream التي أرسلها لك مزوّد الخدمة."), 14, Nator.W400, Nator.BODY),
                Nator.margins(context, Nator.wrap(), 0, 6, 0, 4));

        title = field(Tr.t("Playlist name (optional)", "اسم الاشتراك (اختياري)"));
        server = field(Tr.t("Server URL*", "عنوان الخادم*"));
        server.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        username = field(Tr.t("Username*", "اسم المستخدم*"));
        password = field(Tr.t("Password*", "كلمة المرور*"));
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setImeOptions(EditorInfo.IME_ACTION_DONE);
        if (prefill != null) {
            com.ztv.player.data.PlaylistIndex.Entry entry = host.playlists.entry(editingId);
            title.setText(entry == null ? "" : entry.title);
            server.setText(ServerAddressPolicy.display(prefill.host()));
            username.setText(prefill.username());
            password.setText(prefill.password());
        }

        card.addView(fieldBox(title), Nator.margins(context, new LinearLayout.LayoutParams(-1, Nator.px(context, 52)), 0, 18, 0, 0));
        card.addView(fieldBox(server), Nator.margins(context, new LinearLayout.LayoutParams(-1, Nator.px(context, 52)), 0, 12, 0, 0));
        TextView hint = Nator.text(context, Tr.t("Server address, e.g. http://host:port", "عنوان الخادم، مثل http://host:port"), 11, Nator.W400, Nator.MUTED);
        card.addView(hint, Nator.margins(context, Nator.wrap(), 16, 4, 0, 0));
        card.addView(fieldBox(username), Nator.margins(context, new LinearLayout.LayoutParams(-1, Nator.px(context, 52)), 0, 10, 0, 0));
        card.addView(fieldBox(password), Nator.margins(context, new LinearLayout.LayoutParams(-1, Nator.px(context, 52)), 0, 12, 0, 0));

        status = Nator.text(context, Tr.t("This test may send your username and password over unencrypted HTTP if HTTPS is unavailable.", "قد يرسل هذا الاختبار اسم المستخدم وكلمة المرور عبر HTTP غير المشفّر إن لم يتوفر HTTPS."),
                13.5f, Nator.W400, Nator.BODY);
        card.addView(status, Nator.margins(context, Nator.matchWidth(), 0, 16, 0, 0));

        LinearLayout actions = Nator.row(context);
        actions.addView(host.dialogTextButton(Tr.t("Clear", "مسح"), () -> {
            title.setText("");
            server.setText("");
            username.setText("");
            password.setText("");
        }));
        actions.addView(Nator.spacer(context));
        actions.addView(host.dialogTextButton(Tr.t("Cancel", "إلغاء"), host::dismissTopOverlay), Nator.margins(context, Nator.wrap(), 0, 0, 8, 0));
        actions.addView(Widgets.outlinedPill(context, null, Tr.t("Test connection", "اختبار الاتصال"), () -> submit(true)),
                Nator.margins(context, Nator.wrap(), 0, 0, 8, 0));
        addButton = host.dialogFilledButton(prefill != null ? Tr.t("Save", "حفظ") : Tr.t("Add playlist", "إضافة اشتراك"), () -> submit(false));
        actions.addView(addButton);
        card.addView(actions, Nator.margins(context, Nator.matchWidth(), 0, 18, 0, 0));

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateEnabled();
            }
        };
        for (EditText edit : new EditText[]{title, server, username, password}) {
            edit.addTextChangedListener(watcher);
        }
        password.setOnEditorActionListener((v, actionId, event) -> {
            submit(false);
            return true;
        });
        updateEnabled();

        host.showDialog(scroll, 780, null);
        View first = prefill != null && prefill.username().isEmpty() ? username : title;
        first.post(first::requestFocus);
    }

    private EditText field(String label) {
        EditText edit = new EditText(context);
        edit.setHint(label);
        edit.setSingleLine(true);
        edit.setBackground(null);
        edit.setTypeface(Nator.face(Nator.W400));
        edit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15 * Nator.K);
        edit.setTextColor(Nator.HEADING);
        edit.setHintTextColor(Nator.BODY);
        edit.setImeOptions(EditorInfo.IME_ACTION_NEXT | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        Nator.pad(edit, 16, 0, 16, 0);
        edit.setGravity(Gravity.CENTER_VERTICAL);
        return edit;
    }

    /** Outlined Material field: 1px outline, focused = 2px selection outline. */
    private View fieldBox(EditText edit) {
        FrameLayout box = new FrameLayout(context);
        GradientDrawable rest = Nator.roundedStroke(context, Nator.SEGMENTED_BG, 10, 1, Nator.OUTLINE);
        GradientDrawable focused = Nator.roundedStroke(context, Nator.CARD_HOVER_BG, 10, 3, Nator.FOCUS_RING);
        box.setBackground(rest);
        edit.setOnFocusChangeListener((v, hasFocus) -> box.setBackground(hasFocus ? focused : rest));
        box.addView(edit, new FrameLayout.LayoutParams(-1, -1));
        return box;
    }

    private boolean valid() {
        return !server.getText().toString().trim().isEmpty()
                && !username.getText().toString().trim().isEmpty()
                && !password.getText().toString().isEmpty();
    }

    private void updateEnabled() {
        boolean enabled = valid() && !busy;
        addButton.setAlpha(enabled ? 1f : 0.45f);
    }

    private void submit(boolean testOnly) {
        if (busy || !valid()) {
            status.setText(Tr.t("Fill in server URL, username and password.", "أدخل عنوان الخادم واسم المستخدم وكلمة المرور."));
            status.setTextColor(Nator.ERROR);
            return;
        }
        String host = ServerAddressPolicy.normalize(server.getText().toString());
        if (host.isEmpty()) {
            status.setText(Tr.t("Enter a valid server address, e.g. example.com:8080", "أدخل عنوان خادم صحيحًا، مثل example.com:8080"));
            status.setTextColor(Nator.ERROR);
            server.requestFocus();
            return;
        }
        XtreamCredentials credentials = new XtreamCredentials(host, username.getText().toString().trim(), password.getText().toString());
        busy = true;
        updateEnabled();
        status.setText(testOnly ? Tr.t("Testing connection...", "جارٍ اختبار الاتصال...") : Tr.t("Connecting to " + ServerAddressPolicy.display(host) + "...", "جارٍ الاتصال بـ " + ServerAddressPolicy.display(host) + "..."));
        status.setTextColor(Nator.ON_SURFACE);
        this.host.api.authenticateAt(credentials, new XtreamApiClient.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean authenticated) {
                busy = false;
                updateEnabled();
                if (!authenticated) {
                    status.setText(Tr.t("Invalid account or inactive subscription.", "الحساب غير صحيح أو الاشتراك غير فعّال."));
                    status.setTextColor(Nator.ERROR);
                    return;
                }
                if (testOnly) {
                    status.setText(Tr.t("Connection OK: the account is active.", "الاتصال ناجح: الحساب فعّال."));
                    status.setTextColor(Nator.SUCCESS);
                    return;
                }
                String name = title.getText().toString().trim();
                AddPlaylistDialog.this.host.dismissTopOverlay();
                AddPlaylistDialog.this.host.onSourceAdded(credentials, name, editingId);
            }

            @Override
            public void onError(Exception exception) {
                busy = false;
                updateEnabled();
                status.setText(XtreamApiClient.isServerUnreachable(exception)
                        ? Tr.t("Can't reach " + ServerAddressPolicy.display(host) + ". Check the server address and try again.",
                        "تعذّر الوصول إلى " + ServerAddressPolicy.display(host) + ". تحقق من عنوان الخادم وحاول مرة أخرى.")
                        : Tr.t("Unable to sign in. Check the account and try again.", "تعذّر تسجيل الدخول. تحقق من الحساب وحاول مرة أخرى."));
                status.setTextColor(Nator.ERROR);
            }
        });
    }
}
