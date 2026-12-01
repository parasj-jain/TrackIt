# Categories Feature

## Overview

The Categories feature allows users to organize expenses and income streams into structured
categories (e.g., Food, Transport, Salary, Entertainment).

---

## Implemented Functionality

- **Category Listing**: View all categories with icon and color representations.
- **Category Creation**: Create new custom categories with icons and color themes.
- **Category Detail Analytics**: View detailed transaction breakdowns and graphical trends per
  category (`CategoryDetailGraphCompose`).

---

## Architecture & Classes

- **ViewModel**: `CategoryListViewModel`, `CreateCategoryViewModel`, `CategoryDetailViewModel`.
- **Use Cases**: `CreateCategoryUseCase`, `FetchCategoryDetailUseCase`, `FetchCategoryListUseCase`,
  `FetchCreateCategoryPageUseCase`.
- **UI Components**: `CategoryCompose`, `CategoryDetailGraphCompose`, `CategorySectionCompose`,
  `CategoryVerticalItemCompose`.
