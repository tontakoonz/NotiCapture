package com.notigateway.app;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    // ── Colors ───────────────────────────────────────
    static final int C_BG      = 0xFF0F1117;
    static final int C_SURFACE = 0xFF1A1D27;
    static final int C_SURFACE2= 0xFF232738;
    static final int C_BORDER  = 0xFF2A2E42;
    static final int C_TEXT    = 0xFFF9F9FB;
    static final int C_MUTED   = 0xFF6B7280;
    static final int C_BLUE    = 0xFF4F46E5;
    static final int C_GREEN   = 0xFF10B981;
    static final int C_RED     = 0xFFEF4444;
    static final int C_YELLOW  = 0xFFF59E0B;

    // ── Views ────────────────────────────────────────
    ScrollView scrollView;
    LinearLayout root;
    LinearLayout appContainer;
    Button btnAccess;
    Button btnRefresh;
    Button btnSaveFilter;
    Button btnSaveApps;
    Button btnReset;
    EditText editAccountFilter;
    EditText editApps;
    TextView txtNotiStatus;
    TextView txtWebhook;
    TextView txtStatusBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
        setContentView(scrollView);
        attachListeners();
        refreshUI();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUI();
    }

    // ── Build UI ─────────────────────────────────────

    void buildUI() {
        scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(C_BG);
        scrollView.setFillViewport(true);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), 0, dp(16), dp(40));
        scrollView.addView(root);

        buildHeader();
        buildStatusCard();
        buildAppsCard();
        buildAccountFilterCard();
        buildNotificationCard();
        buildResetCard();
        buildFooter();
    }

    void buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(17);
        header.setPadding(0, dp(36), 0, dp(28));

        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1A1D27, C_BG});
        header.setBackground(bg);

        TextView icon = new TextView(this);
        icon.setText(Config.APP_ICON_EMOJI);
        icon.setTextSize(30);
        icon.setGravity(17);
        GradientDrawable iconBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF6366F1, C_BLUE});
        iconBg.setShape(GradientDrawable.OVAL);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        iconLp.gravity = 1;
        icon.setLayoutParams(iconLp);
        icon.setBackground(iconBg);
        header.addView(icon);

        TextView title = new TextView(this);
        title.setText(Config.APP_NAME);
        title.setTextColor(C_TEXT);
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(17);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(12);
        titleLp.gravity = 1;
        title.setLayoutParams(titleLp);
        header.addView(title);

        TextView sub = new TextView(this);
        sub.setText(Config.APP_SUBTITLE);
        sub.setTextColor(C_MUTED);
        sub.setTextSize(12);
        sub.setGravity(17);
        header.addView(sub);

        root.addView(header);
    }

    void buildStatusCard() {
        LinearLayout card = makeCard();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        TextView label = sectionLabel("📡  Webhook");
        card.addView(label);

        txtWebhook = new TextView(this);
        txtWebhook.setText(Config.WEBHOOK_URL);
        txtWebhook.setTextColor(C_BLUE);
        txtWebhook.setTextSize(11);
        txtWebhook.setPadding(0, 0, 0, dp(12));
        card.addView(txtWebhook);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(16);

        txtStatusBadge = new TextView(this);
        txtStatusBadge.setTextSize(11);
        txtStatusBadge.setTypeface(null, Typeface.BOLD);
        txtStatusBadge.setPadding(dp(12), dp(6), dp(12), dp(6));
        row.addView(txtStatusBadge);

        btnRefresh = new Button(this);
        btnRefresh.setText("↺  Refresh");
        btnRefresh.setTextSize(11);
        btnRefresh.setTypeface(null, Typeface.BOLD);
        btnRefresh.setTextColor(C_BLUE);
        GradientDrawable refreshBg = new GradientDrawable();
        refreshBg.setColor(0xFF1A1D27);
        refreshBg.setStroke(dp(1), C_BLUE);
        refreshBg.setCornerRadius(dp(8));
        btnRefresh.setBackground(refreshBg);
        LinearLayout.LayoutParams refreshLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        refreshLp.leftMargin = dp(10);
        btnRefresh.setLayoutParams(refreshLp);
        row.addView(btnRefresh);

        card.addView(row);
        root.addView(card);
    }

    void buildAppsCard() {
        LinearLayout card = makeCard();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        card.addView(sectionLabel("📱  แอปธนาคารที่ Monitor (Package Name คั่นด้วย ,)"));

        appContainer = new LinearLayout(this);
        appContainer.setOrientation(LinearLayout.HORIZONTAL);
        appContainer.setGravity(16);
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams hsvLp = new LinearLayout.LayoutParams(-1, -2);
        hsvLp.bottomMargin = dp(10);
        hsv.setLayoutParams(hsvLp);
        hsv.addView(appContainer);
        card.addView(hsv);

        editApps = makeEditText("com.kasikornbank.k-mobile.banking,com.scb.phone,...");
        LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(-1, -2);
        editLp.bottomMargin = dp(10);
        editApps.setLayoutParams(editLp);
        card.addView(editApps);

        btnSaveApps = makePrimaryButton("💾  บันทึกแอป");
        card.addView(btnSaveApps);

        root.addView(card);
    }

    void buildAccountFilterCard() {
        LinearLayout card = makeCard();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        card.addView(sectionLabel("🏦  กรอง 4 หลักท้ายบัญชี (คั่นด้วย ,)"));

        TextView hint = new TextView(this);
        hint.setText("ตัวอย่าง: SCB X-0711 → 0711 | KPLUS xxx-x-x8300-x → 8300\nเว้นว่าง = รับทุกบัญชี");
        hint.setTextColor(C_MUTED);
        hint.setTextSize(11);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.bottomMargin = dp(10);
        hint.setLayoutParams(hintLp);
        card.addView(hint);

        editAccountFilter = makeEditText("เช่น 8300,0711,0133");
        LinearLayout.LayoutParams editLp = new LinearLayout.LayoutParams(-1, -2);
        editLp.bottomMargin = dp(10);
        editAccountFilter.setLayoutParams(editLp);
        card.addView(editAccountFilter);

        btnSaveFilter = makePrimaryButton("💾  บันทึก Filter");
        card.addView(btnSaveFilter);

        root.addView(card);
    }

    void buildNotificationCard() {
        LinearLayout card = makeCard();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);

        card.addView(sectionLabel("🔔  Notification Access"));

        txtNotiStatus = new TextView(this);
        txtNotiStatus.setTextSize(13);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.bottomMargin = dp(12);
        txtNotiStatus.setLayoutParams(statusLp);
        card.addView(txtNotiStatus);

        btnAccess = new Button(this);
        btnAccess.setText("เปิดสิทธิ์ Notification Access");
        btnAccess.setTextColor(0xFF000000);
        btnAccess.setTextSize(13);
        btnAccess.setTypeface(null, Typeface.BOLD);
        GradientDrawable accessBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{C_YELLOW, 0xFFD97706});
        accessBg.setCornerRadius(dp(12));
        btnAccess.setBackground(accessBg);
        btnAccess.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(50)));
        card.addView(btnAccess);

        root.addView(card);
    }

    void buildResetCard() {
        btnReset = new Button(this);
        btnReset.setText("🗑  รีเซ็ตการตั้งค่าทั้งหมด");
        btnReset.setTextColor(C_RED);
        btnReset.setTextSize(13);
        btnReset.setTypeface(null, Typeface.BOLD);
        GradientDrawable resetBg = new GradientDrawable();
        resetBg.setColor(C_SURFACE);
        resetBg.setStroke(dp(1), C_RED);
        resetBg.setCornerRadius(dp(12));
        btnReset.setBackground(resetBg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(50));
        lp.bottomMargin = dp(12);
        btnReset.setLayoutParams(lp);
        root.addView(btnReset);
    }

    void buildFooter() {
        TextView footer = new TextView(this);
        footer.setText(Config.APP_FOOTER);
        footer.setTextColor(C_MUTED);
        footer.setTextSize(11);
        footer.setGravity(17);
        footer.setPadding(0, dp(16), 0, 0);
        root.addView(footer);
    }

    // ── Listeners ────────────────────────────────────

    void attachListeners() {
        btnAccess.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
            }
        });

        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                refreshUI();
                toastCustom("↺ Refreshed", "#4F46E5");
            }
        });

        btnSaveFilter.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String filter = editAccountFilter.getText().toString().trim();
                Prefs.saveAccountFilter(MainActivity.this, filter);
                toastCustom("💾 บันทึก Filter: " + (filter.isEmpty() ? "ทุกบัญชี" : filter), "#10B981");
            }
        });

        btnSaveApps.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String apps = editApps.getText().toString().trim();
                Prefs.saveApps(MainActivity.this, apps);
                loadAppChips();
                toastCustom("💾 บันทึกแอปแล้ว", "#10B981");
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.clearAll(MainActivity.this);
                refreshUI();
                toastCustom("🗑 รีเซ็ตแล้ว", "#EF4444");
            }
        });
    }

    // ── Refresh ──────────────────────────────────────

    void refreshUI() {
        // Webhook URL
        txtWebhook.setText(Config.WEBHOOK_URL);

        // Active badge
        if ("1".equals(Prefs.getActive(this))) {
            txtStatusBadge.setText("  ACTIVE  ");
            txtStatusBadge.setTextColor(C_GREEN);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF064E3B);
            bg.setStroke(dp(1), C_GREEN);
            bg.setCornerRadius(dp(20));
            txtStatusBadge.setBackground(bg);
        } else {
            txtStatusBadge.setText("  INACTIVE  ");
            txtStatusBadge.setTextColor(C_RED);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF450A0A);
            bg.setStroke(dp(1), C_RED);
            bg.setCornerRadius(dp(20));
            txtStatusBadge.setBackground(bg);
        }

        // Notification access
        if (isNotificationAccessGranted()) {
            txtNotiStatus.setText("🟢  Notification Access: เปิดอยู่แล้ว");
            txtNotiStatus.setTextColor(C_GREEN);
            btnAccess.setVisibility(View.GONE);
        } else {
            txtNotiStatus.setText("🔴  Notification Access: ยังไม่ได้เปิด — กดปุ่มด้านล่าง");
            txtNotiStatus.setTextColor(C_YELLOW);
            btnAccess.setVisibility(View.VISIBLE);
        }

        // Apps
        String savedApps = Prefs.getApps(this);
        editApps.setText(savedApps);
        loadAppChips();

        // Account filter
        editAccountFilter.setText(Prefs.getAccountFilter(this));
    }

    void loadAppChips() {
        appContainer.removeAllViews();
        String apps = Prefs.getApps(this);
        if (apps == null || apps.trim().isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("ยังไม่ได้ตั้งค่าแอป");
            tv.setTextColor(C_MUTED);
            tv.setTextSize(12);
            appContainer.addView(tv);
            return;
        }
        PackageManager pm = getPackageManager();
        boolean any = false;
        for (String pkg : apps.split(",")) {
            String p = pkg.trim();
            if (p.isEmpty()) continue;
            any = true;
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(16);
            chip.setPadding(dp(10), dp(6), dp(12), dp(6));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(C_SURFACE2);
            chipBg.setStroke(dp(1), C_BORDER);
            chipBg.setCornerRadius(dp(20));
            chip.setBackground(chipBg);
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipLp.rightMargin = dp(8);
            chip.setLayoutParams(chipLp);

            try {
                Drawable icon = pm.getApplicationIcon(p);
                ImageView iv = new ImageView(this);
                iv.setImageDrawable(icon);
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(dp(18), dp(18));
                ivLp.rightMargin = dp(6);
                iv.setLayoutParams(ivLp);
                chip.addView(iv);
            } catch (Exception ignored) {}

            TextView label = new TextView(this);
            label.setText(bankName(p));
            label.setTextColor(C_TEXT);
            label.setTextSize(11);
            label.setTypeface(null, Typeface.BOLD);
            chip.addView(label);
            appContainer.addView(chip);
        }
        if (!any) {
            TextView tv = new TextView(this);
            tv.setText("ไม่พบแอปที่ติดตั้ง");
            tv.setTextColor(C_MUTED);
            tv.setTextSize(12);
            appContainer.addView(tv);
        }
    }

    // ── Helpers ──────────────────────────────────────

    boolean isNotificationAccessGranted() {
        String s = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return s != null && s.contains(getPackageName());
    }

    String bankName(String pkg) {
        if (pkg.contains("kasikorn") || pkg.contains("kbank")) return "K PLUS";
        if (pkg.contains("scb")) return "SCB";
        if (pkg.contains("truemoney")) return "TrueWallet";
        if (pkg.contains("bbl")) return "BBL";
        if (pkg.contains("ktb")) return "KTB";
        if (pkg.contains("krungsri")) return "Krungsri";
        if (pkg.contains("ttb")) return "TTB";
        if (pkg.contains("line")) return "LINE";
        return pkg.length() > 12 ? pkg.substring(0, 12) + ".." : pkg;
    }

    LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_SURFACE);
        bg.setStroke(dp(1), C_BORDER);
        bg.setCornerRadius(dp(16));
        card.setBackground(bg);
        return card;
    }

    TextView sectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(C_MUTED);
        tv.setTextSize(11);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setLetterSpacing(0.05f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(10);
        tv.setLayoutParams(lp);
        return tv;
    }

    EditText makeEditText(String hint) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(C_MUTED);
        et.setTextColor(C_TEXT);
        et.setTextSize(13);
        et.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(C_SURFACE2);
        bg.setStroke(dp(1), C_BLUE);
        bg.setCornerRadius(dp(10));
        et.setBackground(bg);
        return et;
    }

    Button makePrimaryButton(String text) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(0xFFFFFFFF);
        btn.setTextSize(13);
        btn.setTypeface(null, Typeface.BOLD);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{C_BLUE, 0xFF6366F1});
        bg.setCornerRadius(dp(10));
        btn.setBackground(bg);
        btn.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(46)));
        return btn;
    }

    int dp(int px) {
        return Math.round(px * getResources().getDisplayMetrics().density);
    }

    void toastCustom(final String msg, final String hex) {
        runOnUiThread(new Runnable() {
            @Override public void run() {
                Toast t = Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT);
                View v = t.getView();
                if (v != null) {
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(C_SURFACE);
                    bg.setStroke(dp(2), Color.parseColor(hex));
                    bg.setCornerRadius(dp(14));
                    v.setBackground(bg);
                    v.setPadding(dp(16), dp(12), dp(16), dp(12));
                }
                t.show();
            }
        });
    }
}
