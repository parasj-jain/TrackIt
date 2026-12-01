# Accounts & Payment Methods Feature

## Overview

The Accounts & Payment Methods feature enables users to manage their financial funding sources (bank
accounts, credit cards, digital wallets, cash).

---

## Implemented Functionality

- **Payment Method Listing**: View all configured payment accounts and their balances.
- **Add / Update / Delete**: Full management capabilities for payment methods via dedicated
  screens (`PaymentMethodCreateEditViewModel`).

---

## Architecture & Classes

- **ViewModel**: `PaymentMethodListViewModel`, `PaymentMethodCreateEditViewModel`.
- **Use Cases**: `CreatePaymentMethodUseCase`, `DeletePaymentMethodUseCase`,
  `FetchPaymentMethodListUseCase`.
- **UI Components**: `PaymentMethodCard`, `PaymentMethodCompose`.
