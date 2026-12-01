# Navigation Architecture

## Overview

Navigation in **Track Expense** is built using **Jetpack Navigation Compose** (
`androidx.navigation.compose`). All navigation routes, arguments, and graph definitions are
centralized to ensure type safety and seamless transitions between screens.

---

## Navigation Graph & Routes (`presentation/navigation/`)

- **`Route.kt`**: Defines sealed classes and objects representing all navigation destinations in the
  application.
- **`ExpenseNavHost.kt`**: Configures the root `NavHost`, connecting navigation graphs to ViewModels
  and Compose screens.

---

## Primary Navigation Routes

| Route Name           | Target Screen            | Description                                                                                  |
|----------------------|--------------------------|----------------------------------------------------------------------------------------------|
| `Splash`             | `SplashView`             | Initial launch screen checking auth status                                                   |
| `Onboarding`         | `OnboardingView`         | Introduction screens for first-time users                                                    |
| `Login`              | `LoginView`              | User authentication screen                                                                   |
| `Register`           | `RegisterView`           | New user registration screen                                                                 |
| `Home`               | `BaseHomeScreen`         | Main container with bottom navigation (Dashboard, Transactions, Budgets, Insights, Settings) |
| `TransactionAddEdit` | `TransactionAddEditView` | Create or update transaction screen                                                          |
| `TransactionDetail`  | `TransactionDetailView`  | Detailed transaction view                                                                    |
| `CategoryList`       | `CategoryListView`       | Category management listing                                                                  |
| `CategoryDetail`     | `CategoryDetailView`     | Category breakdown charts and details                                                        |
| `BudgetList`         | `BudgetListView`         | Budget tracking and listing                                                                  |
| `PaymentMethodList`  | `PaymentMethodListView`  | Payment methods management                                                                   |
| `Insight`            | `InsightView`            | Financial analytics and cash flow charts                                                     |
