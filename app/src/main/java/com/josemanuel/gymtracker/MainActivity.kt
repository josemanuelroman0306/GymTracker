package com.josemanuel.gymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.josemanuel.gymtracker.ui.navigation.GymTrackerNavGraph
import com.josemanuel.gymtracker.ui.theme.GymTrackerTheme
import androidx.compose.material3.Scaffold
import com.josemanuel.gymtracker.ui.components.BottomNavigationBar
import androidx.navigation.compose.currentBackStackEntryAsState
import com.josemanuel.gymtracker.ui.navigation.Routes

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GymTrackerTheme {

                val navController = rememberNavController()

                val navBackStackEntry = navController.currentBackStackEntryAsState()

                val currentRoute = navBackStackEntry.value?.destination?.route

                val showBottomBar = currentRoute in listOf(
                    Routes.HOME,
                    Routes.EXERCISES,
                    Routes.ROUTINES,
                    Routes.HISTORY,
                    Routes.PROGRESS
                )

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavigationBar(navController)
                        }
                    }
                ) { innerPadding ->

                    GymTrackerNavGraph(
                        navController = navController,
                        innerPadding = innerPadding
                    )
                }
            }
        }
    }



}

