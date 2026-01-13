package com.example.cityevents.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.cityevents.data.EventRepository
import com.example.cityevents.model.Event
import kotlinx.coroutines.launch

@Composable
fun EventEditScreen(eventId: Int, repository: EventRepository, onSave: () -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    // Încărcăm datele de la serverul Node.js
    LaunchedEffect(eventId) {
        val event = repository.getEventById(eventId)
        title = event?.title ?: ""
        description = event?.description ?: ""
        isLoading = false
    }

    if (isLoading) {
        CircularProgressIndicator()
    } else {
        Column(modifier = Modifier.padding(16.dp)) {
            TextField(value = title, onValueChange = { title = it }, label = { Text("Titlu") })
            TextField(value = description, onValueChange = { description = it }, label = { Text("Descriere") })

            Button(onClick = {
                // Lansăm corutina pentru salvare
                scope.launch {
                    val success = repository.updateEvent(eventId, Event(eventId, title, "", description, ""))
                    if (success) onSave()
                }
            }) {
                Text("Salvează")
            }
        }
    }
}