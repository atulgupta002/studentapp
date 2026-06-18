package com.atul.studentapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.atul.studentapp.ui.theme.StudentappTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentappTheme {
                StudentappApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun StudentappApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.NEWS) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                AppDestinations.NEWS -> NewsScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.TIMELINES -> TimelinesScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.USA -> UsaScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.RESOURCES -> ResourcesScreen(modifier = Modifier.padding(innerPadding))
                AppDestinations.SETTINGS -> SettingsScreen(modifier = Modifier.padding(innerPadding))
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    NEWS("News", R.drawable.ic_news),
    TIMELINES("Timelines", R.drawable.ic_timeline),
    USA("USA", R.drawable.ic_usa),
    RESOURCES("Resources", R.drawable.ic_resources),
    SETTINGS("Settings", R.drawable.ic_settings),
}

