package com.finalprojectgroupae.immunization.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.finalprojectgroupae.immunization.data.ChildProfile
import com.finalprojectgroupae.immunization.data.DemoRepository
import com.finalprojectgroupae.immunization.ui.screens.ChildDetailScreen
import com.finalprojectgroupae.immunization.ui.screens.DashboardScreen
import com.finalprojectgroupae.immunization.ui.screens.HomeScreen
import com.finalprojectgroupae.immunization.ui.screens.ReminderScreen
import com.finalprojectgroupae.immunization.ui.screens.ScheduleScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Detail : Screen("detail/{childId}") {
        const val KEY_CHILD_ID = "childId"
        fun routeFor(childId: String) = "detail/$childId"
    }

    data object Schedule : Screen("schedule")
    data object Reminders : Screen("reminders")
    data object Dashboard : Screen("dashboard")
}

@Composable
fun ImmunizationNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val children = DemoRepository.children
    val appointments = DemoRepository.appointments
    val reminders = DemoRepository.reminders

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                children = children,
                onChildSelected = { child ->
                    navController.navigate(Screen.Detail.routeFor(child.id))
                },
                onOpenSchedule = { navController.navigate(Screen.Schedule.route) },
                onOpenReminders = { navController.navigate(Screen.Reminders.route) },
                onOpenDashboard = { navController.navigate(Screen.Dashboard.route) }
            )
        }
        composable(Screen.Schedule.route) {
            ScheduleScreen(appointments = appointments) {
                navController.popBackStack()
            }
        }
        composable(Screen.Reminders.route) {
            ReminderScreen(reminders = reminders) {
                navController.popBackStack()
            }
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(children = children) {
                navController.popBackStack()
            }
        }
        composable(Screen.Detail.route) { entry ->
            val childId = entry.arguments?.getString(Screen.Detail.KEY_CHILD_ID)
            val child = children.find { it.id == childId } ?: children.first()
            ChildDetailScreen(
                child = child,
                onBack = { navController.popBackStack() },
                onViewSchedule = { navController.navigate(Screen.Schedule.route) }
            )
        }
    }
}

