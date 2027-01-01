# Contributing to EXE2APK

Thanks for taking the time to contribute. This project deals with Android platform code and Windows application compatibility, so clear evidence and careful technical claims matter.

## Before opening a pull request

1. Check existing issues and pull requests for related work.
2. Keep changes focused. Separate refactoring from behaviour changes where practical.
3. Explain the problem being solved and the approach taken.
4. Include build or test results when available.
5. Update documentation when behaviour, requirements, or compatibility changes.

## Development setup

Use Android Studio, Android SDK Platform 35, and JDK 17. The project currently uses Gradle 8.9 and Android Gradle Plugin 8.7.3.

Run:

```bash
gradle assembleDebug
gradle testDebugUnitTest
```

## Compatibility reports

A useful compatibility report includes:

- Device model and Android version
- CPU architecture and ABI
- Application name and version
- Relevant runtime configuration
- Exact steps taken
- Expected and observed results
- Logs with personal information and secrets removed

Do not report an application as supported based only on successful file selection or packaging. A support claim requires a successful launch and meaningful application testing.

## Code standards

- Prefer small, readable changes over broad rewrites.
- Handle file access failures and missing metadata.
- Avoid logging file contents or sensitive paths.
- Keep UI state and platform operations understandable.
- Do not add runtime binaries without documenting their source, version, licence, and integrity checks.

## Pull requests

Use a descriptive title and explain what changed, why it changed, and how it was tested. Be direct about unfinished work and known limitations.
