# PockyVPS build toolchain (local VM)

Installed and verified on 2026-12-24:

- OpenJDK 17.0.21 (`java` on PATH)
- Android SDK at `~/android-sdk`
  - cmdline-tools (latest)
  - platform-tools (adb 1.0.41)
  - platforms;android-35
  - build-tools;35.0.0 (aapt2 2.19)
  - SDK licenses accepted in `~/android-sdk/licenses/`
- Gradle 8.11.1 at `~/gradle` (symlink to `~/gradle-8.11.1`)

Notes:

- `sdkmanager` cannot use this VM's authenticated egress proxy, so SDK
  components were downloaded directly from `dl.google.com` with curl and
  unpacked into the standard SDK layout. Use the same approach for future
  SDK components.
- Gradle proxy settings live in `~/.gradle/gradle.properties` (mode 600)
  so dependency downloads work through the proxy.
- Build environment for every Gradle run:

```bash
export ANDROID_HOME=~/android-sdk
export PATH=~/gradle/bin:$ANDROID_HOME/platform-tools:$PATH
```

## Build environment findings (2026-12-24)

- Gradle must be run with `GRADLE_USER_HOME=~/.gradle` (Java's user home is
  `/root`, not the workspace home) and
  `GRADLE_OPTS="-Djava.net.preferIPv4Stack=true"` so the Gradle client can
  reach its daemon on 127.0.0.1.
- Java processes currently cannot open TCP connections in this VM (the
  runtime intercepts them), so Gradle cannot download the Android Gradle
  Plugin, Kotlin, or Compose dependencies yet, and `sdkmanager` cannot
  reach Google either. curl and Python can, which is how the SDK was
  installed. `tools/local_proxy.py` is a prepared forwarding proxy for
  when Java networking is allowed.
- Project scaffold is in place (Kotlin + Compose, Material 3, foreground
  service with Detailed/Minimal/Hidden notification modes, workspace
  folder layout, process-per-script Python runtime layer), but the first
  APK build is blocked on Java network access.
