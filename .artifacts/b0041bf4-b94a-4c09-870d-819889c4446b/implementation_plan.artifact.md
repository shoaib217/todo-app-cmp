# Implementation Plan - Fix Unresolved reference in TodoScreen.kt

The project is using Compose Multiplatform `1.5.11`, which includes Material 3 `1.1.2`. The `SwipeToDismissBox` API was introduced in Material 3 `1.2.0`. Therefore, `TodoScreen.kt` currently fails to compile because it uses the newer `SwipeToDismissBox` and `rememberSwipeToDismissBoxState` instead of the older `SwipeToDismiss` and `rememberDismissState`.

## User Review Required

> [!IMPORTANT]
> I am opting to downgrade the code to use `SwipeToDismiss` instead of upgrading the Compose Multiplatform version. Upgrading the Compose version (e.g., to 1.6.11) would be a larger change that might require updates to Kotlin, AGP, and other dependencies. Downgrading the code is the safest and most direct fix for the current build error.

## Proposed Changes

### Todo Component

#### [MODIFY] [TodoScreen.kt](file:///D:/Android%20projects/CMP/cmp_todo_app/shared/src/commonMain/kotlin/features/todo/TodoScreen.kt)

- Replace `rememberSwipeToDismissBoxState` with `rememberDismissState`.
- Replace `SwipeToDismissBoxValue` with `DismissValue`.
- Replace `SwipeToDismissBox` with `SwipeToDismiss`.
- Update parameter names: `backgroundContent` -> `background`, and move the main content into `dismissContent`.
- Update `enableDismissFromStartToEnd = false` to `directions = setOf(DismissDirection.EndToStart)`.

## Verification Plan

### Automated Tests
- Run `./gradlew :shared:compileDebugKotlinAndroid` to ensure the compilation error is resolved.

### Manual Verification
- None required as this is a fix for a compilation error.
