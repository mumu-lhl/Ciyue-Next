# CiyueNext Codebase Guidelines

This document outlines the essential commands and coding conventions for the CiyueNext project. Adhering to these guidelines will ensure consistency and reliability in our codebase.

## Build, Lint, and Test Commands

- **Test Change**: `./gradlew hotRunJvm`
- **Build project:** `./gradlew build`
- **Run Android app:** `./gradlew :composeApp:installDebug` and run on an Android device
- **Run desktop app:** `./gradlew :composeApp:run`
- **Run tests:** `./gradlew check`
- **Run a single test:** `./gradlew :composeApp:test --tests "org.eu.mumulhl.ciyue.next.ComposeAppCommonTest.yourTestName"`
- **Lint:** `./gradled lint`

## Code Style and Conventions

- **Language:** Kotlin
- **Framework:** Compose Multiplatform
- **Architecture:** Follows the standard Kotlin Multiplatform project structure, separating code into `commonMain`, `androidMain`, `iosMain`, and `jvmMain` source sets. Business logic should be in `commonMain` whenever possible.
- **Naming Conventions:** Use standard Kotlin naming conventions (e.g., camelCase for functions and variables, PascalCase for classes).
- **Error Handling:** Use Kotlin's standard error handling mechanisms, such as `try-catch` blocks and the `Result` class. Avoid silencing errors; instead, log them or display a user-friendly message.
- **Dependency Management:** All dependencies are managed in the `gradle/libs.versions.toml` file. Do not add dependencies directly to `build.gradle.kts` files.
- **Formatting:** Adhere to the default Kotlin code style. Use the IDE's auto-formatting feature to maintain consistency.
- **Static analysis:** This project uses Android Lint to analyze and identify potential bugs in the code.

*Note: There are no specific rules for imports, but it's important to keep them organized and remove any that are not being used.*
