package com.saladin.beasiswaku_jetpack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Import semua screen kamu
import com.saladin.beasiswaku_jetpack.ui.screens.AddArticleScreen
import com.saladin.beasiswaku_jetpack.ui.screens.AddScholarshipScreen
import com.saladin.beasiswaku_jetpack.ui.screens.AdminDashboardScreen
import com.saladin.beasiswaku_jetpack.ui.screens.ArticleDetailScreen
import com.saladin.beasiswaku_jetpack.ui.screens.ArticleManagementScreen
import com.saladin.beasiswaku_jetpack.ui.screens.EditArticleScreen
import com.saladin.beasiswaku_jetpack.ui.screens.EditScholarshipScreen
import com.saladin.beasiswaku_jetpack.ui.screens.HomeScreen
import com.saladin.beasiswaku_jetpack.ui.screens.OnboardingScreen
import com.saladin.beasiswaku_jetpack.ui.screens.ProfileScreen
import com.saladin.beasiswaku_jetpack.ui.screens.SavedScholarshipsScreen
import com.saladin.beasiswaku_jetpack.ui.screens.ScholarshipListScreen
import com.saladin.beasiswaku_jetpack.ui.screens.SignInScreen
import com.saladin.beasiswaku_jetpack.ui.screens.SignUpScreen
import com.saladin.beasiswaku_jetpack.ui.screens.SplashScreen
import com.saladin.beasiswaku_jetpack.ui.screens.AboutUsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // --- FIREBASE SUDAH DIHAPUS DARI SINI ---
    // Sekarang, pengecekan login murni diurus oleh SplashScreen dan Brankas Token Laravel.

    NavHost(
        navController = navController,
        startDestination = "splash" // LANGSUNG MULAI DARI SPLASH SCREEN
    ) {

        // 0. SPLASH SCREEN (Penjaga Pintu Depan)
        composable("splash") {
            SplashScreen(navController = navController)
        }

        // 1. Onboarding
        composable("onboarding") {
            OnboardingScreen(
                onFinished = {
                    navController.navigate("signin") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                },
                onBack = {}
            )
        }

        // 2. Sign In
        composable("signin") {
            SignInScreen(
                onNavigateToHome = {
                    navController.navigate("home") { popUpTo(0) { inclusive = true } }
                },
                onNavigateToAdmin = {
                    navController.navigate("admin_dashboard") { popUpTo(0) { inclusive = true } }
                },
                onNavigateToSignUp = {
                    navController.navigate("signup")
                }
            )
        }

        // 3. Sign Up
        composable("signup") {
            SignUpScreen(
                onNavigateToHome = {
                    navController.navigate("home") {
                        popUpTo("signin") { inclusive = true }
                    }
                },
                onNavigateToSignIn = {
                    navController.popBackStack()
                }
            )
        }

        // 4. Home (Landing Page)
        composable("home") {
            HomeScreen(navController = navController)
        }

        // 5. Scholarship_list
        composable("scholarship_list") {
            ScholarshipListScreen(navController = navController)
        }
        composable(
            route = "scholarship_list/{category}", // Tambahkan penangkap argumen di URL
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            // Ambil data yang dikirim, jika kosong (null), jadikan "Semua" sebagai default
            val category = backStackEntry.arguments?.getString("category") ?: "Semua"

            // Kirim data tersebut ke layar
            ScholarshipListScreen(navController = navController, initialCategory = category)
        }

        // 6. Admin Dashboard
        composable("admin_dashboard") {
            AdminDashboardScreen(navController = navController)
        }

        // 7. Add Scholarship
        composable("add_scholarship") {
            AddScholarshipScreen(navController)
        }

        // 8. Edit Scholarship
        composable("edit_scholarship/{scholarshipId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("scholarshipId") ?: ""
            EditScholarshipScreen(navController = navController, scholarshipId = id)
        }

        // 9. Profile Screen
        composable("profile") {
            ProfileScreen(navController = navController)
        }

        // 10. Add Article
        composable("add_article") {
            AddArticleScreen(navController = navController)
        }

        // 11. Article Detail
        composable("article_detail/{articleId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("articleId") ?: ""
            ArticleDetailScreen(navController = navController, articleId = id)
        }

        // 12. Article Management
        composable("article_management") {
            ArticleManagementScreen(navController = navController)
        }

        // 13. Edit Article
        composable("edit_article/{articleId}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("articleId") ?: ""
            EditArticleScreen(navController = navController, articleId = id)
        }

        // 14. Saved Scholarships
        composable("saved_scholarships") {
            SavedScholarshipsScreen(navController = navController)
        }

        // 15. About Us
        composable("about_us") {
            AboutUsScreen(navController = navController)
        }
    }
}