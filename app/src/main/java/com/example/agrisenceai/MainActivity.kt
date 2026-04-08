package com.example.agrisenceai // Main App Package
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.agrisenceai.ui.navigation.Screen
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import com.example.agrisenceai.ui.screens.ScanScreen
import com.example.agrisenceai.ui.screens.ScanPreviewScreen
import com.example.agrisenceai.ui.screens.ProfileScreen
import com.example.agrisenceai.ui.screens.AnalysePlantScreen
import com.example.agrisenceai.ui.screens.AnalyzingPlantScreen
import com.example.agrisenceai.ui.screens.HomeScreen
import com.example.agrisenceai.ui.screens.NotificationsScreen
import com.example.agrisenceai.ui.screens.HistoryScreen
import com.example.agrisenceai.ui.screens.WeatherDetailsScreen
import com.example.agrisenceai.ui.screens.LoginScreen
import com.example.agrisenceai.ui.screens.SignupScreen
import com.example.agrisenceai.ui.screens.SplashScreen
import com.example.agrisenceai.ui.screens.WelcomeScreen
import com.example.agrisenceai.ui.screens.ResetPasswordScreen
import com.example.agrisenceai.ui.screens.ResetPasswordSuccessScreen
import com.example.agrisenceai.ui.screens.EditProfileScreen
import com.example.agrisenceai.ui.screens.ChangePasswordScreen
import com.example.agrisenceai.ui.screens.RecommendationsScreen
import com.example.agrisenceai.ui.screens.DiseaseDetailsScreen
import com.example.agrisenceai.ui.screens.NearbyShopsScreen
import com.example.agrisenceai.ui.screens.ShopDetailsScreen
import com.example.agrisenceai.ui.screens.ChatScreen
import com.example.agrisenceai.ui.screens.VendorLoginScreen
import com.example.agrisenceai.ui.screens.VendorForgotPasswordScreen
import com.example.agrisenceai.ui.screens.VendorResetSuccessScreen
import com.example.agrisenceai.ui.screens.RegisterShopScreen
import com.example.agrisenceai.ui.screens.VendorDashboardScreen
import com.example.agrisenceai.ui.screens.AddProductScreen
import com.example.agrisenceai.ui.screens.ManageProductsScreen
import com.example.agrisenceai.ui.screens.VendorNotificationsScreen
import com.example.agrisenceai.ui.screens.VendorShopProfileScreen
import com.example.agrisenceai.ui.screens.EditVendorShopProfileScreen
import com.example.agrisenceai.ui.theme.AgriSenceAITheme
import androidx.navigation.NavType
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.material3.Text
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            AgriSenceAITheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    AgriAppNavigation()
                }
            }
        }
    }
}

