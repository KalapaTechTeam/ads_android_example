# Kalapa Ads SDK for Android — partner sample

Run banner and native ads, inspect SDK events, and open a mini-app with **Kalapa Ads SDK 0.2.0** from Maven Central. The sample embeds the SDK views in Compose. XML hosts can use the same views directly.

## Get started

You need JDK 17 or newer, Android SDK 36, and an Android device running API 24 or newer. For a demo on a physical phone, install the optimized release build. Use the debug build for Android Studio debugging or to provision a UAT key.

```bash
./gradlew :app:installRelease
```

| Try it | What to expect |
| --- | --- |
| **Feed** → choose a banner or native scenario → **Reload** | Bundled responses load without partner credentials or the ads API. Banner content and mini-app pages still need network access. |
| Tap an ad, close the mini-app, then open **SDK events** | Inspect the events reported to the host. A feed tap follows the ad’s target URL. |
| **Settings** → open the mini-app or schedule a notification | Both open the fixed MoneyIQ UAT page. On Android 13+, allow notifications and tap the notification after five seconds. A direct open has no ad `CLICK`. |

**Live** uses the production ads backend with unsigned clicks on a fresh install. If a UAT provisioning file exists, Live uses the UAT ads backend. An invalid file leaves signing off and keeps Live on UAT.

## Add the SDK to your app

With `mavenCentral()` in your repositories, add these two dependencies to the app module.

```kotlin
implementation(platform("vn.kalapa:ads-bom:0.2.0"))
implementation("vn.kalapa:ads-ui-view")
```

Follow the host integration from startup to the first ad.

| Step | Sample code |
| --- | --- |
| Create the presenter once in `Application.onCreate()` | [SampleApplication](app/src/main/kotlin/vn/kalapa/ads/sample/SampleApplication.kt) |
| Build `AdsSdkConfig`, start the session | [AdsSessionStarter](app/src/main/kotlin/vn/kalapa/ads/sample/ads/AdsSessionStarter.kt) |
| Create a controller with your ad unit ID, set its placement and load it | [FeedSlots](app/src/main/kotlin/vn/kalapa/ads/sample/ads/FeedSlots.kt) · [AdsViewModel](app/src/main/kotlin/vn/kalapa/ads/sample/ads/AdsViewModel.kt) |
| Bind the ready controller with `setController()` on `BannerAdView` or `NativeAdView` | [FeedScreen](app/src/main/kotlin/vn/kalapa/ads/sample/ui/feed/FeedScreen.kt) |
| Dispose controllers and close the session when their owner is cleared | [AdsViewModel](app/src/main/kotlin/vn/kalapa/ads/sample/ads/AdsViewModel.kt) |

For a notification, [the host](app/src/main/kotlin/vn/kalapa/ads/sample/notification/MiniAppNotifications.kt) starts its Activity. [SampleApp](app/src/main/kotlin/vn/kalapa/ads/sample/ui/SampleApp.kt) waits for a ready session and a resumed Activity before opening the UAT page.

## Optional UAT click signing

Obtain your UAT `source` and signing `key` from MoneyIQ through your partner contact. Create a local UTF-8 Java properties file outside the repository with these two properties. The `source` must contain 1–64 lowercase letters, digits, `_` or `-`. Follow Java properties escaping rules for the key. Never put real keys in Git, the APK, or logs.

Install the debug app with `./gradlew :app:installDebug`, then copy the file into its private `no_backup` directory. The app reads it on the next start.

```bash
adb shell 'run-as vn.kalapa.ads.sample sh -c "umask 077; mkdir -p no_backup && cat > no_backup/uat-attribution.tmp && mv no_backup/uat-attribution.tmp no_backup/uat-attribution.properties"' < /path/to/local-uat.properties
adb shell am force-stop vn.kalapa.ads.sample
```

Reopen **Settings** and check that UAT signing is on. To try a signed feed tap, choose **Product card** and tap its CTA. The default banner leads to FE CREDIT, which the SDK leaves unsigned. Enable **Live** to send ad events to the UAT ads backend.

To turn signing off, run `adb shell run-as vn.kalapa.ads.sample rm no_backup/uat-attribution.properties` and restart. See [SampleUat](app/src/main/kotlin/vn/kalapa/ads/sample/ads/SampleUat.kt) for provisioning and [AdsSessionStarter](app/src/main/kotlin/vn/kalapa/ads/sample/ads/AdsSessionStarter.kt) for backend selection.

Contact Kalapa for ad unit IDs and the full SDK integration documentation.
