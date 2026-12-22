# Maya — Native Android AI Voice Companion (v1.0 Starter)

Built specifically for **OPPO K14 Plus** (Android 17 / ColorOS 17, 144Hz display, edge-to-edge safe insets).

## Included in v1.0
- **Custom 3D glossy App Icon** (`mipmap-*` densities included)
- **4 Single-Word Interactive 3D-Shaded Characters:** `Boo`, `Cloud`, `Mochi`, `Star`
  - Tap = **Wink** | Double-tap = **Silly tongue** | Long-press = **360° Spin** | Drag = **Spring physics**
- **144Hz Smooth UI:** Requests your phone's highest supported display refresh rate + hardware acceleration
- **Expressive Female Voices:** `Aoede`, `Kore`, `Leda`, `Zephyr` (Gemini Live API)
- **Full Voice & Text Self-Control:** Say or type `"switch to Mochi"`, `"open settings"`, `"open board"`, `"spin"`, `"wink"`, or `"use Kore"`
- **Teacher Board Tab:** Sample visual 7-layer OSI flowchart + Ask Doubt button
- **Privacy Shield:** Banking & UPI blacklist toggles (GPay, PhonePe, Paytm, YONO SBI, iMobile Pay, BHIM UPI)
- **GitHub Actions Auto-Builder:** `.github/workflows/build-apk.yml` automatically compiles `Maya-v1.0-APK` in the cloud on every push!

## How to Build Your APK (Phone Browser — Zero PC Needed)
1. Open [github.com](https://github.com) and create a new empty repository (e.g., `maya-android`).
2. Upload the contents of this folder to the repository (keeping the `.github/workflows/build-apk.yml` file).
3. Tap the **Actions** tab → open **Build Maya APK** → wait ~3 minutes.
4. Download **Maya-v1.0-APK**, unzip it, and install `app-debug.apk` on your OPPO K14 Plus.
5. Open **Maya → Settings**, paste your free **Google AI Studio API key**, and tap **Save API Key**.

## Next Steps Roadmap
- **v1.1:** Live CameraX vision, MediaProjection screen share, OCR to Notes/Clipboard, dynamic AI-generated Teacher Board flowcharts
- **v1.2:** Always-on `"Maya"` wake word, floating overlay bubble, Accessibility app control (WhatsApp, YouTube, Chrome, Scam Radar)
- **v1.3:** Google Docs, Sheets & Drive connectors
- **v2.0:** Offline fallback mode