@Composable
fun AgriAppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController, 
        startDestination = Screen.Splash.route,
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }) + fadeIn() },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }) + fadeOut() },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }) + fadeIn() },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }) + fadeOut() }
    ) {
        composable(Screen.Splash.route) {
            com.example.agrisenceai.ui.screens.SplashScreen(navController)
        }
        composable(Screen.Welcome.route) {
            com.example.agrisenceai.ui.screens.WelcomeScreen(navController)
        }
        composable(Screen.Login.route) {
            com.example.agrisenceai.ui.screens.LoginScreen(navController)
        }
        composable(Screen.Signup.route) {
            com.example.agrisenceai.ui.screens.SignupScreen(navController)
        }
        composable(Screen.ResetPassword.route) {
            com.example.agrisenceai.ui.screens.ResetPasswordScreen(navController)
        }
        composable(Screen.ResetPasswordSuccess.route) {
            com.example.agrisenceai.ui.screens.ResetPasswordSuccessScreen(navController)
        }
        composable(Screen.Home.route) {
            com.example.agrisenceai.ui.screens.HomeScreen(navController)
        }
        composable(
            route = Screen.Scan.route,
            arguments = listOf(navArgument("flow") { type = NavType.StringType; defaultValue = "diagnosis" })
        ) { backStackEntry ->
            val flow = backStackEntry.arguments?.getString("flow") ?: "diagnosis"
            com.example.agrisenceai.ui.screens.ScanScreen(navController = navController, flow = flow)
        }
        composable(
            route = Screen.ScanPreview.route,
            arguments = listOf(
                navArgument("imageUri") { type = NavType.StringType },
                navArgument("flow") { type = NavType.StringType; defaultValue = "diagnosis" }
            )
        ) { backStackEntry ->
            val imageUri = backStackEntry.arguments?.getString("imageUri")
            val flow = backStackEntry.arguments?.getString("flow") ?: "diagnosis"
            com.example.agrisenceai.ui.screens.ScanPreviewScreen(
                navController = navController,
                imageUri = imageUri,
                flow = flow
            )
        }
        composable(route = Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
        composable(route = Screen.Notifications.route) {
            NotificationsScreen(navController = navController)
        }
        composable(route = Screen.History.route) {
            HistoryScreen(navController = navController)
        }
        composable(route = Screen.WeatherDetails.route) {
            WeatherDetailsScreen(navController = navController)
        }
        composable(
            route = Screen.Analyzing.route,
            arguments = listOf(
                navArgument("imageUri") { type = NavType.StringType },
                navArgument("diseaseId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val imageUri = backStackEntry.arguments?.getString("imageUri")
            val diseaseId = backStackEntry.arguments?.getString("diseaseId")
            AnalyzingPlantScreen(navController, imageUri, diseaseId)
        }
        composable(
            route = Screen.AnalysePlant.route,
            arguments = listOf(
                navArgument("imageUri") { type = NavType.StringType },
                navArgument("diseaseId") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            val imageUri = backStackEntry.arguments?.getString("imageUri")
            val diseaseId = backStackEntry.arguments?.getString("diseaseId")
            AnalysePlantScreen(navController, imageUri, diseaseId = diseaseId)
        }
        composable(route = Screen.EditProfile.route) {
            EditProfileScreen(navController = navController)
        }
        composable(route = Screen.ChangePassword.route) {
            ChangePasswordScreen(navController = navController)
        }
        composable(
            route = Screen.Recommendations.route,
            arguments = listOf(navArgument("diseaseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val diseaseId = backStackEntry.arguments?.getString("diseaseId")
            RecommendationsScreen(navController = navController, diseaseId = diseaseId)
        }
        composable(
            route = Screen.DiseaseDetails.route,
            arguments = listOf(navArgument("diseaseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val diseaseId = backStackEntry.arguments?.getString("diseaseId")
            DiseaseDetailsScreen(navController = navController, diseaseId = diseaseId)
        }
        composable(route = Screen.NearbyShops.route) {
            NearbyShopsScreen(navController = navController)
        }
        composable(
            route = Screen.ShopDetails.route,
            arguments = listOf(navArgument("shopId") { type = NavType.StringType })
        ) {
            ShopDetailsScreen(navController = navController)
        }
        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("shopId") { type = NavType.StringType })
        ) {
            ChatScreen(navController = navController)
        }
        composable(route = Screen.VendorLogin.route) {
            VendorLoginScreen(navController = navController)
        }
        composable(route = Screen.VendorForgotPassword.route) {
            VendorForgotPasswordScreen(navController = navController)
        }
        composable(route = Screen.VendorResetSuccess.route) {
            VendorResetSuccessScreen(navController = navController)
        }
        composable(route = Screen.RegisterShop.route) {
            RegisterShopScreen(navController = navController)
        }
        composable(route = Screen.VendorDashboard.route) {
            VendorDashboardScreen(navController = navController)
        }
        composable(route = Screen.AddProduct.route) {
            AddProductScreen(navController = navController)
        }
        composable(route = Screen.ManageProducts.route) {
            ManageProductsScreen(navController = navController)
        }
        composable(route = Screen.VendorNotifications.route) {
            VendorNotificationsScreen(navController = navController)
        }
        composable(route = Screen.VendorShopProfile.route) {
            VendorShopProfileScreen(navController = navController)
        }
        composable(route = Screen.EditVendorShopProfile.route) {
            EditVendorShopProfileScreen(navController = navController)
        }
        composable(
            route = Screen.EditProduct.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            AddProductScreen(navController = navController, productId = productId)
        }
    }
}