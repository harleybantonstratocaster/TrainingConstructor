package com.jim.trainingconstructor.ui

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jim.trainingconstructor.ExerciseConstructorActivity
import com.jim.trainingconstructor.ExerciseLibraryActivity
import com.jim.trainingconstructor.ProfileActivity
import com.jim.trainingconstructor.data.IntentKeys

enum class AppTab(
    val label: String,
    val icon: ImageVector,
    val destination: Class<out Activity>,
) {
    Library("Library", Icons.Rounded.FitnessCenter, ExerciseLibraryActivity::class.java),
    Constructor("Constructor", Icons.Rounded.AddBox, ExerciseConstructorActivity::class.java),
    Profile("Profile", Icons.Rounded.Person, ProfileActivity::class.java),
}

@Composable
fun AppScreen(
    selectedTab: AppTab,
    userName: String,
    title: String,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Text(text = title, style = MaterialTheme.typography.headlineSmall)
                }
            }
        },
        bottomBar = {
            BottomBar(selectedTab = selectedTab, userName = userName)
        },
        containerColor = MaterialTheme.colorScheme.background,
        content = content,
    )
}

@Composable
private fun BottomBar(selectedTab: AppTab, userName: String) {
    val context = LocalContext.current
    NavigationBar {
        AppTab.entries.forEach { tab ->
            TabButton(
                selected = tab == selectedTab,
                text = tab.label,
                icon = tab.icon,
                onClick = {
                    val activity = context as? Activity
                    if (activity?.javaClass != tab.destination) {
                        context.startActivity(
                            Intent(context, tab.destination).putExtra(IntentKeys.USER_NAME, userName),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun RowScope.TabButton(
    selected: Boolean,
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(22.dp),
            )
        },
        label = { Text(text = text) },
    )
}

@Composable
fun SecondaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        colors =
            ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
    ) {
        Text(text = text)
    }
}
