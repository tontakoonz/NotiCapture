package com.notigateway.app;

/**
 * ===================================================
 *  NotiGateway — Configuration
 *  แก้ไขค่าในไฟล์นี้เพื่อ config แอปทั้งหมด
 * ===================================================
 */
public class Config {

    // ── Webhook ──────────────────────────────────────
    // URL ที่จะรับ POST payload เมื่อมีเงินเข้า
    public static final String WEBHOOK_URL = "https://webhook.site/15b4e66b-f746-4ad5-b840-866c13b6ae6e";

    // ── App Info ─────────────────────────────────────
    // ชื่อแอปที่แสดงในหน้าหลัก
    public static final String APP_NAME = "NotiGateway";
    // คำอธิบายใต้ชื่อ
    public static final String APP_SUBTITLE = "Notification Webhook v1.0";
    // Emoji icon ที่แสดงในหัว
    public static final String APP_ICON_EMOJI = "⚡";
    // Footer text
    public static final String APP_FOOTER = "⚡ NotiGateway v1.0  © 2025";

    // ── Account Filter ────────────────────────────────
    // 4 หลักท้ายบัญชีที่ต้องการรับ (คั่นด้วย ,)
    // ถ้าเว้นว่างไว้ = รับทุกบัญชี
    // ตัวอย่าง: "8300,0711,0133"
    public static final String DEFAULT_ACCOUNT_FILTER = "";

    // ── Monitored Apps ────────────────────────────────
    // Package name ของแอปธนาคารที่ต้องการ monitor (คั่นด้วย ,)
    // ถ้าเว้นว่างไว้ = monitor ทุกแอปธนาคาร
    public static final String DEFAULT_APPS = "com.kasikornbank.k-mobile.banking,com.kasikorn.retail.mbanking.wap,com.scb.phone,com.truemoney.android.wallet,com.bbl.mobilebanking,com.ktb.next,com.krungsriasset.bam,com.ttb.touchpoint";

    // ── Dedup Window ──────────────────────────────────
    // ระยะเวลา (ms) ที่จะ ignore notification ซ้ำ
    public static final long DEDUP_MS = 1000;

    // ── Network Timeout ───────────────────────────────
    // Timeout (ms) สำหรับ HTTP request
    public static final int HTTP_TIMEOUT_MS = 12000;
}
