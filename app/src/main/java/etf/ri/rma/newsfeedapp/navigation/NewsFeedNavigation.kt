package etf.ri.rma.newsfeedapp.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import etf.ri.rma.newsfeedapp.data.NewsData
import etf.ri.rma.newsfeedapp.screen.FilterScreen
import etf.ri.rma.newsfeedapp.screen.NewsDetailsScreen
import etf.ri.rma.newsfeedapp.screen.NewsFeedScreen


@Composable
fun NewsFeedNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            NewsFeedScreen(navController)
        }
        composable("filters") {
            FilterScreen(navController)
        }
        composable(
            "details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            val newsState by androidx.compose.runtime.produceState<etf.ri.rma.newsfeedapp.model.NewsItem?>(initialValue = null, id) {
                value = NewsData.getAllNews().firstOrNull { it.uuid == id }
            }
            if (newsState != null) {
                NewsDetailsScreen(navController, news = newsState!!, onBack = { navController.navigate("home") })
            } else {
                Text("Vijest nije pronađena")
            }
        }
    }
}