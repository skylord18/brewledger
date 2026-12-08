package com.brewledger.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.brewledger.app.ui.detail.CoffeeDetailScreen
import com.brewledger.app.ui.experience.ExperienceScreen
import com.brewledger.app.ui.explorer.BrewExplorerScreen
import com.brewledger.app.ui.home.HomeScreen
import com.brewledger.app.ui.logger.BrewLoggerScreen
import com.brewledger.app.ui.insights.InsightsScreen
import com.brewledger.app.ui.recipes.RecipesLibraryScreen

object Routes {
    const val HOME = "home"
    const val BREW_EXPLORER = "brew_explorer"
    const val RECIPES_LIBRARY = "recipes_library"
    const val INSIGHTS = "insights"
    const val COFFEE_DETAIL = "coffee_detail/{coffeeId}"
    const val BREW_LOGGER = "brew_logger/{coffeeId}?recipeId={recipeId}"
    const val EXPERIENCE = "experience"

    fun coffeeDetail(coffeeId: Long) = "coffee_detail/$coffeeId"
    fun brewLogger(coffeeId: Long, recipeId: Long? = null): String {
        return if (recipeId != null) {
            "brew_logger/$coffeeId?recipeId=$recipeId"
        } else {
            "brew_logger/$coffeeId?recipeId=-1"
        }
    }
}

@Composable
fun BrewNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenCoffee = { coffeeId ->
                    navController.navigate(Routes.coffeeDetail(coffeeId))
                },
                onStartBrew = { coffeeId ->
                    navController.navigate(Routes.brewLogger(coffeeId))
                },
                onOpenExplorer = {
                    navController.navigate(Routes.BREW_EXPLORER)
                },
                onOpenRecipes = {
                    navController.navigate(Routes.RECIPES_LIBRARY)
                },
                onOpenInsights = {
                    navController.navigate(Routes.INSIGHTS)
                }
            )
        }

        composable(Routes.BREW_EXPLORER) {
            BrewExplorerScreen(
                onBack = { navController.popBackStack() },
                onOpenCoffee = { coffeeId ->
                    navController.navigate(Routes.coffeeDetail(coffeeId))
                }
            )
        }

        composable(Routes.RECIPES_LIBRARY) {
            RecipesLibraryScreen(
                onBack = { navController.popBackStack() },
                onBrewWithCoffee = { coffeeId, recipeId ->
                    navController.navigate(Routes.brewLogger(coffeeId, recipeId))
                }
            )
        }

        composable(Routes.INSIGHTS) {
            InsightsScreen(onBack = { navController.popBackStack() })
        }

        composable(
            route = Routes.COFFEE_DETAIL,
            arguments = listOf(navArgument("coffeeId") { type = NavType.LongType })
        ) {
            CoffeeDetailScreen(
                onBack = { navController.popBackStack() },
                onBrewRecipe = { coffeeId, recipeId ->
                    navController.navigate(Routes.brewLogger(coffeeId, recipeId))
                },
                onNewBrew = { coffeeId ->
                    navController.navigate(Routes.brewLogger(coffeeId))
                }
            )
        }

        composable(
            route = Routes.BREW_LOGGER,
            arguments = listOf(
                navArgument("coffeeId") { type = NavType.LongType },
                navArgument("recipeId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            BrewLoggerScreen(
                onBack = { navController.popBackStack() },
                onProceedToExperience = {
                    navController.navigate(Routes.EXPERIENCE)
                }
            )
        }

        composable(Routes.EXPERIENCE) {
            ExperienceScreen(
                onBack = { navController.popBackStack() },
                onFinished = { coffeeId ->
                    navController.navigate(Routes.coffeeDetail(coffeeId)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
