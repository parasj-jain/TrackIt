# Budgets Feature

## Overview

The Budgets feature helps users establish spending limits for specific categories and time periods
to prevent overspending.

---

## Implemented Functionality

- **Budget Creation & Tracking**: Set financial limits per category and monitor expenditure
  progress.
- **Budget Listing & Pagination**: View active budgets with efficient pagination (
  `BudgetPagingSource`).

---

## Architecture & Classes

- **ViewModel**: `BudgetListViewModel`, `CreateBudgetViewModel`.
- **Use Cases**: `CreateBudgetUseCase`, `FetchBudgetsUseCase`, `FetchCategoriesUseCase`.
- **UI Components**: `BudgetItemCompose`, `BudgetListScreen`, `CreateBudgetScreen`.
