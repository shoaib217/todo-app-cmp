package features.todo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.*
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.rememberDismissState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import core.models.Todo
import core.models.User
import core.services.NotificationService
import core.services.TodoApiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun TodoScreen(
    user: User,
    todoApiService: TodoApiService,
    onNavigateToSettings: () -> Unit
) {
    var todos by remember { mutableStateOf<List<Todo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddSheet by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var completedCount by remember { mutableStateOf(core.utils.KeyValueStorage.getInt("completed_count", 0)) }

    val coroutineScope = rememberCoroutineScope()

    suspend fun loadTodos() {
        try {
            todos = todoApiService.fetchTodos(user.id)
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to load todos"
        } finally {
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(user.id) {
        // Request notification permission on app start
        NotificationService.requestPermission()
        loadTodos()
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = "Add Task") },
                text = { Text("Add Task") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF5B86E5), Color(0xFF36D1DC)),
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                        ),
                        shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                    )
                    .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 24.dp)
            ) {
                Column {
                    // Top row: title + settings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TaskSphere",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.8.sp
                        )
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    // Greeting
                    Icon(
                        Icons.Filled.Checklist,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Hello, ${user.firstName} 👋",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        "Ready to conquer your day?",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    // Search bar
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicSearchField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = "Search tasks..."
                            )
                        }
                    }
                }
            }

            // Task List
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    errorMessage != null -> {
                        Text(
                            text = "Error: $errorMessage",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center).padding(16.dp)
                        )
                    }
                    else -> {
                        val filteredTodos = todos.filter { it.title.contains(searchQuery, ignoreCase = true) }

                        if (filteredTodos.isEmpty()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Outlined.TaskAlt,
                                    contentDescription = null,
                                    tint = Color(0xFFCBCBCB),
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    if (searchQuery.isEmpty()) "No tasks yet!" else "No matching tasks!",
                                    fontSize = 20.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                items(filteredTodos, key = { it.id }) { todo ->
                                    val dismissState = rememberDismissState(
                                        confirmStateChange = { dismissValue ->
                                            when (dismissValue) {
                                                DismissValue.DismissedToStart -> {
                                                    // Swipe left → Delete
                                                    coroutineScope.launch {
                                                        try {
                                                            todoApiService.deleteTodo(todo.id)
                                                            todos = todos.filter { it.id != todo.id }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                    true
                                                }
                                                DismissValue.DismissedToEnd -> {
                                                    // Swipe right → Toggle complete
                                                    coroutineScope.launch {
                                                        try {
                                                            val updated = todoApiService.updateTodo(
                                                                todo.id,
                                                                todo.copy(completed = !todo.completed)
                                                            )
                                                            todos = todos.map { if (it.id == updated.id) updated else it }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                    false // don't actually dismiss
                                                }
                                                else -> false
                                            }
                                        }
                                    )

                                    SwipeToDismiss(
                                        state = dismissState,
                                        directions = setOf(
                                            DismissDirection.EndToStart,
                                            DismissDirection.StartToEnd
                                        ),
                                        background = {
                                            val direction = dismissState.dismissDirection ?: return@SwipeToDismiss
                                            val isLeft = direction == DismissDirection.EndToStart
                                            val isRight = direction == DismissDirection.StartToEnd
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(vertical = 6.dp)
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(
                                                        if (isLeft) Color(0xFFE53935)
                                                        else Color(0xFF43A047)
                                                    )
                                                    .padding(horizontal = 24.dp),
                                                contentAlignment = if (isLeft) Alignment.CenterEnd else Alignment.CenterStart
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    if (isLeft) {
                                                        Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text("Delete", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    } else {
                                                        Icon(
                                                            if (todo.completed) Icons.Outlined.Replay else Icons.Outlined.CheckCircle,
                                                            contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(if (todo.completed) "Mark Undone" else "Complete", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                            }
                                        },
                                        dismissContent = {
                                            TodoItemCard(
                                                todo = todo,
                                                onToggle = {
                                                    coroutineScope.launch {
                                                        try {
                                                            val nowCompleted = !todo.completed
                                                            val updated = todoApiService.updateTodo(
                                                                todo.id,
                                                                todo.copy(completed = nowCompleted)
                                                            )
                                                            todos = todos.map { if (it.id == updated.id) updated else it }
                                                            // Track completions for rating dialog trigger
                                                            if (nowCompleted) {
                                                                // Cancel notification since task is done
                                                                NotificationService.cancelReminder(todo.id)
                                                                completedCount++
                                                                core.utils.KeyValueStorage.setInt("completed_count", completedCount)
                                                                if (completedCount == 3) {
                                                                    showRatingDialog = true
                                                                }
                                                            } else {
                                                                // Re-schedule notification if due date exists
                                                                if (todo.dueDate != null) {
                                                                    NotificationService.scheduleReminder(todo.id, todo.title, todo.dueDate!!)
                                                                }
                                                            }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                },
                                                onDelete = {
                                                    coroutineScope.launch {
                                                        try {
                                                            NotificationService.cancelReminder(todo.id)
                                                            todoApiService.deleteTodo(todo.id)
                                                            todos = todos.filter { it.id != todo.id }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                },
                                                onPriorityChanged = { newPriority ->
                                                    coroutineScope.launch {
                                                        try {
                                                            val updated = todoApiService.updateTodo(
                                                                todo.id,
                                                                todo.copy(priority = newPriority)
                                                            )
                                                            todos = todos.map { if (it.id == updated.id) updated else it }
                                                        } catch (e: Exception) {
                                                            e.printStackTrace()
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Todo Bottom Sheet
    if (showAddSheet) {
        AddTodoBottomSheet(
            onDismissRequest = { showAddSheet = false },
            onAddTodo = { title, priority, dueDate ->
                coroutineScope.launch {
                    try {
                        val newTodo = todoApiService.createTodo(
                            Todo(
                                id = 0,
                                userId = user.id,
                                title = title,
                                completed = false,
                                priority = priority,
                                dueDate = dueDate
                            )
                        )
                        todos = todos + newTodo
                        // Schedule notification if due date was set
                        if (dueDate != null && newTodo.id != 0) {
                            NotificationService.scheduleReminder(newTodo.id, newTodo.title, dueDate)
                        }
                        showAddSheet = false
                    } catch (e: Exception) {
                        println("Create todo error: ${e.message}")
                        e.printStackTrace()
                    }
                }
            }
        )
    }

    // Rating Dialog — shown after user completes 3 tasks
    if (showRatingDialog) {
        RatingDialog(onDismiss = { showRatingDialog = false })
    }
}

/**
 * Simple search text field composable — replaces BasicTextField dependency
 */
@Composable
fun BasicSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth()) {
        if (value.isEmpty()) {
            Text(placeholder, color = Color.Gray, fontSize = 14.sp)
        }
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    }
}


/**
 * A rich TodoCard matching Flutter design:
 * - Left-side priority colored border
 * - Checkbox for toggle
 * - Strikethrough text on completion
 * - Priority badge with popup menu to change priority
 * - Due date badge
 * - Trailing 3-dot menu for Edit/Delete
 */
@Composable
fun TodoItemCard(
    todo: Todo,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onPriorityChanged: (Int) -> Unit
) {
    val priorityColor = when (todo.priority) {
        2 -> Color(0xFFE53935)
        1 -> Color(0xFFFFB300)
        else -> Color(0xFF1E88E5)
    }
    val priorityBgColor = when (todo.priority) {
        2 -> Color(0xFFFFEBEE)
        1 -> Color(0xFFFFF8E1)
        else -> Color(0xFFE3F2FD)
    }
    val priorityTextColor = when (todo.priority) {
        2 -> Color(0xFFC62828)
        1 -> Color(0xFFB7791F)
        else -> Color(0xFF1565C0)
    }
    val priorityLabel = when (todo.priority) {
        2 -> "High"
        1 -> "Medium"
        else -> "Low"
    }
    val textColor = if (todo.completed) Color.Gray else MaterialTheme.colorScheme.onSurface

    var showPriorityMenu by remember { mutableStateOf(false) }
    var showActionsMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.padding(bottom = 12.dp)) {
        Card(
            elevation = CardDefaults.cardElevation(defaultElevation = if (todo.completed) 1.dp else 3.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Left Priority Color Strip
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(
                            if (todo.completed) Color(0xFFBDBDBD) else priorityColor,
                            shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp)
                        )
                        .defaultMinSize(minHeight = 80.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 8.dp, top = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Checkbox
                    Checkbox(
                        checked = todo.completed,
                        onCheckedChange = { onToggle() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF43A047),
                            checkmarkColor = Color.White
                        ),
                        modifier = Modifier.size(24.dp).padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    // Content
                    Column(modifier = Modifier.weight(1f)) {
                        // Title with strikethrough on completion
                        Text(
                            text = todo.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textColor,
                            style = TextStyle(
                                textDecoration = if (todo.completed) TextDecoration.LineThrough else TextDecoration.None,
                                color = textColor
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Badges row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Priority badge with popup
                            Box {
                                Surface(
                                    onClick = { showPriorityMenu = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = priorityBgColor.copy(alpha = 0.8f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Outlined.Flag,
                                            contentDescription = null,
                                            tint = priorityTextColor.copy(alpha = 0.9f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(priorityLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = priorityTextColor)
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = priorityTextColor.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
                                    }
                                }
                                DropdownMenu(
                                    expanded = showPriorityMenu,
                                    onDismissRequest = { showPriorityMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("🔴 High Priority") },
                                        onClick = { onPriorityChanged(2); showPriorityMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("🟡 Medium Priority") },
                                        onClick = { onPriorityChanged(1); showPriorityMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("🔵 Low Priority") },
                                        onClick = { onPriorityChanged(0); showPriorityMenu = false }
                                    )
                                }
                            }

                            // Due date badge (if present)
                            if (todo.dueDate != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF5F5F5)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = Color(0xFF616161),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            todo.dueDate!!.take(16).replace("T", " "),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF616161)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3-dot menu
                    Box {
                        IconButton(onClick = { showActionsMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Actions", modifier = Modifier.size(20.dp))
                        }
                        DropdownMenu(
                            expanded = showActionsMenu,
                            onDismissRequest = { showActionsMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Row {
                                        Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFFE53935))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Delete Task", color = Color(0xFFE53935))
                                    }
                                },
                                onClick = { showActionsMenu = false; onDelete() }
                            )
                        }
                    }
                }
            }
        }
    }
}

