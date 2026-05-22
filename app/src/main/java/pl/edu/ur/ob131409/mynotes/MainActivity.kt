package pl.edu.ur.ob131409.mynotes

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

import pl.edu.ur.ob131409.mynotes.data.ThemePreferences
import pl.edu.ur.ob131409.mynotes.ui.screens.HomeScreen
import pl.edu.ur.ob131409.mynotes.ui.screens.NoteEditorScreen
import pl.edu.ur.ob131409.mynotes.ui.screens.SettingsScreen
import pl.edu.ur.ob131409.mynotes.ui.theme.MyNotesTheme
import pl.edu.ur.ob131409.mynotes.ui.viewmodel.NotesViewModel
import pl.edu.ur.ob131409.mynotes.ui.viewmodel.NotesViewModelFactory

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            android.util.Log.d("MainActivity", "Notification permission granted")
        } else {
            android.util.Log.d("MainActivity", "Notification permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestPermissions()
        enableEdgeToEdge()

        val app = application as MyNotesApplication
        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            val isDarkTheme by themePreferences.isDarkTheme.collectAsState(initial = false)
            val scope = rememberCoroutineScope()

            // POPRAWKA: Usunięto _root_ide_package_...
            MyNotesTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()

                // POPRAWKA: Użycie prostej nazwy klasy NotesViewModel
                val viewModel: NotesViewModel = viewModel(
                    factory = NotesViewModelFactory(app.repository)
                )

                LaunchedEffect(Unit) {
                    intent?.getLongExtra("NOTE_ID", 0L)?.let { noteId ->
                        if (noteId != 0L) {
                            navController.navigate("editor/$noteId")
                        }
                    }
                }

                MyNotesNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { newTheme ->
                        scope.launch {
                            themePreferences.setDarkTheme(newTheme)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    private fun requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(
                android.Manifest.permission.POST_NOTIFICATIONS
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                try {
                    startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Failed to request exact alarm permission", e)
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val packageName = packageName
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager

            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                try {
                    // POPRAWKA: Tutaj automat zepsuł składnię Intent.
                    // Poprawna składnia to action = ... oraz data = ...
                    val intent = Intent().apply {
                        action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                        data = Uri.parse("package:$packageName")
                    }
                    startActivity(intent)
                    android.util.Log.d("MainActivity", "Requesting battery optimization exemption")
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Failed to request battery optimization", e)
                }
            } else {
                android.util.Log.d("MainActivity", "Battery optimization already disabled")
            }
        }
    }
}

@Composable
fun MyNotesNavHost(
    navController: NavHostController,
    viewModel: NotesViewModel, // POPRAWKA: Prosta nazwa
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable(route = "home") {
            // POPRAWKA: Usunięto _root_ide_package_...
            HomeScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate("editor/$noteId")
                },
                onAddNoteClick = {
                    navController.navigate("editor/new")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        composable(route = "editor/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")
            // POPRAWKA: Usunięto _root_ide_package_...
            NoteEditorScreen(
                noteId = if (noteId == "new") null else noteId?.toLongOrNull(),
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(route = "settings") {
            // POPRAWKA: Usunięto _root_ide_package_...
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onThemeChange = onThemeChange,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}