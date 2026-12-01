package com.paras.trackit.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.paras.trackit.presentation.about.AboutScreen
import com.paras.trackit.presentation.appearance.AppearanceScreen
import com.paras.trackit.presentation.authentication.forgot.ForgotPasswordScreen
import com.paras.trackit.presentation.authentication.login.LoginScreen
import com.paras.trackit.presentation.authentication.register.RegisterScreen
import com.paras.trackit.presentation.budget.create.CreateBudgetScreen
import com.paras.trackit.presentation.budget.details.BudgetDetailScreen
import com.paras.trackit.presentation.budget.listing.BudgetListScreen
import com.paras.trackit.presentation.categories.create.CreateEditCategoryScreen
import com.paras.trackit.presentation.categories.details.CategoryDetailScreen
import com.paras.trackit.presentation.categories.listing.CategoryListScreen
import com.paras.trackit.presentation.faq.FaqScreen
import com.paras.trackit.presentation.helpsupport.HelpSupportScreen
import com.paras.trackit.presentation.home.HomeScreen
import com.paras.trackit.presentation.onboarding.OnboardingScreen
import com.paras.trackit.presentation.paymentMethods.addUpdate.PaymentMethodCreateEditScreen
import com.paras.trackit.presentation.paymentMethods.details.PaymentMethodDetailScreen
import com.paras.trackit.presentation.paymentMethods.listing.PaymentMethodListScreen
import com.paras.trackit.presentation.preference.PreferenceScreen
import com.paras.trackit.presentation.security.SecurityScreen
import com.paras.trackit.presentation.security.changepassword.ChangePasswordScreen
import com.paras.trackit.presentation.splash.SplashScreen
import com.paras.trackit.presentation.tag.details.TagDetailScreen
import com.paras.trackit.presentation.tag.listing.TagListScreen
import com.paras.trackit.presentation.transactions.addUpdate.TransactionAddEditScreen
import com.paras.trackit.presentation.transactions.details.TransactionDetailScreen
import com.paras.trackit.presentation.transactions.listing.TransactionListScreen

@Composable
fun ExpenseNavHost(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    startDestination: Route = Route.Splash
) {
    NavHost(
        navController = navHostController,
        startDestination = startDestination.route,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) +
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(300)
                    )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) +
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> -fullWidth },
                        animationSpec = tween(300)
                    )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) +
                    slideInHorizontally(
                        initialOffsetX = { fullWidth -> -fullWidth },
                        animationSpec = tween(300)
                    )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) +
                    slideOutHorizontally(
                        targetOffsetX = { fullWidth -> fullWidth },
                        animationSpec = tween(300)
                    )
        }
    ) {
        composable(Route.None.route) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
        }
        composable(Route.Splash.route) {
            SplashScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Register.route) {
            RegisterScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Login.route) {
            LoginScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.ForgotPassword.route) {
            ForgotPasswordScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Onboarding.route) {
            OnboardingScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Home.route) {
            HomeScreen(
                appNavHostController = navHostController
            )
        }

        composable(Route.Preference.route) {
            PreferenceScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.AddTransaction.route) {
            TransactionAddEditScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(
            route = Route.EditTransaction.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("transactionId")
            TransactionAddEditScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                transactionId = id
            )
        }

        composable(Route.TransactionList.route) {
            TransactionListScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.CreateCategory.route) {
            CreateEditCategoryScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(
            route = Route.EditCategory.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("categoryId")
            CreateEditCategoryScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                categoryId = id
            )
        }

        composable(Route.CategoryList.route) {
            CategoryListScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(
            route = Route.CategoryDetails.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("categoryId")
            CategoryDetailScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                categoryId = id ?: ""
            )
        }

        composable(
            route = Route.CreatePaymentMethod.route
        ) {
            PaymentMethodCreateEditScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                paymentMethodId = null
            )
        }

        composable(
            route = Route.PaymentMethodList.route
        ) {
            PaymentMethodListScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(
            route = Route.TransactionDetail.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            backStackEntry.arguments?.getString("transactionId")?.let {
                TransactionDetailScreen(
                    navHostController = navHostController,
                    innerPadding = innerPadding,
                    transactionId = it
                )
            }
        }

        composable(Route.TagList.route) {
            TagListScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.BudgetList.route) {
            BudgetListScreen(
                navHostController = navHostController
            )
        }

        composable(Route.CreateBudget.route) {
            CreateBudgetScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(
            route = Route.EditBudget.route,
            arguments = listOf(navArgument("budgetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getString("budgetId") ?: return@composable
            CreateBudgetScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                budgetId = budgetId
            )
        }

        composable(
            route = Route.BudgetDetail.route,
            arguments = listOf(navArgument("budgetId") { type = NavType.StringType })
        ) { backStackEntry ->
            val budgetId = backStackEntry.arguments?.getString("budgetId") ?: return@composable
            BudgetDetailScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                budgetId = budgetId
            )
        }

        composable(
            route = Route.TagDetail.route,
            arguments = listOf(
                navArgument("tagId") { type = NavType.StringType },
                navArgument("tagName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val tagId = backStackEntry.arguments?.getString("tagId") ?: return@composable
            val tagName = backStackEntry.arguments?.getString("tagName") ?: return@composable
            TagDetailScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                tagId = tagId,
                tagName = tagName
            )
        }

        composable(
            route = Route.PaymentMethodDetail.route,
            arguments = listOf(
                navArgument("paymentMethodId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val paymentMethodId =
                backStackEntry.arguments?.getString("paymentMethodId") ?: return@composable
            PaymentMethodDetailScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                paymentMethodId = paymentMethodId
            )
        }

        composable(
            route = Route.UpdatePaymentMethod.route,
            arguments = listOf(
                navArgument("paymentMethodId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val paymentMethodId =
                backStackEntry.arguments?.getString("paymentMethodId") ?: return@composable
            PaymentMethodCreateEditScreen(
                navHostController = navHostController,
                innerPadding = innerPadding,
                paymentMethodId = paymentMethodId,
                isEdit = true
            )
        }

        composable(Route.Appearance.route) {
            AppearanceScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Security.route) {
            SecurityScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.ChangePassword.route) {
            ChangePasswordScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.Faq.route) {
            FaqScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.HelpSupport.route) {
            HelpSupportScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }

        composable(Route.About.route) {
            AboutScreen(
                navHostController = navHostController,
                innerPadding = innerPadding
            )
        }
    }
}