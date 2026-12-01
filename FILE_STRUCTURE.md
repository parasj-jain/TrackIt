# Track Expense - Complete Project File Structure

## Overview

Track Expense is a modern Android application built using Kotlin, Jetpack Compose, Clean
Architecture, Hilt Dependency Injection, Retrofit, Room Database, and EncryptedSharedPreferences.

The project is structured as a multi-module Gradle project:

- `:app` - Core application module containing UI, Domain logic, Data repositories, Network
  infrastructure, and Presentation features.
- `:persistence` - Android library module encapsulating Room Database, DAOs, and Entities for local
  offline storage.

---

## 📁 Root Directory
```
TrackIt/
├── build.gradle.kts                   # Top-level build configuration
├── settings.gradle.kts                # Subproject inclusions (:app, :persistence)
├── FILE_STRUCTURE.md                  # Complete codebase file structure
├── IMPLEMENTATION_SUMMARY.md          # Architecture and feature implementation summary
└── TOKEN_REFRESH_README.md            # Detailed documentation for token refresh & auth flow
```

---

## 📁 Subproject: `:app`

```
app/
├── build.gradle.kts                   # App module dependencies & build settings
├── proguard-rules.pro                 # ProGuard/R8 optimization rules
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   └── java/com/paras/trackit/
    │       ├── ExpenseApplication.kt  # Application entry point (@HiltAndroidApp)
    │       │
    │       ├── core/                  # Core infrastructure and base components
    │       │   ├── base/
    │       │   │   └── BaseViewModel.kt
    │       │   ├── di/
    │       │   │   ├── ApiEndPointModule.kt
    │       │   │   ├── CommonModules.kt
    │       │   │   ├── ExpenseQualifier.kt
    │       │   │   ├── NetworkModule.kt
    │       │   │   └── RepositoryModule.kt
    │       │   ├── events/
    │       │   │   └── SessionExpiredEvent.kt
    │       │   ├── managers/
    │       │   │   ├── FormatterManager.kt
    │       │   │   ├── LaunchNavigationManager.kt
    │       │   │   └── ValidatorManager.kt
    │       │   ├── models/
    │       │   │   ├── Enums.kt
    │       │   │   └── IconModel.kt
    │       │   ├── network/
    │       │   │   ├── ApiEndPoint.kt
    │       │   │   ├── AuthenticatedApiEndPoint.kt
    │       │   │   ├── AuthInterceptor.kt
    │       │   │   ├── NetworkModule.kt
    │       │   │   ├── NetworkRepository.kt
    │       │   │   ├── Resource.kt
    │       │   │   ├── connectivity/
    │       │   │   │   ├── ConnectivityModule.kt
    │       │   │   │   ├── NetworkConnectivityObserver.kt
    │       │   │   │   └── NetworkState.kt
    │       │   ├── errors/
    │       │   │   ├── AppError.kt
    │       │   │   └── ErrorFormatter.kt
    │       │   └── models/
    │       │       ├── ApiResponse.kt
    │       │       ├── ErrorResponse.kt
    │       │       └── RequestModels.kt
    │       ├── paging3/
    │       │   └── TransactionPagingSource.kt
    │       ├── persistence/
    │       │   ├── AppCache.kt
    │       │   ├── SharedPref.kt
    │       │   └── SharedPrefImpl.kt
    │       ├── ui/
    │       │   ├── components/
    │       │   │   ├── connectivity/
    │       │   │   │   └── NetworkConnectivityBanner.kt
    │       │   │   ├── generic/
    │       │   │   │   ├── ConfirmationBottomSheetCompose.kt
    │       │   │   │   ├── ErrorCompose.kt
    │       │   │   │   ├── ExpenseBottomSheet.kt
    │       │   │   │   ├── ExpenseButton.kt
    │       │   │   │   ├── ExpenseDialog.kt
    │       │   │   │   ├── ExpenseTextField.kt
    │       │   │   │   ├── LoadingCompose.kt
    │       │   │   │   ├── LoadingDialog.kt
    │       │   │   │   └── SectionHeaderCompose.kt
    │       │   │   ├── CategoryCompose.kt
    │       │   │   ├── CategoryDetailGraphCompose.kt
    │       │   │   ├── CategorySectionCompose.kt
    │       │   │   ├── CategoryVerticalItemCompose.kt
    │       │   │   ├── CreateTagDialog.kt
    │       │   │   ├── DropDownBottomSheetContent.kt
    │       │   │   ├── DropDownItemCompose.kt
    │       │   │   ├── FilterRemovableChip.kt
    │       │   │   ├── InsightCharts.kt
    │       │   │   ├── OneLineInsightsCompose.kt
    │       │   │   ├── PaymentMethodCompose.kt
    │       │   │   ├── QuickActionSquareCompose.kt
    │       │   │   ├── ScreenHeaderCompose.kt
    │       │   │   ├── TagListItemCompose.kt
    │       │   │   ├── ToastCompose.kt
    │       │   │   └── TransactionCompose.kt
    │       │   └── theme/
    │       │       ├── Color.kt
    │       │       ├── FontFamily.kt
    │       │       ├── Theme.kt
    │       │       ├── ThemeColors.kt
    │       │       └── Type.kt
    │       └── util/
    │           ├── APIConstants.kt
    │           ├── CommonUtil.kt
    │           ├── Constants.kt
    │           ├── Extensions.kt
    │           ├── PermissionUtil.kt
    │           ├── SharedPrefConstants.kt
    │           └── UiHelper.kt
    │
    ├── data/                  # Data layer implementations & DTOs
    │   ├── models/
    │   │   ├── BudgetResponseModels.kt
    │   │   ├── CategoryResponseModels.kt
    │   │   ├── Config.kt
    │   │   ├── DashboardPageResponseModel.kt
    │   │   ├── InsightResponseModel.kt
    │   │   ├── LoginResponse.kt
    │   │   ├── PaymentMethodDataModels.kt
    │   │   ├── PaymentMethodResponseModel.kt
    │   │   ├── RegisterResponse.kt
    │   │   ├── TagResponseModel.kt
    │   │   ├── TransactionAddResponseModel.kt
    │   │   └── TransactionResponses.kt
    │   └── repositories/
    │       ├── BudgetRepositoryImpl.kt
    │       ├── CategoryRepositoryImpl.kt
    │       ├── ConfigRepositoryImpl.kt
    │       ├── InsightRepositoryImpl.kt
    │       ├── LoginRepositoryImpl.kt
    │       ├── PageRepositoryImpl.kt
    │       ├── PaymentMethodRepositoryImpl.kt
    │       ├── RegisterRepositoryImpl.kt
    │       ├── TagRepositoryImpl.kt
    │       └── TransactionRepositoryImpl.kt
    │
    ├── domain/                # Domain layer (Use cases, domain models, repository interfaces)
    │   ├── budget/
    │   │   ├── CreateBudgetUseCase.kt
    │   │   ├── FetchBudgetsUseCase.kt
    │   │   └── FetchCategoriesUseCase.kt
    │   ├── categories/
    │   │   ├── CreateCategoryUseCase.kt
    │   │   ├── FetchCategoryDetailUseCase.kt
    │   │   ├── FetchCategoryListUseCase.kt
    │   │   └── FetchCreateCategoryPageUseCase.kt
    │   ├── dashboard/
    │   │   ├── FetchDashboardPageUseCase.kt
    │   │   └── FetchHotCategoriesUseCase.kt
    │   ├── insights/
    │   │   └── FetchInsightUseCase.kt
    │   ├── login/
    │   │   ├── LoginUseCase.kt
    │   │   ├── ValidateEmailUseCase.kt
    │   │   └── ValidatePasswordUseCase.kt
    │   ├── models/
    │   │   ├── BudgetDomainModel.kt
    │   │   ├── CategoryDomainModel.kt
    │   │   ├── DashboardPageDomainModel.kt
    │   │   ├── InsightDomainModel.kt
    │   │   ├── PaymentMethodDomainModel.kt
    │   │   ├── TagDomainModel.kt
    │   │   ├── TransactionAddPageDomainModel.kt
    │   │   ├── TransactionDomainModel.kt
    │   │   ├── TransactionFilterDomainModel.kt
    │   │   └── UserAuthDomainModel.kt
    │   ├── paymentMethods/
    │   │   ├── CreatePaymentMethodUseCase.kt
    │   │   ├── DeletePaymentMethodUseCase.kt
    │   │   └── FetchPaymentMethodListUseCase.kt
    │   ├── register/
    │   │   ├── RegisterUseCase.kt
    │   │   ├── ValidateEmailUseCase.kt
    │   │   ├── ValidateNameUseCase.kt
    │   │   └── ValidatePasswordUseCase.kt
    │   ├── repositories/
    │   │   ├── BudgetRepository.kt
    │   │   ├── CategoryRepository.kt
    │   │   ├── ConfigRepository.kt
    │   │   ├── InsightRepository.kt
    │   │   ├── LoginRepository.kt
    │   │   ├── PageRepository.kt
    │   │   ├── PaymentMethodRepository.kt
    │   │   ├── RegisterRepository.kt
    │   │   ├── TagRepository.kt
    │   │   └── TransactionRepository.kt
    │   ├── splash/
    │   │   └── FetchConfigUseCase.kt
    │   ├── tags/
    │   │   ├── CreateTagUseCase.kt
    │   │   ├── DeleteTagUseCase.kt
    │   │   └── FetchTagsUseCase.kt
    │   └── transaction/
    │       ├── CreateTransactionUseCase.kt
    │       ├── DeleteTransactionUseCase.kt
    │       ├── FetchAllTransactionsUseCase.kt
    │       ├── FetchTransactionAddPageUseCase.kt
    │       ├── FetchTransactionUseCase.kt
    │       └── LoadTransactionFilterUseCase.kt
    │
    └── presentation/          # UI layer (ViewModels, Compose Screens, Contracts, Navigation)
        ├── budget/
        │   ├── create/ (CreateBudgetViewModel, Screen, Contract)
        │   └── listing/ (BudgetListViewModel, Screen, Contract)
        ├── categories/
        │   ├── create/ (CreateCategoryViewModel, Screen, Contract)
        │   ├── details/ (CategoryDetailViewModel, Screen, Contract)
        │   └── listing/ (CategoryListViewModel, Screen, Contract)
        ├── dashboard/ (DashboardViewModel, Screen, Contract)
        ├── home/ (HomeViewModel, BaseHomeScreen, Contract)
        ├── insight/ (InsightViewModel, Screen, Contract)
        ├── login/ (LoginViewModel, Screen, Contract)
        ├── mainActivity/ (MainActivity, MainViewModel, Contract)
        ├── navigation/
        │   ├── ExpenseNavHost.kt
        │   └── Route.kt
        ├── notification/ (NotificationScreen)
        ├── onboarding/ (OnboardingViewModel, Screen, Contract)
        ├── paymentMethods/
        │   ├── addUpdate/ (PaymentMethodCreateEditViewModel, Screen, Contract)
        │   └── listing/ (PaymentMethodListViewModel, Screen, Contract)
        ├── profile/ (ProfileScreen)
        ├── register/ (RegisterViewModel, Screen, Contract)
        ├── setting/ (SettingScreen)
        ├── splash/ (SplashViewModel, Screen, Contract)
        ├── tag/ (TagListViewModel, Screen, Contract)
        └── transactions/
            ├── addUpdate/ (TransactionAddEditViewModel, Screen, Contract)
            ├── details/ (TransactionDetailViewModel, Screen, Contract)
            └── listing/ (TransactionListViewModel, Screen, Contract, FilterViewV2)

├── test/                          # Unit test suite
│   └── java/com/paras/trackit/
│       ├── core/network/ (AppErrorTest, AuthInterceptorTest, SafeApiCallTest)
│       ├── domain/ (UseCases tests for all domain areas)
│       ├── presentation/ (ViewModel tests for all presentation features)
│       └── testutil/ (MainDispatcherRule)
│
└── androidTest/                   # Android instrumented tests
    └── java/com/paras/trackit/
        ├── ExampleInstrumentedTest.kt
        └── core/persistence/SharedPrefImplTest.kt
```

---

## 📁 Subproject: `:persistence`

```
persistence/
├── build.gradle.kts                   # Library build configuration (Room, Hilt)
├── consumer-rules.pro                 # Consumer ProGuard rules
├── proguard-rules.pro                 # Library ProGuard rules
└── src/
    ├── main/
    │   ├── AndroidManifest.xml
    │   └── java/com/paras/persistence/
    │       ├── ExpensesDatabase.kt    # Room Database definition
    │       ├── daos/
    │       │   ├── BudgetDao.kt
    │       │   ├── CategoryDao.kt
    │       │   ├── TagDao.kt
    │       │   ├── TransactionDao.kt
    │       │   └── UserDao.kt
    │       ├── di/
    │       │   └── DatabaseModule.kt  # Hilt DI module providing Database & DAOs
    │       └── entities/
    │           ├── BudgetEntity.kt
    │           ├── CategoryEntity.kt
    │           ├── TagEntity.kt
    │           ├── TransactionEntity.kt
    │           └── UserEntity.kt
    └── test/ & androidTest/           # Database unit and instrumented tests
```
