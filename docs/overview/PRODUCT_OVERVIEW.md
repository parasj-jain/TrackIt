# Product Overview

## Introduction

**Track Expense** (branded as **TrackIt**) is a professional, secure, and intuitive personal finance
management Android application. Designed with modern Android architectural principles (Clean
Architecture, Jetpack Compose, Material 3), it delivers a seamless user experience for tracking
daily income and expenses, establishing budgets, managing payment accounts, and gaining financial
insights.

---

## Target Audience

- **Individuals**: People seeking a clean, fast, and private way to monitor their personal income
  and expenses.
- **Budget-Conscious Consumers**: Users who want to set category spending limits and receive
  real-time visibility into their spending habits.
- **Privacy-Focused Users**: Individuals who require secure local persistence (
  `EncryptedSharedPreferences`) and biometric security for their financial data.

---

## Core Value Proposition

1. **Complete Financial Control**: Centralize transactions, budgets, categories, and payment methods
   in a single unified interface.
2. **Robust Security**: Protect financial records with Android KeyStore encryption, Google Sign-In,
   and Biometric App Lock.
3. **Offline Resilience**: Seamlessly record and view financial data offline with automatic
   synchronization and robust error handling.
4. **Actionable Insights**: Period-based financial analytics, cash flow charts, and category
   breakdowns powered by `compose-charts`.

---

## Core Modules & Workflows

```mermaid
graph TD
    Splash[Splash & Auth Screen] -->|Authenticated| Home[Home Dashboard]
    Home --> Transactions[Transaction Management & Paging 3]
    Home --> Categories[Category Management & Details]
    Home --> Budgets[Budget Allocation & Tracking]
    Home --> PaymentMethods[Payment Methods Management]
    Home --> Insights[Financial Insights & Charts]
    Home --> Settings[Profile & App Settings]
```

- **Authentication Flow**: Secure login, registration, Google Sign-In, token management, and
  automatic token refresh via OkHttp interceptor.
- **Dashboard**: Financial overview summarizing income vs expenses, recent transactions, quick
  actions, and hot categories.
- **Transactions**: Full CRUD capabilities with advanced multi-criteria filtering and Paging 3
  infinite scrolling.
- **Budgets & Categories**: Allocation tracking and category-wise expenditure breakdown.
- **Insights**: Visual analytics and cash flow trends.
