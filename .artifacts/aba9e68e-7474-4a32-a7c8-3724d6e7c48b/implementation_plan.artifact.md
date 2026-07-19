# Fix Unresolved Reference: h4

The build error `Unresolved reference: h4` occurs because the project is using Material 3 (`androidx.compose.material3`), but the code is attempting to use Material 2 typography names (`h4`) and color properties (`colors`).

## Proposed Changes

### [Component: Auth Features]

#### [MODIFY] [LoginScreen.kt](file:///D:/Android projects/CMP/cmp_todo_app/shared/src/commonMain/kotlin/features/auth/LoginScreen.kt)
- Update `MaterialTheme.typography.h4` to `MaterialTheme.typography.headlineMedium`.
- Update `MaterialTheme.colors.error` to `MaterialTheme.colorScheme.error`.
- Update `MaterialTheme.colors.onPrimary` to `MaterialTheme.colorScheme.onPrimary`.

#### [MODIFY] [SignupScreen.kt](file:///D:/Android projects/CMP/cmp_todo_app/shared/src/commonMain/kotlin/features/auth/SignupScreen.kt)
- Update `MaterialTheme.typography.h4` to `MaterialTheme.typography.headlineMedium`.
- Update `MaterialTheme.colors.error` to `MaterialTheme.colorScheme.error`.
- Update `MaterialTheme.colors.onPrimary` to `MaterialTheme.colorScheme.onPrimary`.

## Verification Plan

### Automated Tests
- Run `./gradlew :shared:compileDebugKotlinAndroid` to verify that the compilation error is resolved.
