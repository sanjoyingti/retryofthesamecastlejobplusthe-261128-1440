package com.aibuilt.retryofthesamecastlejobplusthe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aibuilt.retryofthesamecastlejobplusthe.data.JobsRepository
import com.aibuilt.retryofthesamecastlejobplusthe.ui.DetailScreen
import com.aibuilt.retryofthesamecastlejobplusthe.ui.EditorScreen
import com.aibuilt.retryofthesamecastlejobplusthe.ui.HomeScreen
import com.aibuilt.retryofthesamecastlejobplusthe.ui.RetryScreen
import com.aibuilt.retryofthesamecastlejobplusthe.ui.theme.CastleJobsTheme
import com.aibuilt.retryofthesamecastlejobplusthe.viewmodel.JobsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            CastleJobsTheme {
                val context = LocalContext.current
                val repository = remember { JobsRepository(context.applicationContext) }
                val jobsViewModel: JobsViewModel = viewModel(
                    factory = JobsViewModel.factory(repository)
                )
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            viewModel = jobsViewModel,
                            onAddJob = { navController.navigate("editor") },
                            onOpenJob = { id -> navController.navigate("detail/$id") }
                        )
                    }
                    composable(
                        route = "editor?jobId={jobId}",
                        arguments = listOf(
                            navArgument("jobId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { entry ->
                        EditorScreen(
                            viewModel = jobsViewModel,
                            jobId = entry.arguments?.getString("jobId"),
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        route = "detail/{jobId}",
                        arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                    ) { entry ->
                        DetailScreen(
                            viewModel = jobsViewModel,
                            jobId = entry.arguments?.getString("jobId").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onEdit = { id -> navController.navigate("editor?jobId=$id") },
                            onRetry = { id -> navController.navigate("retry/$id") }
                        )
                    }
                    composable(
                        route = "retry/{jobId}",
                        arguments = listOf(navArgument("jobId") { type = NavType.StringType })
                    ) { entry ->
                        RetryScreen(
                            viewModel = jobsViewModel,
                            jobId = entry.arguments?.getString("jobId").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onCreated = {
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    }
                }
            }
        }
    }
}
