# Windows runtime foundation

EXE2APK is preparing to use the upstream Winlator Android compatibility environment as its local Windows-app runtime.

## Pinned upstream source

- Project: https://github.com/brunodev85/winlator
- Pinned commit: `21fb449e9792825dfbaa220c307c0da7f18d074d`
- The upstream project uses separate Git submodules for its Android app, Vortek and GLadio components. Clone this repository with recursive submodules when preparing a native runtime build.

## Integration status

This branch records the upstream runtime source as a Git submodule. It does **not** yet mean that the runtime is compiled into EXE2APK or that EXE files can already run. The next engineering work is to build the upstream Android app and native components reproducibly, then integrate the runtime lifecycle and file hand-off into the EXE2APK interface.

## Compatibility

Winlator targets Windows x86-64 applications on Android using Wine and Box86/Box64. Application compatibility depends on CPU, graphics drivers, Windows APIs and the application's own requirements. Roblox Studio is not guaranteed to run.

## Licensing

Winlator and its bundled components have their own licenses and notices. Preserve all upstream copyright notices and comply with each component's license before distributing a combined APK.
