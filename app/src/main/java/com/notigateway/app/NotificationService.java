package com.notigateway.app;

import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class NotificationService extends NotificationListenerService {
    private static final String TAG = "NotiGateway";
    private static final HashMap<String, Long> seen = new HashMap<>();

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {}

    @Override
    public void onListenerConnected() {
        super.onListenerConnected();
        Log.d(TAG, "Listener connected — webhook: " + Config.WEBHOOK_URL);
    }

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            if (sbn.getNotification() == null) return;
            Bundle extras = sbn.getNotification().extras;
            if (extras == null) return;

            CharSequence csText  = extras.getCharSequence("android.text");
            CharSequence csTitle = extras.getCharSequence("android.title");
            if (csText == null) return;

            final String pkg   = sbn.getPackageName();
            final String text  = csText.toString();
            final String title = csTitle != null ? csTitle.toString() : "";
            final long   ts    = System.currentTimeMillis();

            Log.d(TAG, "NOTI pkg=" + pkg + " title=" + title + " | " + text);

            // Dedup
            final String hash = md5(pkg + title + text);
            synchronized (seen) {
                Long last = seen.get(hash);
                if (last != null && ts - last < Config.DEDUP_MS) {
                    Log.d(TAG, "SKIP dup");
                    return;
                }
                seen.put(hash, ts);
            }

            String combined   = text + " " + title;
            String direction  = detectDirection(combined);
            String amount     = parseAmount(pkg, combined);

            if (!"IN".equals(direction)) {
                Log.d(TAG, "SKIP direction=" + direction);
                return;
            }

            double amt = 0;
            try { amt = Double.parseDouble(amount); } catch (Exception ignored) {}
            if (amt <= 0) {
                Log.d(TAG, "SKIP amount=0");
                return;
            }

            // Check app whitelist
            String apps = Prefs.getApps(this);
            if (!isAllowed(pkg, apps)) {
                Log.d(TAG, "SKIP pkg not in apps list: " + pkg);
                return;
            }

            // Check account filter
            String account = extractAccount(combined);
            String accountFilter = Prefs.getAccountFilter(this);
            if (!accountFilter.trim().isEmpty() && !isAccountAllowed(account, accountFilter)) {
                Log.d(TAG, "SKIP account=" + account + " not in filter=" + accountFilter);
                return;
            }

            // Build and send payload
            String fromName  = extractName(combined);
            String bankLabel = bankLabel(pkg, title);
            Log.d(TAG, "SEND amount=" + amount + " acc=" + account + " bank=" + bankLabel);

            final JSONObject payload = new JSONObject();
            payload.put("app",       pkg);
            payload.put("app_name",  bankLabel);
            payload.put("title",     title);
            payload.put("text",      text);
            payload.put("amount",    amount);
            payload.put("direction", direction);
            payload.put("account",   account);
            payload.put("from_name", fromName);
            payload.put("txid",      hash);
            payload.put("time",      ts);

            postEvent(payload);

        } catch (Exception e) {
            Log.e(TAG, "onNotificationPosted: " + e.getMessage());
        }
    }

    // ── HTTP ─────────────────────────────────────────

    private void postEvent(final JSONObject payload) {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String resp = ApiClient.post(Config.WEBHOOK_URL, payload.toString());
                    Log.d(TAG, "webhook resp=" + resp);
                } catch (Exception e) {
                    Log.e(TAG, "postEvent error: " + e.getMessage());
                    enqueue(payload);
                    flushQueue();
                }
            }
        }).start();
    }

    private synchronized void enqueue(JSONObject payload) {
        try {
            String str = Prefs.getQueue(this);
            JSONArray arr = (str.isEmpty()) ? new JSONArray() : new JSONArray(str);
            arr.put(payload);
            Prefs.saveQueue(this, arr.toString());
        } catch (Exception e) {
            Log.e(TAG, "enqueue: " + e.getMessage());
        }
    }

    private void flushQueue() {
        new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String str = Prefs.getQueue(NotificationService.this);
                    if (str.isEmpty()) return;
                    JSONArray arr    = new JSONArray(str);
                    JSONArray failed = new JSONArray();
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject item = arr.getJSONObject(i);
                        try {
                            ApiClient.post(Config.WEBHOOK_URL, item.toString());
                        } catch (Exception e) {
                            failed.put(item);
                        }
                    }
                    Prefs.saveQueue(NotificationService.this, failed.toString());
                } catch (Exception e) {
                    Log.e(TAG, "flushQueue: " + e.getMessage());
                }
            }
        }).start();
    }

    // ── Parsing ──────────────────────────────────────

    private String parseAmount(String pkg, String str) {
        String m = matchFirst(str, "(?:รับเงิน|ได้รับเงิน|ได้รับ|โอนเข้า|เงินเข้า|เข้าบัญชี|รับโอน|ฝากเงิน|จำนวนเงิน|ยอดเงิน|ยอดโอน|Amount|amount)\\s*:?\\s*([0-9,]+\\.?[0-9]*)");
        if (!m.equals("0")) return m.replace(",", "");
        String m2 = matchFirst(str, "([0-9,]+\\.?[0-9]*)\\s*(?:บาท|THB|Baht)");
        if (!m2.equals("0")) return m2.replace(",", "");
        String m3 = matchFirst(str, "([0-9,]+\\.[0-9]{2})");
        return m3.equals("0") ? "0" : m3.replace(",", "");
    }

    private String detectDirection(String str) {
        if (str.contains("รายการเงินออก") || str.contains("เงินออก") || str.contains("โอนออก") ||
            str.contains("ถอนเงิน")       || str.contains("ชำระเงิน") || str.contains("จ่ายเงิน") ||
            str.contains("หักบัญชี")      || str.contains("ออกจากบัญชี") ||
            str.contains("Paid")          || str.contains("paid")) return "OUT";
        return "IN";
    }

    private String extractAccount(String str) {
        String m = matchFirst(str, "[xX]-?(\\d{4})");
        if (!m.equals("0")) return m;
        String m2 = matchFirst(str, "[xX*](\\d{3,4})-[xX]");
        if (!m2.equals("0")) return m2;
        String m3 = matchFirst(str, "[xX*](\\d{3,4})");
        if (!m3.equals("0")) return m3;
        String m4 = matchFirst(str, "(?:บัญชี|acct)\\s*[xX*-]*(\\d{3,4})");
        return m4.equals("0") ? "" : m4;
    }

    private String extractName(String str) {
        String m = matchFirst(str, "(?:นาย|นาง|นางสาว|Mr\\.?|Mrs\\.?|Ms\\.?)\\s*([ก-๙a-zA-Z]+(?:\\s[ก-๙a-zA-Z]+)?)");
        if (!m.equals("0")) return m;
        String m2 = matchFirst(str, "จาก\\s*([ก-๙a-zA-Z ]{2,30})");
        return m2.equals("0") ? "" : m2.trim();
    }

    private String bankLabel(String pkg, String title) {
        if (pkg.equals("com.scb.phone") || pkg.contains("scb")) return "SCB";
        if (pkg.contains("kasikorn") || pkg.contains("kbank")) return "KPLUS";
        if (pkg.contains("truemoney")) return "TRUEWALLET";
        if (pkg.contains("bbl")) return "BBL";
        if (pkg.contains("ktb")) return "KTB";
        if (pkg.contains("krungsri")) return "KRUNGSRI";
        if (pkg.contains("ttb")) return "TTB";
        String t = title.toLowerCase();
        if (t.contains("scb")) return "SCB";
        if (t.contains("kbank") || t.contains("kasikorn") || t.contains("kplus")) return "KPLUS";
        if (t.contains("truemoney")) return "TRUEWALLET";
        if (t.contains("bbl") || t.contains("bangkok bank")) return "BBL";
        if (t.contains("ktb") || t.contains("krungthai")) return "KTB";
        if (t.contains("krungsri") || t.contains("bay")) return "KRUNGSRI";
        if (t.contains("ttb") || t.contains("tmb")) return "TTB";
        return "BANK";
    }

    private boolean isAllowed(String pkg, String apps) {
        if (apps == null || apps.trim().isEmpty()) return true;
        for (String s : apps.split(",")) {
            String t = s.trim();
            if (pkg.equals(t)) return true;
            if (t.contains("kasikorn") && pkg.contains("kasikorn")) return true;
        }
        return false;
    }

    private boolean isAccountAllowed(String account, String filter) {
        if (account == null || account.isEmpty()) return false;
        for (String s : filter.split(",")) {
            if (account.trim().equals(s.trim())) return true;
        }
        return false;
    }

    private String matchFirst(String str, String pattern) {
        try {
            Matcher m = Pattern.compile(pattern).matcher(str);
            if (m.find()) {
                String g = m.group(1);
                return g != null ? g : "0";
            }
        } catch (Exception ignored) {}
        return "0";
    }

    private String md5(String str) {
        try {
            byte[] d = MessageDigest.getInstance("MD5").digest(str.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return str;
        }
    }
}
