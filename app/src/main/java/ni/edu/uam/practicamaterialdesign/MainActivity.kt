package ni.edu.uam.practicamaterialdesign

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ni.edu.uam.practicamaterialdesign.ui.theme.PracticaMaterialDesignTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            App()
        }
    }
}

@Composable
fun App() {
    var darkMode by remember { mutableStateOf(false) }

    PracticaMaterialDesignTheme(darkTheme = darkMode) {
        MainScreen(
            darkMode = darkMode,
            onToggleTheme = { darkMode = !darkMode }
        )
    }
}

// ---------------------- MODELO ----------------------

data class Task(
    val title: String,
    var description: String = "",
    var status: TaskStatus
)

enum class TaskStatus(val displayName: String) {
    EN_ESPERA("En Espera"),
    EN_PROCESO("En Proceso"),
    FINALIZADO("Finalizado")
}

// ---------------------- MAIN SCREEN ----------------------

@Composable
fun MainScreen(
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentScreen by remember { mutableStateOf("list") }
    val tasks = remember { mutableStateListOf<Task>() }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    when (currentScreen) {
        "list" -> TaskScreen(
            tasks = tasks,
            onAddClick = { currentScreen = "add" },
            onEdit = { task -> editingTask = task; currentScreen = "edit" },
            onDelete = { tasks.remove(it) },
            darkMode = darkMode,
            onToggleTheme = onToggleTheme
        )

        "add" -> AddTaskScreen(
            onTaskAdded = { task ->
                tasks.add(task)
                currentScreen = "list"
            },
            onBack = { currentScreen = "list" }
        )

        "edit" -> EditTaskScreen(
            task = editingTask!!,
            onTaskUpdated = { updated ->
                val index = tasks.indexOf(editingTask)
                if (index >= 0) tasks[index] = updated
                currentScreen = "list"
                editingTask = null
            },
            onBack = { currentScreen = "list"; editingTask = null }
        )
    }
}

// ---------------------- TASK SCREEN ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    tasks: MutableList<Task>,
    onAddClick: () -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit,
    darkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    var filter by remember { mutableStateOf(TaskStatus.EN_ESPERA) }

    val filteredTasks = tasks.filter { it.status == filter }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestor de Tareas Creativo") },
                actions = {
                    IconButton(onClick = {
                        val sampleTasks = listOf(
                            "Comprar leche y pan",
                            "Hacer ejercicio por 30 minutos",
                            "Estudiar Kotlin y Jetpack Compose",
                            "Llamar a un amigo",
                            "Limpiar el escritorio",
                            "Leer un capítulo de un libro",
                            "Preparar la cena",
                            "Organizar el armario",
                            "Aprender una nueva receta",
                            "Mediar por 10 minutos"
                        )
                        val randomTitle = sampleTasks.random()
                        tasks.add(Task(randomTitle, "Tarea generada aleatoriamente", TaskStatus.EN_ESPERA))
                    }) {
                        Icon(Icons.Default.Shuffle, contentDescription = "Agregar tarea aleatoria")
                    }
                    IconButton(onClick = onToggleTheme) {
                        Icon(
                            imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Cambiar tema"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
        ) {

            // -------- FILTROS TIPO TABS --------
            Row(horizontalArrangement = Arrangement.SpaceEvenly) {
                TaskStatus.entries.forEach { status ->
                    FilterChip(
                        selected = filter == status,
                        onClick = { filter = status },
                        label = { Text(status.displayName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // -------- MENSAJE DINÁMICO --------
            Text(
                text = when {
                    filteredTasks.isEmpty() -> "No hay tareas aquí 👀"
                    filteredTasks.size == 1 -> "1 tarea encontrada"
                    else -> "${filteredTasks.size} tareas encontradas"
                },
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            // -------- LISTA --------
            LazyColumn {
                items(filteredTasks) { task ->
                    TaskCard(
                        task = task,
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            }
        }
    }
}

// ---------------------- ADD TASK SCREEN ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    onTaskAdded: (Task) -> Unit,
    onBack: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(TaskStatus.EN_ESPERA) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Tarea") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .animateContentSize()
        ) {

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Título de la tarea") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción de la tarea") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Estado:", style = MaterialTheme.typography.titleMedium)

            TaskStatus.entries.forEach {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(
                        selected = status == it,
                        onClick = { status = it }
                    )
                    Text(it.displayName)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onTaskAdded(Task(text, description, status))
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}

// ---------------------- EDIT TASK SCREEN ----------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    task: Task,
    onTaskUpdated: (Task) -> Unit,
    onBack: () -> Unit
) {
    var text by remember { mutableStateOf(task.title) }
    var description by remember { mutableStateOf(task.description) }
    var status by remember { mutableStateOf(task.status) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Tarea") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .animateContentSize()
        ) {

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Título de la tarea") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción de la tarea") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Estado:", style = MaterialTheme.typography.titleMedium)

            TaskStatus.entries.forEach {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    RadioButton(
                        selected = status == it,
                        onClick = { status = it }
                    )
                    Text(it.displayName)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onTaskUpdated(Task(text, description, status))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Actualizar")
            }
        }
    }
}

// ---------------------- TASK CARD ----------------------

@Composable
fun TaskCard(task: Task, onEdit: (Task) -> Unit, onDelete: (Task) -> Unit) {

    val color = when (task.status) {
        TaskStatus.EN_ESPERA -> MaterialTheme.colorScheme.errorContainer
        TaskStatus.EN_PROCESO -> MaterialTheme.colorScheme.secondaryContainer
        TaskStatus.FINALIZADO -> MaterialTheme.colorScheme.primaryContainer
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(
                    imageVector = when (task.status) {
                        TaskStatus.EN_ESPERA -> Icons.Default.Schedule
                        TaskStatus.EN_PROCESO -> Icons.Default.PlayArrow
                        TaskStatus.FINALIZADO -> Icons.Default.Check
                    },
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Estado: ${task.status.displayName}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // -------- CAMBIO DE ESTADO --------
            Row {
                IconButton(onClick = {
                    task.status = when (task.status) {
                        TaskStatus.EN_ESPERA -> TaskStatus.EN_PROCESO
                        TaskStatus.EN_PROCESO -> TaskStatus.FINALIZADO
                        TaskStatus.FINALIZADO -> TaskStatus.EN_ESPERA
                    }
                }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Cambiar estado")
                }

                Spacer(modifier = Modifier.weight(1f))

                // -------- EDITAR --------
                IconButton(onClick = { onEdit(task) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar tarea")
                }

                // -------- ELIMINAR --------
                IconButton(onClick = { onDelete(task) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar tarea")
                }
            }
        }
    }
}