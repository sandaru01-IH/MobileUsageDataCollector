<p align="center">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Min%20SDK-29-blue?style=for-the-badge" alt="Min SDK 29"/>
  <img src="https://img.shields.io/badge/Target%20SDK-34-blue?style=for-the-badge" alt="Target SDK 34"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge" alt="License"/>
</p>

<h1 align="center">📱 Mobile Usage Data Collector</h1>

<p align="center">
  <i>A native Android application for passive mobile usage and behavioral data collection — designed for academic and university research.</i>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-1.0-blue?style=flat-square" alt="Version"/>
  <img src="https://img.shields.io/badge/platform-Android%2010%2B-green?style=flat-square" alt="Platform"/>
  <img src="https://img.shields.io/badge/language-Kotlin-purple?style=flat-square" alt="Language"/>
  <img src="https://img.shields.io/badge/architecture-Service--Based-orange?style=flat-square" alt="Architecture"/>
  <img src="https://img.shields.io/badge/location-Fused%20Location%20API-red?style=flat-square" alt="Fused Location"/>
</p>

---

## ⚠️ Disclaimer — Educational & Research Use Only

> **This application is developed strictly for educational and academic research purposes.**
>
> - It **must not** be used for surveillance, tracking individuals without consent, or any malicious purpose.
> - Deploying this app for data collection **requires IRB (Institutional Review Board) approval** from your institution.
> - All participants **must provide informed, written consent** before any data is collected.
> - The developer assumes **no liability** for misuse of this software.
> - Always comply with **GDPR**, **CCPA**, and your institution's data protection policies.
>
> **If you are unsure whether your use case is ethical, do not use this application.**

---

## 🧠 What Does This App Do?

This app runs as a **foreground service** on Android devices and passively collects behavioral and mobile usage data at **1-minute intervals**. All data is stored **locally on the device** and can be exported as CSV or JSON for research analysis.

### 📊 Data Collected

| Data Type | Details | Method |
|---|---|---|
| 📍 **GPS Location** | Latitude & longitude via high-accuracy fused location | Google Fused Location API |
| 📱 **Foreground App** | Currently active app package name | UsageStatsManager |
| 🔋 **Battery Level** | Battery percentage and charging status | BatteryManager |
| 🌐 **Network Type** | WiFi, Mobile, Ethernet, or None | ConnectivityManager |
| 📶 **Signal Strength** | WiFi RSSI or cellular signal level | WifiManager / TelephonyManager |

### 📤 Export Capabilities

| Feature | Description |
|---|---|
| **CSV Export** | Timestamped CSV with all data columns — ready for pandas, R, Excel |
| **JSON Export** | Structured JSON array of all collected data points |
| **Export Location** | Files saved to `Downloads/ResearchDataCollector/` |
| **Clear Data** | One-tap data wipe from the app |

---

## 🏗️ Project Structure

```
app/src/main/java/com/research/datacollector/
├── MainActivity.kt              # UI — start/stop collection, export, permissions
├── DataCollectionService.kt     # Foreground service — periodic data collection
├── DataCollector.kt             # Sensor data retrieval (location, battery, network, apps)
├── DataModel.kt                 # CollectedData data class with CSV/JSON serialization
└── DataStorage.kt               # Local JSON persistence + CSV/JSON file export
```

### How It Works

```
┌──────────────┐     START      ┌──────────────────────┐
│ MainActivity │ ──────────────▶│ DataCollectionService │
│   (UI)       │◀── bind ──────│   (Foreground Svc)    │
└──────────────┘                └──────────┬───────────┘
                                           │ every 60s
                                           ▼
                                ┌──────────────────────┐
                                │   DataCollector       │
                                │  GPS · Apps · Battery │
                                │  Network · Signal     │
                                └──────────┬───────────┘
                                           │
                                           ▼
                                ┌──────────────────────┐
                                │   DataStorage         │
                                │  JSON persistence     │
                                │  CSV/JSON export      │
                                └──────────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites

| Requirement | Version |
|---|---|
| Android Studio | Hedgehog (2023.1) or later |
| Kotlin | 1.9.10+ |
| Gradle | 8.10.1+ |
| Min SDK | 29 (Android 10) |
| Target SDK | 34 (Android 14) |
| Physical Android device | Required (sensors won't work on emulator) |

### Installation

```bash
# 1. Clone the repository
git clone https://github.com/sandaru01-IH/MobileUsageDataCollector.git
cd MobileUsageDataCollector

# 2. Open in Android Studio
# File → Open → Select the project folder

# 3. Sync Gradle
# Android Studio will prompt you — click "Sync Now"

# 4. Connect your Android device (USB debugging enabled)

# 5. Run the app
# Click ▶ Run or use: ./gradlew installDebug
```

### Build APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# APK location: app/build/outputs/apk/
```

---

## 📋 Required Permissions

The app requests the following permissions (declared in `AndroidManifest.xml`):

