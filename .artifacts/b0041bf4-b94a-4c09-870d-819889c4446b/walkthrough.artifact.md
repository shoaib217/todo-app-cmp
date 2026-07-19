# Walkthrough - Fixed Unresolved Reference in TodoScreen.kt

The compilation error `Unresolved reference: rememberSwipeToDismissBoxState` in `TodoScreen.kt` has been fixed.

## Changes Made

### Todo Component

#### [TodoScreen.kt](file:///D:/Android%20projects/CMP/cmp_todo_app/shared/src/commonMain/kotlin/features/todo/TodoScreen.kt)

The `SwipeToDismissBox` API was introduced in Material 3 1.2.0, but the project is currently using Compose Multiplatform 1.5.11 (which includes Material 3 1.1.2). I migrated the code to the compatible `SwipeToDismiss` API.

Key changes:
- Replaced `rememberSwipeToDismissBoxState` with `rememberDismissState`.
- Replaced `SwipeToDismissBoxValue.EndToStart` with `DismissValue.DismissedToStart`.
- Replaced `SwipeToDismissBox` with `SwipeToDismiss`.
- Adjusted parameters to match the older API (`background`, `directions`, and `dismissContent`).

```diff
-                                val dismissState = rememberSwipeToDismissBoxState(
-                                    confirmValueChange = { dismissValue ->
-                                        if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
+                                val dismissState = rememberDismissState(
+                                    confirmValueChange = { dismissValue ->
+                                        if (dismissValue == DismissValue.DismissedToStart) {

-                                SwipeToDismissBox(
-                                    state = dismissState,
-                                    backgroundContent = {
+                                SwipeToDismiss(
+                                    state = dismissState,
+                                    background = {

-                                    enableDismissFromStartToEnd = false
-                                ) {
+                                    directions = setOf(DismissDirection.EndToStart),
+                                    dismissContent = {
```

## Verification Results

### Automated Tests
- Ran `./gradlew :shared:compileDebugKotlinAndroid` and it completed successfully.
