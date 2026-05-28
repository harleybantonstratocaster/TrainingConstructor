package com.jim.trainingconstructor

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jim.trainingconstructor.data.LocalUserStore
import com.jim.trainingconstructor.ui.TrainingConstructorTheme
import com.jim.trainingconstructor.ui.AppScreen
import com.jim.trainingconstructor.ui.AppTab
import com.jim.trainingconstructor.ui.ExerciseElement

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TrainingConstructorTheme {
                ProfileScreen(userName = intent.displayName(this))
            }
        }
    }
}

@Composable
private fun ProfileScreen(userName: String) {
    AppScreen(
        selectedTab = AppTab.Profile,
        userName = userName,
        title = "Profile",
    ) { padding ->
        ProfileContent(padding = padding, userName = userName)
    }
}

@Composable
private fun ProfileContent(padding: PaddingValues, userName: String) {
    val context = LocalContext.current
    val store = remember { LocalUserStore(context) }
    val latestTitle = store.latestWorkoutTitle()
    val latestDetails = store.latestWorkoutDetails()
    val latestExercises = store.latestWorkoutExercises()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Logged in as", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(userName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Saved workout", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                if (latestTitle.isBlank()) {
                    Text(
                        "No workout saved yet.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    )
                } else {
                    Text(latestTitle, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        latestDetails.substringBefore("\nExercises:"),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (latestExercises.isEmpty()) {
                        Text(
                            latestDetails,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        )
                    } else {
                        latestExercises.forEach { exercise ->
                            Spacer(modifier = Modifier.height(8.dp))
                            ExerciseElement(
                                name = exercise.name,
                                summary = exercise.summary,
                                imageUrl = exercise.imageUrl,
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                store.clear()
                context.startActivity(Intent(context, LoginActivity::class.java))
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Logout")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
