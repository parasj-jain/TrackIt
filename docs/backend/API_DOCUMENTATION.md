# API Documentation

## Overview

**Track Expense** communicates with backend RESTful APIs using **Retrofit 2** and **OkHttp 3**. API
endpoints are split into unauthenticated public endpoints and authenticated protected endpoints.

---

## API Endpoints (`core/network/ApiEndPoint.kt`)

### 1. Unauthenticated Endpoints (`ApiEndPoint`)

- `POST /api/v1/auth/login`: Authenticates user with email and password, returning access and
  refresh tokens.
- `POST /api/v1/auth/register`: Registers a new user account.
- `POST /api/v1/auth/refresh`: Refreshes expired access tokens using a valid refresh token.
- `GET /api/v1/config`: Fetches application configuration and app version rules.

### 2. Authenticated Endpoints (`AuthenticatedApiEndPoint`)

- **Transactions**:
    - `GET /api/v1/transactions`: Retrieves paginated transactions with filter parameters.
    - `POST /api/v1/transactions`: Creates a new transaction.
    - `GET /api/v1/transactions/{id}`: Retrieves transaction details.
    - `DELETE /api/v1/transactions/{id}`: Deletes a transaction.
- **Categories & Budgets**:
    - `GET /api/v1/categories`: Retrieves category listing.
    - `GET /api/v1/budgets`: Retrieves budget allocations.
- **Insights**:
    - `GET /api/v1/insights`: Retrieves financial analytics and cash flow data.
