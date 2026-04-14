package ni.edu.uam.practica_material_design

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// 1. Estados con Nombres, Colores e Iconos (Usando iconos estándar)
enum class EstadoTarea(val nombre: String, val color: Color, val icono: ImageVector) {
    ESPERA("Pendiente", Color(0xFFEF5350), Icons.Default.Info),
    PROCESO("En proceso", Color(0xFFFFCA28), Icons.Default.Refresh),
    FINALIZADO("Finalizado", Color(0xFF66BB6A), Icons.Default.CheckCircle)
}

// 2. Modelo de Tarea con Descripción
data class Tarea(
    val id: Long = System.nanoTime(),
    val nombre: String,
    val descripcion: String,
    val estado: EstadoTarea = EstadoTarea.ESPERA
)

// Secciones de la App para la navegación
enum class Seccion(val titulo: String, val icono: ImageVector) {
    INICIO("Inicio", Icons.Default.Home),
    PENDIENTES("Pendientes", Icons.Default.List),
    PROCESO("En Proceso", Icons.Default.Build),
    FINALIZADAS("Finalizadas", Icons.Default.Done)
}

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = dynamicLightColorScheme(this) // Material You
            ) {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    var seccionActual by remember { mutableStateOf(Seccion.INICIO) }
    var listaTareas by remember { mutableStateOf(listOf<Tarea>()) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(seccionActual.titulo, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                Seccion.entries.forEach { seccion ->
                    NavigationBarItem(
                        selected = seccionActual == seccion,
                        onClick = { seccionActual = seccion },
                        label = { Text(seccion.titulo) },
                        icon = { Icon(seccion.icono, contentDescription = seccion.titulo) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (seccionActual) {
                Seccion.INICIO -> PantallaInicio(
                    onTareaAgregada = { nueva -> listaTareas = listaTareas + nueva },
                    totalTareas = listaTareas.size
                )
                Seccion.PENDIENTES -> PantallaLista(
                    titulo = "Tareas Pendientes",
                    tareas = listaTareas.filter { it.estado == EstadoTarea.ESPERA },
                    onEliminar = { id -> listaTareas = listaTareas.filter { it.id != id } },
                    onCambiarEstado = { id, estado ->
                        listaTareas = listaTareas.map { if (it.id == id) it.copy(estado = estado) else it }
                    }
                )
                Seccion.PROCESO -> PantallaLista(
                    titulo = "Tareas en Proceso",
                    tareas = listaTareas.filter { it.estado == EstadoTarea.PROCESO },
                    onEliminar = { id -> listaTareas = listaTareas.filter { it.id != id } },
                    onCambiarEstado = { id, estado ->
                        listaTareas = listaTareas.map { if (it.id == id) it.copy(estado = estado) else it }
                    }
                )
                Seccion.FINALIZADAS -> PantallaLista(
                    titulo = "Tareas Finalizadas",
                    tareas = listaTareas.filter { it.estado == EstadoTarea.FINALIZADO },
                    onEliminar = { id -> listaTareas = listaTareas.filter { it.id != id } },
                    onCambiarEstado = { id, estado ->
                        listaTareas = listaTareas.map { if (it.id == id) it.copy(estado = estado) else it }
                    }
                )
            }
        }
    }
}

@Composable
fun PantallaInicio(onTareaAgregada: (Tarea) -> Unit, totalTareas: Int) {
    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Total de tareas: $totalTareas",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Nueva Tarea", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(modifier = Modifier.height(16.dp))
        
        Button(
            onClick = {
                if (nombre.isNotBlank()) {
                    onTareaAgregada(Tarea(nombre = nombre, descripcion = descripcion))
                    nombre = ""
                    descripcion = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar")
        }
    }
}

@Composable
fun PantallaLista(
    titulo: String,
    tareas: List<Tarea>,
    onEliminar: (Long) -> Unit,
    onCambiarEstado: (Long, EstadoTarea) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (tareas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Text("No hay tareas aquí", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tareas, key = { it.id }) { tarea ->
                    ItemTareaDetallada(tarea, onEliminar, onCambiarEstado)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemTareaDetallada(
    tarea: Tarea,
    onEliminar: (Long) -> Unit,
    onCambiarEstado: (Long, EstadoTarea) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = tarea.estado.color.copy(alpha = 0.12f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(tarea.estado.icono, contentDescription = null, tint = tarea.estado.color)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = tarea.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onEliminar(tarea.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
            
            if (tarea.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tarea.descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Cambiar a:", style = MaterialTheme.typography.labelSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EstadoTarea.entries.forEach { estado ->
                    FilterChip(
                        selected = tarea.estado == estado,
                        onClick = { onCambiarEstado(tarea.id, estado) },
                        label = { Text(estado.nombre) },
                        leadingIcon = {
                            Icon(estado.icono, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = estado.color,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }
        }
    }
}
