# Windows runtime integration

EXE2APK now builds the upstream Winlator Android compatibility app in CI and includes an EXE hand-off in its own interface.

## Upstream runtime

- Project: https://github.com/brunodev85/winlator
- Pinned commit: `21fb449e9792825dfbaa220c307c0da7f18d074d`
- The source is included as a recursive Git submodule.
- The upstream Android app build completed successfully in GitHub Actions.

## Current EXE2APK hand-off

The EXE2APK interface can:
1. Select a Windows `.exe` file.
2. Analyze its PE header and architecture.
3. Copy the selected EXE into the shared `Downloads/EXE2APK` folder.
4. Launch the Winlator app if it is installed.

The user then opens a compatible Winlator container and selects the copied file. This is a working file hand-off, not a one-tap launch or APK conversion.

## Important integration boundary

At this stage, Winlator is built as a separate Android application with package ID `com.winlator`. Its native runtime is **not yet embedded inside the EXE2APK package**. The user must install Winlator separately. A single-package EXE2APK build requires porting/forking the upstream app module and native build graph, then adapting its container lifecycle and UI; simply adding the upstream app as a Gradle dependency cannot merge two Android application packages.

## Compatibility

Winlator uses Wine and Box86/Box64 to run supported Windows x86/x64 applications on Android. Compatibility depends on CPU architecture, graphics drivers, Windows APIs and application requirements. Roblox Studio is not guaranteed to run.

## Licensing

Winlator and its bundled components have their own licenses and notices. Preserve upstream copyright notices and comply with each component's license before distributing a combined APK.
