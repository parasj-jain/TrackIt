# Transactions Feature

## Overview

The Transactions feature is the core functional module of **Track Expense**. It enables users to
record, view, edit, delete, and filter income and expense transactions.

---

## Implemented Functionality

- **CRUD Operations**: Create, Read, Update, and Delete transactions with amounts, categories,
  payment methods, tags, and notes.
- **Pagination**: High-performance lazy-loading pagination via **Jetpack Paging 3** (
  `TransactionPagingSource`).
- **Multi-Criteria Filtering**: Filter transactions by date ranges, amount limits, payment methods,
  categories, and custom tags using `TransactionFilterDomainModel`.

---

## Architecture & Classes

- **ViewModel**: `TransactionListViewModel`, `TransactionAddEditViewModel`,
  `TransactionDetailViewModel`.
- **Use Cases**: `CreateTransactionUseCase`, `DeleteTransactionUseCase`,
  `FetchAllTransactionsUseCase`, `FetchTransactionAddPageUseCase`, `FetchTransactionUseCase`,
  `LoadTransactionFilterUseCase`.
- **UI Components**: `TransactionCompose`, `TransactionListScreen`, `TransactionAddEditScreen`.
