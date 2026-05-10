# NotiGateway

Android app ที่ดัก Notification จากแอปธนาคารแล้วส่ง POST ไปยัง Webhook URL ที่กำหนด

---

## Features

- ดัก Notification เงินเข้าจากแอปธนาคารไทย (KPLUS, SCB, TrueWallet, BBL, KTB, Krungsri, TTB)
- กรองเฉพาะ **4 หลักท้ายบัญชี** ที่ต้องการ
- ส่ง payload JSON ไปยัง Webhook URL ทันที
- มี retry queue เมื่อ network ล้มเหลว
- Config ทุกอย่างได้ในหน้าแอป หรือแก้ไขใน `Config.java` ก่อน build

---

## Configuration

แก้ไขไฟล์ [`app/src/main/java/com/notigateway/app/Config.java`](app/src/main/java/com/notigateway/app/Config.java)

```java
// Webhook URL ที่รับ POST
public static final String WEBHOOK_URL = "https://webhook.site/your-uuid-here";

// ชื่อแอป
public static final String APP_NAME = "NotiGateway";

// 4 หลักท้ายบัญชีที่ต้องการรับ (คั่นด้วย ,) — เว้นว่าง = รับทุกบัญชี
public static final String DEFAULT_ACCOUNT_FILTER = "8300,0711";

// Package name แอปธนาคารที่ monitor (คั่นด้วย ,)
public static final String DEFAULT_APPS = "com.kasikornbank.k-mobile.banking,com.scb.phone,...";
```

---

## Webhook Payload

เมื่อมีเงินเข้า แอปจะส่ง POST request พร้อม JSON body:

```json
{
  "app":       "com.kasikornbank.k-mobile.banking",
  "app_name":  "KPLUS",
  "title":     "K PLUS",
  "text":      "รับเงินโอน 1,500.00 บาท จากบัญชี xxx-x-x8300-x",
  "amount":    "1500.00",
  "direction": "IN",
  "account":   "8300",
  "from_name": "",
  "txid":      "md5hash",
  "time":      1715000000000
}
```

---

## Account Filter

ระบบดึง 4 หลักท้ายบัญชีจาก notification text อัตโนมัติ:

| ธนาคาร | ตัวอย่าง Notification | หลักที่ดึง |
|--------|----------------------|-----------|
| SCB    | `X-0711`             | `0711`    |
| KPLUS  | `xxx-x-x8300-x`      | `8300`    |
| BBL    | `X-0133`             | `0133`    |

กรอก filter ในหน้าแอป หรือตั้งค่า `DEFAULT_ACCOUNT_FILTER` ใน `Config.java`

---

## Build

### Requirements
- Android Studio หรือ JDK 11+
- Android SDK (API 33)

### Steps

```bash
# Clone
git clone https://github.com/YOUR_USERNAME/NotiGateway.git
cd NotiGateway

# แก้ไข Config.java ก่อน build
# app/src/main/java/com/notigateway/app/Config.java

# Build
./gradlew assembleRelease

# Sign (ใส่ keystore ของคุณ)
apksigner sign \
  --ks my-release-key.keystore \
  --out app-release-signed.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

---

## Setup บนมือถือ

1. ติดตั้ง APK
2. เปิดแอป → กด **เปิดสิทธิ์ Notification Access** → เปิดสิทธิ์ให้ NotiGateway
3. ตั้งค่า **แอปธนาคาร** ที่ต้องการ monitor
4. ตั้งค่า **4 หลักท้ายบัญชี** ที่ต้องการรับ
5. กด **บันทึก**

---

## Supported Banks

| แอป | Package Name |
|-----|-------------|
| K PLUS | `com.kasikornbank.k-mobile.banking` |
| K PLUS (เก่า) | `com.kasikorn.retail.mbanking.wap` |
| SCB Easy | `com.scb.phone` |
| TrueWallet | `com.truemoney.android.wallet` |
| BBL | `com.bbl.mobilebanking` |
| KTB Next | `com.ktb.next` |
| Krungsri | `com.krungsriasset.bam` |
| TTB | `com.ttb.touchpoint` |

---

## Project Structure

```
NotiGateway/
├── app/src/main/java/com/notigateway/app/
│   ├── Config.java              ← ตั้งค่าทั้งหมดที่นี่
│   ├── MainActivity.java        ← UI หน้าหลัก
│   ├── NotificationService.java ← ดัก & ส่ง notification
│   ├── ApiClient.java           ← HTTP POST
│   └── Prefs.java               ← SharedPreferences
├── app/src/main/AndroidManifest.xml
└── app/build.gradle
```

---

## License

MIT
