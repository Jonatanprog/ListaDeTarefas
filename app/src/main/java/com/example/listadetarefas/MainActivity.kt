@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.listadetarefas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// --------------------
// MODEL
// --------------------
data class Tarefa(
    val titulo: String,
    val concluida: Boolean = false
)

// --------------------
// ACTIVITY
// --------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ListaTarefasApp()
        }
    }
}

// --------------------
// APP ROOT
// --------------------
@Composable
fun ListaTarefasApp() {
    val navController = rememberNavController()

    var listaDeTarefas by remember { mutableStateOf(listOf<Tarefa>()) }
    var textoNovaTarefa by remember { mutableStateOf("") }

    NavHost(
        navController = navController,
        startDestination = "lista"
    ) {

        composable("lista") {
            ListaPrincipalScreen(
                listaDeTarefas = listaDeTarefas,
                textoNovaTarefa = textoNovaTarefa,
                onTextoChange = { textoNovaTarefa = it },
                onAdicionarTarefa = {
                    if (textoNovaTarefa.isNotBlank()) {
                        listaDeTarefas = listaDeTarefas + Tarefa(textoNovaTarefa)
                        textoNovaTarefa = ""
                    }
                },
                onMarcarTarefa = { tarefa ->
                    listaDeTarefas = listaDeTarefas.map {
                        if (it == tarefa) it.copy(concluida = !it.concluida) else it
                    }
                },
                onExcluirTarefa = { tarefa ->
                    listaDeTarefas = listaDeTarefas - tarefa
                },
                onAbrirDetalhes = { tarefa ->
                    navController.navigate(
                        "detalhes/${tarefa.titulo}/${tarefa.concluida}"
                    )
                }
            )
        }

        composable(
            route = "detalhes/{titulo}/{concluida}",
            arguments = listOf(
                navArgument("titulo") { type = NavType.StringType },
                navArgument("concluida") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val titulo = backStackEntry.arguments?.getString("titulo") ?: ""
            val concluida = backStackEntry.arguments?.getBoolean("concluida") ?: false

            DetalhesTarefaScreen(
                titulo = titulo,
                concluida = concluida,
                onVoltar = { navController.popBackStack() }
            )
        }
    }
}

// --------------------
// TELA 1 – LISTA
// --------------------
@Composable
fun ListaPrincipalScreen(
    listaDeTarefas: List<Tarefa>,
    textoNovaTarefa: String,
    onTextoChange: (String) -> Unit,
    onAdicionarTarefa: () -> Unit,
    onMarcarTarefa: (Tarefa) -> Unit,
    onExcluirTarefa: (Tarefa) -> Unit,
    onAbrirDetalhes: (Tarefa) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Minhas Tarefas") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = textoNovaTarefa,
                    onValueChange = onTextoChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nova tarefa") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onAdicionarTarefa) {
                    Text("Adicionar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn {
                items(listaDeTarefas) { tarefa ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAbrirDetalhes(tarefa) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = tarefa.concluida,
                            onCheckedChange = { onMarcarTarefa(tarefa) }
                        )

                        Text(
                            text = tarefa.titulo,
                            modifier = Modifier.weight(1f),
                            style = if (tarefa.concluida)
                                TextStyle(textDecoration = TextDecoration.LineThrough)
                            else TextStyle()
                        )

                        IconButton(onClick = { onExcluirTarefa(tarefa) }) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Excluir"
                            )
                        }
                    }
                }
            }
        }
    }
}

// --------------------
// TELA 2 – DETALHES
// --------------------
@Composable
fun DetalhesTarefaScreen(
    titulo: String,
    concluida: Boolean,
    onVoltar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes da Tarefa") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Tarefa:", style = MaterialTheme.typography.titleMedium)
            Text(titulo, style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Status:", style = MaterialTheme.typography.titleMedium)
            Text(if (concluida) "Concluída" else "Pendente")
        }
    }
}