| Permission | Purpose |
|---|---|
| `ACCESS_FINE_LOCATION` | High-accuracy GPS data |
| `ACCESS_COARSE_LOCATION` | Approximate location fallback |
| `ACCESS_BACKGROUND_LOCATION` | Location when app is in background |
| `PACKAGE_USAGE_STATS` | Detect foreground app (requires manual grant) |
| `ACCESS_NETWORK_STATE` | Network type detection |
| `ACCESS_WIFI_STATE` | WiFi signal strength |
| `READ_PHONE_STATE` | Cellular signal strength |
| `FOREGROUND_SERVICE` | Keep data collection alive |
| `FOREGROUND_SERVICE_LOCATION` | Location-type foreground service |
| `POST_NOTIFICATIONS` | Show collection notification (Android 13+) |
| `WAKE_LOCK` | Prevent CPU sleep during collection |

> **Note:** The `PACKAGE_USAGE_STATS` permission must be granted manually by the user in **Settings → Apps → Special Access → Usage Access**. The app provides a button to navigate directly to this setting.

---

## 📖 How to Use

### 1. Launch & Grant Permissions
Open the app. It will request location and notification permissions. Tap **"Usage Stats Settings"** to manually enable usage access.

### 2. Start Collection
Tap **"Start Collection"**. A persistent notification confirms the foreground service is running. Data is collected every **60 seconds**.

### 3. Monitor
The home screen shows:
- Collection status (running/stopped)
- Total data points collected
- Time range of collected data

### 4. Export Data
Tap **"Export CSV"** or **"Export JSON"**. Files are saved to:
```
/storage/emulated/0/Download/ResearchDataCollector/
```

### 5. Clear Data
Tap **"Clear Data"** to delete all collected data points from memory and internal storage.

---

## 📁 Export Data Format

### CSV Output
```csv
Timestamp,Latitude,Longitude,ForegroundApp,BatteryPercent,IsCharging,NetworkType,SignalStrength
2025-10-11 07:07:53,6.927079,79.861244,"com.whatsapp",85,false,WiFi,-42
2025-10-11 07:08:53,6.927081,79.861240,"com.instagram.android",84,false,Mobile,3
```

### JSON Output
```json
[
  {
    "timestamp": "2025-10-11 07:07:53",
    "latitude": 6.927079,
    "longitude": 79.861244,
    "foregroundApp": "com.whatsapp",
    "batteryPercent": 85,
    "isCharging": false,
    "networkType": "WiFi",
    "signalStrength": -42
  }
]
```

---

## 🔧 Troubleshooting

| Issue | Solution |
|---|---|
| **"Service not connected"** | Restart the app, ensure all permissions are granted |
| **Location shows 0.0, 0.0** | Check GPS is enabled, grant location permission, go outdoors |
| **"unknown" app names** | Enable Usage Stats: Settings → Apps → Special Access → Usage Access |
| **App stops collecting** | Disable battery optimization: Settings → Apps → Battery → Unrestricted |
| **Export fails** | Check storage permissions and available disk space |

---

## ⚖️ Ethical Guidelines

| Requirement | Description |
|---|---|
| 🏛️ **IRB Approval** | Obtain Institutional Review Board approval before any deployment |
| 📝 **Informed Consent** | Clearly explain what data is collected and how it will be used |
| 🔒 **Data Minimization** | Only collect data necessary for your specific research question |
| 🚪 **Right to Withdraw** | Participants can stop collection and clear their data at any time |
| 📋 **Transparency** | Provide a clear, written privacy policy and data handling procedure |
| 🌍 **Compliance** | Follow GDPR, CCPA, and your institution's data protection policies |
| 🗑️ **Data Disposal** | Securely delete all raw data after the research period ends |

---

## 🔧 Key Dependencies

| Library | Purpose |
|---|---|
| `androidx.core:core-ktx` | Kotlin extensions for Android |
| `com.google.android.material` | Material Design UI components |
| `androidx.lifecycle:lifecycle-service` | Lifecycle-aware service |
| `com.google.code.gson:gson` | JSON serialization/deserialization |
| `androidx.work:work-runtime-ktx` | Background work scheduling |
| `com.google.android.gms:play-services-location` | Fused Location Provider API |

---

## 👨‍💻 Developer

<table>
  <tr>
    <td align="center">
      <b>W. Sandaruwan Sankalpa</b><br/>
      <i>Software Developer & Researcher</i><br/><br/>
      <a href="https://github.com/sandaru01-IH">
        <img src="https://img.shields.io/badge/GitHub-sandaru01--IH-181717?style=for-the-badge&logo=github" alt="GitHub"/>
      </a>
    </td>
  </tr>
</table>

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

## 🌟 Star This Repo

If you find this project useful for your research, please consider giving it a ⭐ on GitHub!

---

<p align="center">
  <img src="https://img.shields.io/badge/Built%20with-Kotlin-7F52FF?style=for-the-badge&logo=kotlin" alt="Built with Kotlin"/>
  <img src="https://img.shields.io/badge/Purpose-Research%20%26%20Education-red?style=for-the-badge" alt="Research & Education"/>
  <img src="https://img.shields.io/badge/Data-Stored%20Locally-green?style=for-the-badge" alt="Local Storage"/>
</p>

<p align="center">
  <b>🎓 This software is intended exclusively for educational and academic research purposes.</b><br/>
  <i>Please use responsibly and ethically.</i>
</p>
