package com.jim.trainingconstructor

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jim.trainingconstructor.data.Exercise
import com.jim.trainingconstructor.data.IntentKeys
import com.jim.trainingconstructor.data.LocalUserStore
import com.jim.trainingconstructor.data.SavedExercise
import com.jim.trainingconstructor.data.SupabaseExerciseRepository
import com.jim.trainingconstructor.ui.TrainingConstructorTheme
import com.jim.trainingconstructor.ui.AppScreen
import com.jim.trainingconstructor.ui.AppTab
import com.jim.trainingconstructor.ui.ExerciseElement

class ExerciseLibraryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TrainingConstructorTheme {
                ExerciseLibraryScreen(initialUserName = intent.displayName(this))
            }
        }
    }
}

@Composable
private fun ExerciseLibraryScreen(initialUserName: String) {
    var state by remember { mutableStateOf<ExerciseLoadState>(ExerciseLoadState.Loading) }
    var loadAttempt by remember { mutableStateOf(0) }
    val repository = remember { SupabaseExerciseRepository() }

    LaunchedEffect(loadAttempt) {
        state =
            runCatching { repository.fetchExercises() }
                .fold(
                    onSuccess = { ExerciseLoadState.Ready(it) },
                    onFailure = { ExerciseLoadState.Error(it.message ?: "Could not load exercises.") },
                )
    }

    AppScreen(
        selectedTab = AppTab.Library,
        userName = initialUserName,
        title = "Exercise library",
    ) { padding ->
        when (val current = state) {
            ExerciseLoadState.Loading -> LoadingContent(padding)
            is ExerciseLoadState.Error -> ErrorContent(
                padding = padding,
                message = current.message,
                onRetry = {
                    state = ExerciseLoadState.Loading
                    loadAttempt += 1
                },
            )
            is ExerciseLoadState.Ready -> ExerciseList(
                padding = padding,
                userName = initialUserName,
                exercises = current.exercises,
            )
        }
    }
}

@Composable
private fun ExerciseList(
    padding: PaddingValues,
    userName: String,
    exercises: List<Exercise>,
) {
    val context = LocalContext.current
    val store = remember { LocalUserStore(context) }

    fun addExercise(exercise: Exercise) {
        store.addDraftExercise(exercise.toSavedExercise())
        Toast.makeText(context, "${exercise.name} added", Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(exercises, key = { it.id }) { exercise ->
            ExerciseRow(
                exercise = exercise,
                onClick = {
                    addExercise(exercise)
                    context.startActivity(
                        Intent(context, ExerciseConstructorActivity::class.java)
                            .putExtra(IntentKeys.USER_NAME, userName)
                            .putExtra(IntentKeys.EXERCISE_ID, exercise.id)
                            .putExtra(IntentKeys.EXERCISE_NAME, exercise.name)
                            .putExtra(IntentKeys.EXERCISE_SUMMARY, exercise.summary)
                            .putExtra(IntentKeys.EXERCISE_IMAGE_URL, exercise.previewImageUrl.orEmpty()),
                    )
                },
                onAdd = { addExercise(exercise) },
            )
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: Exercise,
    onClick: () -> Unit,
    onAdd: () -> Unit,
) {
    ExerciseElement(
        name = exercise.name,
        summary = exercise.summary.ifBlank { exercise.category },
        imageUrl = exercise.previewImageUrl,
        onClick = onClick,
    ) {
        Spacer(modifier = Modifier.width(12.dp))
        IconButton(onClick = onAdd) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Add exercise",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun LoadingContent(padding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(12.dp))
        Text("Loading exercises")
    }
}

@Composable
private fun ErrorContent(
    padding: PaddingValues,
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

private sealed interface ExerciseLoadState {
    data object Loading : ExerciseLoadState
    data class Ready(val exercises: List<Exercise>) : ExerciseLoadState
    data class Error(val message: String) : ExerciseLoadState
}

fun Intent.displayName(activity: ComponentActivity): String {
    val fromIntent = getStringExtra(IntentKeys.USER_NAME).orEmpty()
    if (fromIntent.isNotBlank()) return fromIntent
    return LocalUserStore(activity).userName().ifBlank { "Student" }
}

private fun Exercise.toSavedExercise(): SavedExercise =
    SavedExercise(
        id = id,
        name = name,
        summary = summary.ifBlank { category },
        imageUrl = previewImageUrl,
    )
