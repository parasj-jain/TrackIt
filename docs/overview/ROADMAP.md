# Project Roadmap

This roadmap outlines the past, present, and future development milestones for **Track Expense**.

---

## 🚀 Released / Completed Milestones (v1.0.0)

- [x] **Foundation & Architecture**: Clean Architecture setup with Presentation, Domain, Data, and
  Core layers.
- [x] **UI & Design System**: Jetpack Compose and Material 3 theme implementation with custom
  components.
- [x] **Authentication & Security**: Login, Registration, Google Sign-In, Biometric Lock, and
  `EncryptedSharedPreferences`.
- [x] **Robust Networking**: Retrofit/OkHttp setup with `AuthInterceptor` supporting automatic token
  refresh and 403 session expiration handling.
- [x] **Dashboard & Cash Flow**: Financial summary cards, recent transactions, and hot categories.
- [x] **Transaction Management**: Full CRUD, Paging 3 pagination (`TransactionPagingSource`), and
  multi-criteria filtering.
- [x] **Categories & Budgets**: Category management, detail charts, and budget allocation tracking.
- [x] **Payment Methods & Tags**: Custom payment accounts and tag organization.
- [x] **Financial Insights**: Interactive analytics and cash flow charts using `compose-charts`.
- [x] **Testing Suite**: Comprehensive unit tests covering UseCases, ViewModels, and network
  interceptors.

---

## 🗓️ Planned Milestones (Future Releases)

### Phase 2: Automation & Convenience (Planned)

- [ ] **OCR Receipt Scanning**: Extract transaction details (merchant, amount, date) from receipt
  photos using ML Kit.
- [ ] **SMS Expense Detection**: Automatically parse bank and UPI SMS notifications to auto-import
  expense transactions.

### Phase 3: Advanced Intelligence (Planned)

- [ ] **Recurring Transactions & Bill Reminders**: Automated scheduling for recurring subscription
  and bill payments with WorkManager notifications.
- [ ] **AI Financial Assistant**: Natural language querying of financial insights, spending
  recommendations, and budgeting tips.
