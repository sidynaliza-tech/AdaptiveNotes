package com.example.adaptivenotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// 6.1. Модель даних для нотаток
data class Note(
    val id: Int,
    val title: String,
    val text: String
)

// Тестові дані (можна редагувати тексти за бажанням)
val sampleNotes = listOf(
    Note(1, "Перша нотатка", "Це приклад нотатки для перевірки адаптивного UI."),
    Note(2, "Завдання на тиждень", "Купити продукти, закрити дедлайни, здати лабораторну.")
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Визначаємо розмір екрана (Брейкпоїнти)
                    val windowSize = calculateWindowSizeClass(this)
                    AdaptiveNotesApp(windowSize.widthSizeClass)
                }
            }
        }
    }
}

// 5. Визначаємо, який макет показати: Телефон чи Планшет
@Composable
fun AdaptiveNotesApp(widthSizeClass: WindowWidthSizeClass) {
    when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> NotesPhoneLayout()
        else -> NotesTabletLayout() // Medium та Expanded (екран >= 600dp)
    }
}

// 7. Макет для телефону (Один екран: або список, або деталі)
@Composable
fun NotesPhoneLayout() {
    var selectedNote by remember { mutableStateOf<Note?>(null) }

    if (selectedNote == null) {
        NotesList(
            notes = sampleNotes,
            onClick = { selectedNote = it }
        )
    } else {
        NoteDetails(
            note = selectedNote!!,
            showBackButton = true, // На телефоні кнопка "Назад" обов'язкова
            onBack = { selectedNote = null }
        )
    }
}

// 8. Макет для планшета (Дві колонки поруч: Список + Деталі)
@Composable
fun NotesTabletLayout() {
    var selectedNote by remember { mutableStateOf(sampleNotes.first()) }

    Row(Modifier.fillMaxSize()) {
        NotesList(
            notes = sampleNotes,
            onClick = { selectedNote = it },
            modifier = Modifier.weight(1f)
        )
        // На планшеті кнопка "Назад" не потрібна, бо список завжди зліва
        NoteDetails(
            note = selectedNote,
            showBackButton = false,
            onBack = {},
            modifier = Modifier.weight(2f)
        )
    }
}

// 9. Компонент Списку нотаток (з покращенням доступності для TalkBack)
@Composable
fun NotesList(
    notes: List<Note>,
    onClick: (Note) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier.fillMaxSize().padding(8.dp)) {
        items(notes) { note ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable(
                        onClickLabel = stringResource(R.string.details) // Озвучка дії для доступності
                    ) { onClick(note) }
                    .semantics {
                        // Опис елемента для екранних дикторів
                        contentDescription = "Note: ${note.title}"
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant // Високий контраст
                )
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note.text,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// 10. Компонент відображення тексту нотатки
@Composable
fun NoteDetails(
    note: Note,
    showBackButton: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (showBackButton) {
            Button(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize() // Гарантує touch-мішень від 48dp
            ) {
                Text(stringResource(R.string.back))
            }
            Spacer(Modifier.height(16.dp))
        }

        Text(
            text = note.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = note.text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// 12. Адаптивні Previews для Android Studio (Вкладка Split / Design)
@Preview(name = "Phone (Compact)", widthDp = 360, heightDp = 640, showBackground = true)
@Composable
fun PhonePreview() {
    MaterialTheme {
        AdaptiveNotesApp(WindowWidthSizeClass.Compact)
    }
}

@Preview(name = "Tablet (Expanded)", widthDp = 1280, heightDp = 800, showBackground = true)
@Composable
fun TabletPreview() {
    MaterialTheme {
        AdaptiveNotesApp(WindowWidthSizeClass.Expanded)
    }
}