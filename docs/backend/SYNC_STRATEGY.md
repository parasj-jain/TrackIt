# Network Sync & Connectivity Strategy

## Overview

**Track Expense** is designed with an offline-first mindset, ensuring users can navigate the
application and review cached data even when network connectivity is degraded or unavailable.

---

## Connectivity Observation (`core/network/connectivity/`)

- **`NetworkConnectivityObserver`**: Monitors real-time network availability (Wi-Fi, Cellular,
  Ethernet) using Android's `ConnectivityManager` and `NetworkCapabilities`.
- **`NetworkConnectivityBanner`**: A reactive Compose UI component that automatically displays a
  connectivity banner at the top of the screen when network connection is lost, and dismisses when
  connection is restored.
