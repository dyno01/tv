# Lumora 0.2 — native Android TV + mobile

Two native Kotlin applications (no WebView), shared addon and secure remote code. This is a feature-oriented development candidate, not a certified production release. Android compilation and real-device testing are still required.

## Codemagic
1. Extract this archive. Put the contents of `LumoraV02` at the root of a private Git repository, including `codemagic.yaml`.
2. Connect the repo in Codemagic. Select the `Lumora TV + Mobile debug APKs` YAML workflow and start a build. No signing secrets needed for debug testing.
3. It installs Android SDK 35, downloads Gradle 8.9 and builds both APKs. The artifact paths are `tv/build/outputs/apk/debug/tv-debug.apk` and `mobile/build/outputs/apk/debug/mobile-debug.apk`.
4. Install each on its intended device. Android 7.0+ (API 24), JDK 17, AGP 8.7.3, Kotlin 2.0.21, Media3 1.5.1. Debug APKs are not Play Store releases.

## Start using
- TV: Addons > Install addon; supply a legitimate HTTPS manifest URL. Use the catalog shortcuts and their pin buttons / long press to pin. Catalogs are sorted pinned-first. Home rows show content from installed catalogs (no fake film or channel lineup). Browse Movies, Series, Live TV. Focus moves the spotlight; select an item to see details and sources. Long press a poster toggles the local library. Series episode selection depends on addon metadata.
- Mobile: Browse > Install addon. Browse/pin catalogs, choose a title and a source, then choose phone or paired TV. Addons and libraries are stored locally on each device, not automatically synced.
- Pair: both devices on the same trusted network. In the TV app open Pair and enter its IP and case-sensitive 128-bit pairing key on the phone. The key is regenerated when TV app starts. This is a custom encrypted local connection, not audited TLS or Google Cast. Do not expose port 8765 to the internet.
- Remote: D-pad, touchpad, hold-to-point gyro (if available), recenter, home, back, keyboard, search, playback, volume and Live TV shortcut. Keyboard can type into Lumora's focused in-page input and submit it. System-wide keyboard and pointer are NOT implemented. The TV app must be open; phone may be closed after playback starts.
- Volume: choose tap and hold increments in mobile Settings, and enable fine player gain to set 1% steps within Lumora. Android system volume is quantized by hardware. State is polled every two seconds; target values are not confirmation of hardware gain.
- Playback: authorized HTTPS HLS, DASH and direct streams, compatible Media3 decoders; manual Widevine license URL. Structured addon streams can provide `drm` with `scheme` (`widevine`/`clearkey`), `licenseUrl`, `headers`; stream `headers` or `behaviorHints.proxyHeaders.request` and `mimeType` supported. No license bypass, no bundled subscriptions, no torrent/magnet support. Provider login flows and arbitrary nonstandard extensions are not automatically supported.

## Stability and privacy
Two bounded queues, coalesced relative pointer movement, latest volume target, 33 ms send/dispatch cadence, at most two ordered commands per tick, phone-local haptics, gyro smoothing and sensor shutdown, local AES-GCM encrypted records with fresh session challenges and directional counters. Single paired socket, manual pairing; no cloud. Bounded artwork workers, 16 MB cache and bounded downloads. These are design measures, not measured latency or a guarantee against faulty firmware. No independent security review has been done.

## Checks run
- Kotlin PSI syntax parsing: zero errors across project sources and build scripts.
- Standalone JVM check of SecureWire (Android Base64 replaced by an equivalent JVM test shim): bidirectional messages, wrong key, replay, tampering, 1,000 ordered messages passed. Re-run `bash checks/check-wire.sh` with Kotlin CLI + JDK.
- No Android SDK available in authoring environment; Gradle dependency resolution, Android type checking, APK generation and actual UI screenshots are unverified.

## Known remaining gaps
System-wide Android TV remote, power/input control, native OS-wide keyboard, QR/automatic discovery, automatic reconnect, shared library/addon sync, EPG and channel-number mapping, full continue-watching persistence, custom provider auth, adaptive load benchmarks, Cast Connect, and real device DRM tests are not complete. No claims of JioTV or Crown TV compatibility without real manifest/authorized streams. UI is implemented in native views and designed toward the supplied reference; exact appearance and focus behavior need real-device validation. Use the checklist below before calling it production quality.

## Device acceptance checklist
- Both APKs build/install and launch; verify 720p and 1080p TVs, 5-way focus navigation and scrolling.
- Install real compatible addon, pin/unpin provider, search exact channel, open film/series and select authorized stream; verify failures display gracefully.
- Pair phone; wrong key fails; test both devices on same LAN; lock phone and confirm TV continues.
- Test keyboard editing/submission, D-pad, touchpad and gyro with 100 fast taps and repeated volume holds; confirm no backlog after release.
- Test volume at min/max and fine gain. Disconnect Wi-Fi, confirm remote signals disconnect without stopping TV playback.
- Test authorized Widevine and ClearKey streams on device; check license failures, audio tracks and video decoding.
