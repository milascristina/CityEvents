package com.example.cityevents.ui.theme

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cityevents.data.EventRepository
import com.example.cityevents.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    repository: EventRepository,
    onEventClick: (Int) -> Unit,
    onLogout: () -> Unit // Parametru nou pentru a rezolva eroarea din MainActivity
) {
    // Starea care va deține lista de evenimente de la server
    var events by remember { mutableStateOf(emptyList<Event>()) }
    var isLoading by remember { mutableStateOf(true) }

    // Apelăm asincron getEvents() de la serverul Node.js
    LaunchedEffect(Unit) {
        events = repository.getEvents()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("City Events") },
                actions = {
                    // Buton de Logout pentru gestionarea sesiunii JWT
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // Master Page: Lista de evenimente
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(events) { event ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable { onEventClick(event.id) } // Navigare către Detail/Edit
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = event.title, style = MaterialTheme.typography.titleLarge)
                            Text(text = event.date, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = event.description,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}