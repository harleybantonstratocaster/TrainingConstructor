package com.jim.trainingconstructor

import android.os.Bundle
import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jim.trainingconstructor.data.IntentKeys
import com.jim.trainingconstructor.data.LocalUserStore
import com.jim.trainingconstructor.data.SavedExercise
import com.jim.trainingconstructor.ui.TrainingConstructorTheme
import com.jim.trainingconstructor.ui.AppScreen
import com.jim.trainingconstructor.ui.AppTab
import com.jim.trainingconstructor.ui.ExerciseElement

class ExerciseConstructorActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TrainingConstructorTheme {
                ExerciseConstructorScreen(
                    userName = intent.displayName(this),
                    selectedExerciseId = intent.getStringExtra(IntentKeys.EXERCISE_ID).orEmpty(),
                    selectedExerciseName = intent.getStringExtra(IntentKeys.EXERCISE_NAME).orEmpty(),
                    selectedExerciseSummary = intent.getStringExtra(IntentKeys.EXERCISE_SUMMARY).orEmpty(),
                    selectedExerciseImageUrl = intent.getStringExtra(IntentKeys.EXERCISE_IMAGE_URL).orEmpty(),
                )
            }
        }
    }
}

@Composable
private fun ExerciseConstructorScreen(
    userName: String,
    selectedExerciseId: String,
    selectedExerciseName: String,
    selectedExerciseSummary: String,
    selectedExerciseImageUrl: String,
) {
    AppScreen(
        selectedTab = AppTab.Constructor,
        userName = userName,
        title = "Exercise constructor",
    ) { padding ->
        ConstructorForm(
            padding = padding,
            userName = userName,
            selectedExerciseId = selectedExerciseId,
            selectedExerciseName = selectedExerciseName,
            selectedExerciseSummary = selectedExerciseSummary,
            selectedExerciseImageUrl = selectedExerciseImageUrl,
        )
    }
}

@Composable
private fun ConstructorForm(
    padding: PaddingValues,
    userName: String,
    selectedExerciseId: String,
    selectedExerciseName: String,
    selectedExerciseSummary: String,
    selectedExerciseImageUrl: String,
) {
    val context = LocalContext.current
    val store = remember { LocalUserStore(context) }
    var title by remember { mutableStateOf(store.latestWorkoutTitle().ifBlank { "Basic workout" }) }
    var rounds by remember { mutableStateOf("3") }
    var notes by remember { mutableStateOf("Keep the form simple and add exercises from the library.") }
    var selectedExercises by remember { mutableStateOf(store.draftExercises()) }

    LaunchedEffect(selectedExerciseId, selectedExerciseName) {
        if (selectedExerciseId.isNotBlank() && selectedExerciseName.isNotBlank()) {
            store.addDraftExercise(
                SavedExercise(
                    id = selectedExerciseId,
                    name = selectedExerciseName,
                    summary = selectedExerciseSummary,
                    imageUrl = selectedExerciseImageUrl.takeIf { it.isNotBlank() },
                ),
            )
            selectedExercises = store.draftExercises()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SelectedExercisesCard(
            exercises = selectedExercises,
            onAddMore = {
                context.startActivity(
                    Intent(context, ExerciseLibraryActivity::class.java)
                        .putExtra(IntentKeys.USER_NAME, userName),
                )
            },
            onRemove = { id ->
                store.removeDraftExercise(id)
                selectedExercises = store.draftExercises()
            },
            onClear = {
                store.clearDraftExercises()
                selectedExercises = emptyList()
            },
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Workout title") },
            singleLine = true,
        )
        OutlinedTextField(
            value = rounds,
            onValueChange = { rounds = it.filter(Char::isDigit).take(2) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Rounds") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            label = { Text("Exercise notes") },
            minLines = 4,
        )
        Button(
            onClick = {
                val savedTitle = title.ifBlank { "Basic workout" }
                val exerciseText =
                    selectedExercises
                        .ifEmpty {
                            listOf(SavedExercise("custom", "Custom exercise", "Added manually", null))
                        }
                        .joinToString(separator = "\n") { exercise -> "- ${exercise.name}: ${exercise.summary}" }
                val details = "Rounds: ${rounds.ifBlank { "1" }}\nExercises:\n$exerciseText\nNotes: ${notes.ifBlank { "No notes" }}"
                store.saveWorkout(savedTitle, details, selectedExercises)
                Toast.makeText(context, "Workout saved on the phone", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Save workout")
        }
    }
}

@Composable
private fun SelectedExercisesCard(
    exercises: List<SavedExercise>,
    onAddMore: () -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Training exercises (${exercises.size})",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                OutlinedButton(onClick = onAddMore) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add")
                }
            }
            if (exercises.isEmpty()) {
                Text(
                    text = "No exercises selected yet.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                )
            } else {
                exercises.forEach { exercise ->
                    SelectedExerciseRow(
                        exercise = exercise,
                        onRemove = { onRemove(exercise.id) },
                    )
                }
                OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear exercises")
                }
            }
        }
    }
}

@Composable
private fun SelectedExerciseRow(
    exercise: SavedExercise,
    onRemove: () -> Unit,
) {
    ExerciseElement(
        name = exercise.name,
        summary = exercise.summary,
        imageUrl = exercise.imageUrl,
    ) {
        Spacer(modifier = Modifier.width(12.dp))
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Remove exercise",
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
}
