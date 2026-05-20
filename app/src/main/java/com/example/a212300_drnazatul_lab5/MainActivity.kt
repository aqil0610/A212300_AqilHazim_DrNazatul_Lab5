package com.example.a212300_drnazatul_lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.a212300_drnazatul_lab5.screens.ApplicationScreen
import com.example.a212300_drnazatul_lab5.screens.JobDetailsScreen
import com.example.a212300_drnazatul_lab5.screens.JobSearchScreen
import com.example.a212300_drnazatul_lab5.screens.ProfileScreen
import com.example.a212300_drnazatul_lab5.screens.ConfirmationScreen
import com.example.a212300_drnazatul_lab5.data.WorkDatabase
import com.example.a212300_drnazatul_lab5.data.WorkRepository
import com.example.a212300_drnazatul_lab5.ui.theme.A212300_DrNazatul_lab5Theme

// Custom factory pattern logic ensuring direct construction parameters pass cleanly to the ViewModel instances
class WorkViewModelFactory(private val repository: WorkRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WorkViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class context exception encountered")
    }
}

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A212300_DrNazatul_lab5Theme {
                // Instantiating standard room dependency references locally
                val database = WorkDatabase.getDatabase(applicationContext)
                val repository = WorkRepository(database.workDao())
                val factory = WorkViewModelFactory(repository)

                val viewModel: WorkViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsState()

                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route ?: "Home"

                val screenTitle = when (currentRoute) {
                    "Details" -> "Job Details"
                    "Apply" -> "Application Form"
                    "Confirmation" -> "Confirmation"
                    "Profile" -> "My Profile"
                    else -> "WorkStreet"
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(screenTitle) },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            navigationIcon = {
                                if (navController.previousBackStackEntry != null && currentRoute != "Profile" && currentRoute != "Confirmation") {
                                    IconButton(onClick = { navController.navigateUp() }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                    }
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (currentRoute == "Home" || currentRoute == "Profile") {
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                NavigationBarItem(
                                    selected = currentRoute == "Home",
                                    onClick = {
                                        navController.navigate("Home") {
                                            popUpTo("Home") { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    label = { Text("Home") },
                                    icon = { Icon(Icons.Filled.Home, contentDescription = "Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "Profile",
                                    onClick = {
                                        navController.navigate("Profile") {
                                            popUpTo("Home") { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    },
                                    label = { Text("Profile") },
                                    icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "Home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("Home") {
                            JobSearchScreen(
                                uiState = uiState,
                                onSearchTextChanged = { viewModel.updateSearchText(it) },
                                onSearchClicked = { viewModel.performSearch() },
                                onJobSelected = { job ->
                                    viewModel.selectJob(job)
                                    navController.navigate("Details")
                                }
                            )
                        }
                        composable("Details") {
                            JobDetailsScreen(
                                job = uiState.selectedJob,
                                onApplyClicked = { navController.navigate("Apply") }
                            )
                        }
                        composable("Apply") {
                            ApplicationScreen(
                                job = uiState.selectedJob,
                                onSubmitClicked = { name, phone ->
                                    viewModel.submitApplication(name, phone)
                                    navController.navigate("Confirmation") {
                                        popUpTo("Apply") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("Confirmation") {
                            ConfirmationScreen(
                                job = uiState.selectedJob,
                                applicantName = uiState.lastApplicantName,
                                applicantPhone = uiState.lastApplicantPhone,
                                onBackToHomeClicked = {
                                    navController.popBackStack("Home", inclusive = false)
                                }
                            )
                        }
                        composable("Profile") {
                            ProfileScreen(
                                appliedJobs = uiState.appliedJobs,
                                onDeleteClicked = { appliedJob ->
                                    viewModel.removeApplication(appliedJob)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}