# Mixtape91

Mixtape91 é um fork do [Spotube](https://github.com/team-spotube/spotube) com a identidade visual e a agenda de concertos da banda.

## Agenda de concertos

Edita [concerts.json](concerts.json) na branch `master` do fork. O separador **Concertos** consulta o ficheiro quando é aberto, por isso uma alteração publicada no GitHub fica disponível sem uma nova versão da app. A lista inclui o próprio dia do concerto e é ordenada por data, usando a hora de Portugal continental.

Cada entrada tem uma data no formato `AAAA-MM-DD`, uma sala ou recinto e uma cidade. O campo `tickets` é opcional e aceita uma ligação HTTPS. Exemplo fictício:

```json
[
  {
    "date": "2027-05-22",
    "venue": "Sala de Exemplo",
    "city": "Lisboa",
    "tickets": "https://example.com/bilhetes"
  }
]
```

Usa `[]` quando não houver datas para anunciar.

## macOS e iPhone

As versões Apple só podem ser compiladas num Mac (limitação do Kotlin/Native e do GraalVM), por isso são geradas nos Macs do GitHub Actions pelo workflow [Mixtape91 Apple](.github/workflows/mixtape91-apple.yml). Para o iniciar, publica uma tag `apple-<versão>`:

```powershell
git tag apple-6.3.4
git push origin apple-6.3.4
```

Quando terminar, os ficheiros ficam em **Actions > Mixtape91 Apple > Artifacts**: `Mixtape91-ios`, `Mixtape91-macos-apple-silicon` e `Mixtape91-macos-intel`. Descomprime o zip para obter o IPA ou o DMG.

### Instalar no iPhone com o xtool

O [xtool](https://github.com/xtool-org/xtool) assina o IPA com o teu Apple ID e instala-o por USB, sem Mac nem Xcode.

1. Instala o WSL (`wsl --install`, reinicia o PC) e, no Ubuntu, `sudo apt-get install usbmuxd`.
2. Liga o iPhone ao WSL com o [usbipd](https://learn.microsoft.com/windows/wsl/connect-usb), desbloqueia-o e toca em **Confiar**.
3. No WSL, na pasta do projeto: `tools/install-iphone.sh caminho/para/Mixtape91-ios.ipa`. Na primeira vez, o xtool pede o Apple ID e o código de verificação. O próprio xtool recomenda um Apple ID secundário, porque este login usa APIs privadas da Apple.
4. No iPhone, ativa o **Modo de programador** (Definições > Privacidade e segurança) e confia no certificado em Definições > Geral > VPN e gestão de dispositivos.

Com um Apple ID gratuito a app deixa de abrir ao fim de 7 dias e tem de ser reinstalada. Com o Apple Developer Program dura um ano.

### Instalar no Mac

Abre o DMG e arrasta a Mixtape91 para Aplicações. Como não está notarizada pela Apple, o macOS bloqueia a primeira abertura: autoriza-a em Definições do Sistema > Privacidade e segurança > **Abrir mesmo assim**.

## Spotube


<div align="center">
  <img width="600" src="assets/branding/spotube_banner.png" alt="Spotube Logo">

A cross-platform extensible open-source music streaming platform.<br>
Bring your own music metadata/playlist/audio-source with plugins created by community or by
yourself. A small step towards the decentralized music streaming era!

<a href="https://spotube.org"><img alt="Visit the website" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/website_vector.svg"></a>
<a href="https://discord.gg/uJ94vxB6vg"><img alt="Discord Server" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg"></a>

<a href="https://patreon.com/krtirtho"><img alt="Support me on Patron" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/patreon-singular_vector.svg"></a>
<a href="https://www.buymeacoffee.com/krtirtho"><img alt="Buy me a Coffee" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/buymeacoffee-singular_vector.svg"></a>

[![HackerNews](https://hackerbadge.vercel.app/api?id=39066136&type=dark)](https://news.ycombinator.com/item?id=39066136)

<a href="https://opencollective.com/spotube"><img src="https://opencollective.com/spotube/donate/button.png?color=blue" alt="Donate to our Open Collective" height="45"></a>

---

![Spotube Desktop](assets/feature-graphics/readme-hero.png)
![Spotube Mobile](assets/feature-graphics/readme-mobile.png)

****</div>

## 🌃 Features

- 🧩 Plugin powered, supports any platform or custom music service through plugins.
- 🗺️ Community driven plugins for popular platforms or create your own.
- ⬇️ Freely downloadable tracks with tagged **metadata**.
- 🖥️ 📱 Cross-platform support.
- 🪶 Small size & less data usage.
- 🕒 Time synced lyrics regardless of the plugin support.
- ✋ No telemetry, diagnostics or user data collection.
- 🚀 Native performance.
- 📖 Open source/libre software.
- 🔉 Playback control is done locally, not on the server.

### ⬇️ Download

Download Spotube from the Official Website: https://spotube.org

### 🔄 Nightly Builds

Grab the latest nightly builds of
Spotube [from the Offical Website](https://spotube.org/downloads/nightly).

<details>
<summary>
<h3 style="display: inline;">🕳️ Building from source [Click to expand]</h3>
</summary>
<hr/>
<a href="https://github.com/team-spotube/spotube/actions"><img alt="GitHub Workflow Status" src="https://img.shields.io/github/actions/workflow/status/KRTirtho/spotube/spotube-release-binary.yml?+label=Build%20Status"></a>

Spotube is a Compose Multiplatform app.

### 1. Prerequisites

- **JDK 21** to run Gradle (the Gradle daemon JDK and GraalVM are provisioned automatically).
- **Rust** (`rustup` + `cargo`), for the `composeApp` library built
  through [Gobley](https://gobley.dev).
- **Android SDK**, only for Android builds.
- **[ComposeNativeWebview](https://github.com/kdroidFilter/ComposeNativeWebview)**, which isn't on
  Maven Central yet. Clone it at the commit pinned as `COMPOSE_WEBVIEW_COMMIT` in [
  `spotube-release-binary.yml`](.github/workflows/spotube-release-binary.yml) and run
  `./gradlew publishToMavenLocal` in it.
- **Linux only: build libraries.** The Rust audio engine links ALSA, so compiling on Linux needs
  the ALSA development headers and `pkg-config`:
  - Debian/Ubuntu: `sudo apt-get install libasound2-dev pkg-config`
  - Fedora: `sudo dnf install alsa-lib-devel pkgconf-pkg-config`
  - Arch / CachyOS / Manjaro: `sudo pacman -S alsa-lib pkgconf`
  - openSUSE: `sudo zypper install alsa-devel pkg-config`
- **Linux only: runtime libraries.** Needed to run the app, including `:composeApp:run` (audio
  decoding is handled in-process by the Rust engine, so VLC is not required):

  | Distro                   | Command                                                                                                         |
  | ------------------------ | --------------------------------------------------------------------------------------------------------------- |
  | Debian/Ubuntu            | `sudo apt-get install libwebkit2gtk-4.1-0 libgtk-3-0 libasound2 libgl1 libxtst6 libxi6 libxrender1`              |
  | Fedora                   | `sudo dnf install webkit2gtk4.1 gtk3 alsa-lib mesa-libGL libXtst libXi libXrender`                               |
  | Arch / CachyOS / Manjaro | `sudo pacman -S webkit2gtk-4.1 gtk3 alsa-lib libglvnd libxtst libxi libxrender`                                  |
  | openSUSE                 | `sudo zypper install libwebkit2gtk-4_1-0 libgtk-3-0 libasound2 Mesa-libGL1 libXtst6 libXi6 libXrender1`          |

  On Ubuntu 24.04+/Debian 13, `libgtk-3-0` and `libasound2` are `libgtk-3-0t64` and `libasound2t64`;
  apt resolves this itself.

### 2. Run in development

Desktop (JVM), fastest edit/run loop
```bash
./gradlew :composeApp:run
```

Android debug APK
```bash
./gradlew :composeApp:assembleStableDebug
```
> Use `./gradlew :composeApp:assembleNightlyDebug` for the nightly channel.

Development builds stay fast: the release-only optimizations below are skipped.

### 3. Build the desktop app

A native build takes **about 10 minutes**, uses **every CPU core** and peaks at **~15 GB of RAM**.
It only happens for the tasks below, never for `run`.

**Native toolchain** (Nucleus downloads GraalVM CE on the first build; set `GRAALVM_HOME` to use
your own):

| OS      | Requirements                                                                                                                                                                                                                                                    |
| ------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Linux   | `gcc`, `zlib` headers, `patchelf`; `rpm` for `.rpm`, `fuse` + `zstd` for `.AppImage`. <br/>Debian/Ubuntu: `sudo apt-get install build-essential zlib1g-dev patchelf rpm fuse zstd`. <br/>Fedora: `sudo dnf install gcc zlib-devel patchelf rpm-build fuse zstd` |
| macOS   | Xcode Command Line Tools (`xcode-select --install`)                                                                                                                                                                                                             |
| Windows | Visual Studio Build Tools with "Desktop development with C++" (use an "x64 Native Tools" prompt if `native-image` can't find MSVC)                                                                                                                              |

**Build and run the app folder:**

```bash
./gradlew :composeApp:createGraalvmNativeDistributable
```
> Output folder: composeApp/build/compose/binaries/main/graalvm-app/

Build and launch in one step
```bash
./gradlew :composeApp:runGraalvmNativeDistributable
```

Keep the `spotube` binary next to the libraries it was built with; it loads them from its own
folder.

**Installers** (each OS builds only its own):

| OS               | Command                                                                 |
| ---------------- | ----------------------------------------------------------------------- |
| Linux            | `./gradlew :composeApp:packageGraalvmDeb :composeApp:packageGraalvmRpm` |
| Linux (AppImage) | `./gradlew :composeApp:packageGraalvmAppImage -PappImage=true`          |
| Windows          | `./gradlew :composeApp:packageGraalvmExe` (or `packageGraalvmMsi`)      |
| macOS            | `./gradlew :composeApp:packageGraalvmDmg`                               |
> Output folder: `composeApp/build/compose/binaries/main/graalvm-<format>`

> [!Tip]
> Add `-Pnightly=true` for the nightly channel (separate icons and name).

<details>
<summary>How the Linux AppImage bundle works</summary>

- [`DownloadLinuxGtkBundleTask`](buildSrc/src/main/kotlin/org/spotube/gradle/DownloadLinuxGtkBundleTask.kt)
  downloads the Ubuntu 24.04 packages (GTK 3, WebKitGTK 4.1, glib-networking), keeps only what
  GTK/WebKit reach and relocates the libraries with `patchelf`. Needs `ar`, `tar`, `zstd`,
  `readelf`, `patchelf`.
- WebKitGTK has its helper-process path compiled in, so
  [`AppImageEnvironment`](composeApp/src/jvmMain/kotlin/org/spotube/spotube/core/appimage/AppImageEnvironment.kt)
  patches it to a relative path and moves to that directory at startup. It also sets
  `GIO_EXTRA_MODULES` and `WEBKIT_DISABLE_DMABUF_RENDERER=1` (the bundled WebKitGTK 2.44 never
  paints against a newer host Mesa).
- `main()` must call `GraalVmInitializer.initialize()` first: the environment setup reads
  `compose.application.resources.dir`.

</details>

### 4. Native build breaks, JVM works

A native image is a closed world: everything reached through reflection, JNI or JNA (Zipline,
NewPipe, ktor, datastore, the UniFFI bindings, ...) must be declared at build time. Nucleus generates most of it; the
rest lives in [`composeApp/graalvm/reachability-metadata.json`](composeApp/graalvm/reachability-metadata.json).

Symptoms: `ClassNotFoundException`, `NoSuchMethodException` or `MissingReflectionRegistrationError`
in the native binary, while `:composeApp:run` works.

1. `./gradlew :composeApp:runWithNativeAgent` starts the app on the JVM with GraalVM's tracing agent.
2. Use the broken feature, then **close the window normally**. Ctrl+C discards the recording.
3. Commit the updated JSON in `composeApp/graalvm/` and rebuild.

> [!Tip]
> `./gradlew :composeApp:runGraalvmNative` is a faster debug loop: a quick `-Ob` build that names the
> missing registration.

### 5. Production vs development builds

Production mode turns on automatically for `package*`, `create*`, `notarize*` and
`nativeImageCompile` tasks. Force it with `-Pproduction=true|false`.

| Area        | Development            | Production                                                                                                               |
| ----------- | ---------------------- | ------------------------------------------------------------------------------------------------------------------------ |
| Rust lib    | fast `debug` profile   | `release` with LTO and stripping (31 MB → 1.8 MB)                                                                        |
| Desktop app | hot-reloadable JVM app | size-optimized (`-Os`) GraalVM native image                                                                              |
| Native libs | all                    | host OS/CPU only; Skia loaded from `lib/`; on Linux ~10 KB `libjvm.so`/`libjava.so` shims instead of the JDK's 28 MB one |

Android picks the Rust profile from its build type.

### 6. Releases

Run [`spotube-release-binary.yml`](.github/workflows/spotube-release-binary.yml) manually
(`workflow_dispatch`) as `stable`, `beta` or `nightly`.

- **Beta:** the stable build as a draft, tagged `v<version>-beta.N`. Set `betaNumber` in
  `composeApp/build.gradle.kts` to N, and back to `null` for stable.
- **Desktop:** each platform (Linux x86_64 and aarch64, Windows, macOS Apple silicon and Intel) builds its installers on its
  own runner.
- **Android:** a signed APK.

</details>
<hr/>

## 📚 Resources

**Core stack**
- [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
- [Compose Hot Reload](https://github.com/JetBrains/compose-hot-reload)
- [Koin for KMP](https://insert-koin.io/docs/reference/koin-mp/kmp)
- [Ktor client](https://ktor.io/docs/client-create-multiplatform-application.html)
- [DataStore for KMP](https://developer.android.com/kotlin/multiplatform/datastore)

**Desktop and native**
- [Nucleus](https://github.com/kdroidFilter/Nucleus): desktop packaging and GraalVM integration
- [ComposeNativeWebview](https://github.com/kdroidFilter/ComposeNativeWebview)
- [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/) and its
  [reachability metadata](https://www.graalvm.org/latest/reference-manual/native-image/metadata/)
- [Gobley](https://gobley.dev): Rust in Kotlin Multiplatform
- Desktop audio engine in Rust: [cpal](https://github.com/RustAudio/cpal), [Symphonia](https://github.com/pdeljanov/Symphonia), [aac-decoder](https://github.com/StayBlue/aac-decoder), [UniFFI](https://mozilla.github.io/uniffi-rs/)

**Plugins**
- [Zipline](https://github.com/cashapp/zipline): runs the JS plugins

## 👥 The Spotube team

- [Kingkor Roy Tirtho](https://github.com/team-spotube) - The Founder, Maintainer and Lead Developer
- [Owen Connor](https://github.com/owencz1998) - The Cool Discord Moderator
- [Piotr Rogowski](https://github.com/karniv00l) - The MacOS Developer
- [Rusty Apple](https://github.com/RustyApple) - The Mysterious Unknown Guy

## 💼 License

Spotube is open source and licensed under the [AGPL-3.0-or-later](/LICENSE) License.

<div align="center"><h4>© Copyright Spotube 2026</h4></div>
