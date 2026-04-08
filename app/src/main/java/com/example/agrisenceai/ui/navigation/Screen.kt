package com.example.agrisenceai.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object ResetPassword : Screen("reset_password")
    object ResetPasswordSuccess : Screen("reset_password_success")
    object Home : Screen("home")
    object Scan : Screen("scan_screen/{flow}") {
        fun createRoute(flow: String) = "scan_screen/$flow"
    }
    object ScanPreview : Screen("scan_preview/{imageUri}/{flow}") {
        fun createRoute(imageUri: String, flow: String) = "scan_preview/${android.net.Uri.encode(imageUri)}/$flow"
    }
    object History : Screen("history_screen")
    object WeatherDetails : Screen("weather_details")
    object Profile : Screen("profile_screen")
    object Notifications : Screen("notifications_screen")
    object AnalysePlant : Screen("analyse_plant/{imageUri}?diseaseId={diseaseId}") {
        fun createRoute(imageUri: String, diseaseId: String? = null) = 
            "analyse_plant/${android.net.Uri.encode(imageUri)}" + (if (diseaseId != null) "?diseaseId=$diseaseId" else "")
    }
    object Analyzing : Screen("analyzing/{imageUri}?diseaseId={diseaseId}") {
        fun createRoute(imageUri: String, diseaseId: String) = 
            "analyzing/${android.net.Uri.encode(imageUri)}?diseaseId=$diseaseId"
    }
    object EditProfile : Screen("edit_profile")
    object ChangePassword : Screen("change_password")
    object Recommendations : Screen("recommendations/{diseaseId}") {
        fun createRoute(diseaseId: String) = "recommendations/$diseaseId"
    }
    object DiseaseDetails : Screen("disease_details/{diseaseId}") {
        fun createRoute(diseaseId: String) = "disease_details/$diseaseId"
    }
    object NearbyShops : Screen("nearby_shops")
    object ShopDetails : Screen("shop_details/{shopId}") {
        fun createRoute(shopId: String) = "shop_details/$shopId"
    }
    object Chat : Screen("chat/{shopId}") {
        fun createRoute(shopId: String) = "chat/$shopId"
    }
    object VendorLogin : Screen("vendor_login")
    object VendorForgotPassword : Screen("vendor_forgot_password")
    object VendorResetSuccess : Screen("vendor_reset_success")
    object RegisterShop : Screen("register_shop")
    object VendorDashboard : Screen("vendor_dashboard")
    object AddProduct : Screen("add_product")
    object ManageProducts : Screen("manage_products")
    object VendorNotifications : Screen("vendor_notifications")
    object EditProduct : Screen("edit_product/{productId}") {
        fun createRoute(productId: String) = "edit_product/$productId"
    }
    object VendorShopProfile : Screen("vendor_shop_profile")
    object EditVendorShopProfile : Screen("edit_vendor_shop_profile")
    // Add others later if needed
}
