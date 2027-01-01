<div align="center">

<img src="docs/screenshots/onboarding/01-onboarding-discover-gear.png" alt="P2P Renta onboarding screen" width="260"/>

# 🔄 P2P Renta

### Don't Buy It. Borrow It.
**The Community Rental Marketplace**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#)
[![Language](https://img.shields.io/badge/Language-Kotlin_%5BConfirm%2FEdit%5D-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](#)
[![Build](https://img.shields.io/badge/Build-Gradle_KTS-02303A?style=for-the-badge&logo=gradle&logoColor=white)](#)
[![Google Maps](https://img.shields.io/badge/Maps-Google_Maps_API-4285F4?style=for-the-badge&logo=googlemaps&logoColor=white)](#)
[![Course](https://img.shields.io/badge/Course-PH%203037%20%7C%20s17229-14213D?style=for-the-badge)](#)
[![Status](https://img.shields.io/badge/Status-In_Development_%5BConfirm%2FEdit%5D-F9A825?style=for-the-badge)](#)

*Rent any gear, anytime, anywhere.*

</div>

> **Badges to confirm before publishing:** the **Language** badge assumes Kotlin — swap to Java if the codebase is Java. The **Status** badge currently reads "In Development"; change to `Live` / `MVP` / `Archived` as accurate. No backend framework (Firebase, custom REST API, etc.) is claimed anywhere in this README because it wasn't confirmed in the presentation — add a **Backend** badge yourself once you confirm the stack.

<div align="center">

### 📑 Quick Navigation

[The Problem](#-the-problem-the-expensive-gap) • [Solution](#-introducing-p2p-renta) • [Core Features](#-core-features) • [App Showcase](#-app-showcase) • [User Journey](#-user-journey) • [Why We Win](#-why-we-win) • [Business Model](#-business-model) • [Project Structure](#-project-structure) • [Getting Started](#-getting-started) • [Roadmap](#-roadmap) • [Author](#-author--contact)

</div>

---

## 🕳️ The Problem: "The Expensive Gap"

<table>
<tr>
<td width="55%">

People buy expensive gear they barely use, and there's no trusted way to rent it out locally instead.

- **80%** of owned tools are used **less than 10x a year**
- **$0** return on idle household equipment
- High cost, low usage — tools bought, then forgotten
- Buying isn't practical for occasional needs
- No trusted, local way to borrow or lend instead

</td>
<td width="45%">
<img src="docs/assets/00-concept-idle-gear-garage.jpg" alt="Idle tools and equipment sitting unused in a garage" width="100%"/>
</td>
</tr>
</table>

## 💡 Introducing P2P Renta

A peer-to-peer rental marketplace that closes that gap:

| # | Promise |
|---|---|
| 1 | **Peer-to-peer rental marketplace** — list it, rent it, no middleman |
| 2 | **Rent nearby, instantly** — real-time, hyper-local discovery |
| 3 | **Verified users only** — every account is identity-checked |
| 4 | **List it. Earn from it.** — idle gear becomes passive income |

---

## ⚙️ Core Features

| | Feature | Description |
|---|---|---|
| 🪪 | **Automated Identity Verification** | NIC / Passport scanning with instant, automated KYC — real identity, not just an email address |
| 📍 | **Hyper-Local Search & Categories** | Browse trending gear near you, filter by category (Vehicles, Camping, All Gear) |
| 🗺️ | **Google Maps Real-Time Search** | Live map search and location picker, sorted by real-time distance |
| 📊 | **Owner Dashboard** | Track total earnings and active bookings, manage every listing in one place |
| 📩 | **Real-Time Booking Requests** | Renters send requests; owners approve or reject instantly |
| 🧾 | **Bank Transfer & Cash Payments** | Two supported payment methods, with bank-transfer slip upload for proof of payment |
| 💬 | **Real-Time In-App Chat** | Renter and owner coordinate pickup, return, and details without leaving the app |
| 🔔 | **Push Notifications** | Instant alerts for new requests, approvals, and messages |

---

## 📱 App Showcase

<sub>All screenshots below are illustrative — see the **[Privacy & Redaction Checklist](#%EF%B8%8F-privacy--redaction-checklist)** before pushing real screenshots containing personal data.</sub>

### Onboarding & Discovery

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/onboarding/01-onboarding-discover-gear.png" width="230"/><br/>
<sub><b>Discover Gear</b> — onboarding hero</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/onboarding/02-home-discover-trending.png" width="230"/><br/>
<sub><b>Home</b> — search & trending near you</sub>
</td>
</tr>
</table>

### Identity Verification (KYC)

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/kyc-verification/05-verify-identity-select-document.png" width="230"/><br/>
<sub><b>Verify Identity</b> — select NIC / Passport</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/kyc-verification/06-system-verified-profile-extraction.png" width="230"/><br/>
<sub><b>System Verified Profile</b> — auto-extracted details</sub>
</td>
</tr>
</table>

> ⚠️ The verification screens above pull real-looking NIC, phone, and address fields from test data. **Redact or replace with dummy data before publishing** — see the checklist below.

### Map Search & Listing Creation

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/map-listing/07-map-search-directions.png" width="230"/><br/>
<sub><b>Map Search</b> — real-time distance & directions</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/map-listing/08-add-new-item-listing-form.png" width="230"/><br/>
<sub><b>Add New Item</b> — create a listing</sub>
</td>
</tr>
</table>

### Booking Flow & Management

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/booking-flow/09-new-booking-request-modal.png" width="230"/><br/>
<sub><b>New Booking</b> — request to book</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/booking-flow/10-manage-bookings-list.png" width="230"/><br/>
<sub><b>Manage Bookings</b> — recent rental requests</sub>
</td>
</tr>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/booking-flow/11-booking-details-approve-reject.png" width="230"/><br/>
<sub><b>Booking Details</b> — approve or reject</sub>
</td>
<td></td>
</tr>
</table>

### Payments & In-App Chat

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/payments-chat/12-booking-details-bank-transfer.png" width="230"/><br/>
<sub><b>Booking Details</b> — bank transfer method</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/payments-chat/13-my-bookings-payment-pending.png" width="230"/><br/>
<sub><b>My Bookings</b> — upload payment slip</sub>
</td>
</tr>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/payments-chat/14-chat-inbox.png" width="230"/><br/>
<sub><b>Chat Inbox</b> — real-time conversations</sub>
</td>
<td></td>
</tr>
</table>

### Owner Dashboard & Profile

<table>
<tr>
<td align="center" width="250">
<img src="docs/screenshots/dashboard-profile/03-owner-dashboard-earnings.png" width="230"/><br/>
<sub><b>Owner Dashboard</b> — earnings & active bookings</sub>
</td>
<td align="center" width="250">
<img src="docs/screenshots/dashboard-profile/04-profile-details-verified-identity.png" width="230"/><br/>
<sub><b>Profile</b> — verified identity (locked)</sub>
</td>
</tr>
</table>

---

## 🧭 User Journey

| Step | 🧍 Renter | 🏠 Owner |
|---|---|---|
| 1 | Search nearby items | List an item |
| 2 | Request to book | Get verified |
| 3 | Chat & confirm | Accept requests |
| 4 | Pick up & return | Earn passive income |

```mermaid
flowchart TD
    A([Sign Up]) --> B[Identity Verification<br/>NIC / Passport Scan]
    B --> C{Role}
    C -->|Owner| D[List an Item<br/>photos, price, location]
    C -->|Renter| E[Discover Gear<br/>map search + categories]
    D --> F[Receive Booking Request]
    E --> G[Send Booking Request]
    G --> F
    F --> H{Owner Decision}
    H -->|Approve| I[In-App Chat<br/>coordinate pickup]
    H -->|Reject| E
    I --> J[Payment<br/>Bank Transfer Slip or Cash]
    J --> K[Pickup]
    K --> L[Return Item]
    L --> M[Owner Earns Passive Income]
```

---

## 🏆 Why We Win

| Capability | P2P Renta | Classifieds Apps | Rental Stores |
|---|:---:|:---:|:---:|
| Identity verification | ✅ Yes | ❌ No | ⚠️ Partial |
| Booking system | ✅ Yes | ❌ No | ✅ Yes |
| Hyper-local match | ✅ Yes | ❌ No | ❌ No |
| Low cost | ✅ Yes | ✅ Yes | ❌ No |

### Why users love P2P Renta

| | Reason | Why it matters |
|---|---|---|
| 🌱 | **Smart Saving & Eco-Friendly** | Rent expensive gear for a fraction of the cost while reducing waste through community sharing |
| 💰 | **Passive Income Generation** | Turn idle items sitting at home into an effortless income stream with quick in-app listings |
| 📍 | **Hyper-Local Community Renting** | Instantly find and rent gear in your own neighborhood or wherever you travel |
| 🛡️ | **Secure & Seamless Process** | 100% ID-verified users, in-app chat, and real-time bookings |

## 💰 Business Model

| # | Revenue Stream | Notes |
|---|---|---|
| 1 | **Commission per booking** | Primary revenue — earned only when users earn |
| 2 | **Featured listing upgrades** | Lenders pay for boosted visibility |
| 3 | **Verified badge premium** | Faster / enhanced identity checks |
| 4 | **Insurance add-on** *(future)* | High-margin rental protection option |

---

## 📂 Project Structure

```text
P2PRentalApp/
├── app/                         # Application module (Activities/Fragments, ViewModels, res/)
├── gradle/                      # Gradle wrapper files
├── docs/
│   ├── assets/                  # Concept / marketing visuals
│   │   └── 00-concept-idle-gear-garage.jpg
│   └── screenshots/             # In-app UI screenshots, grouped by flow
│       ├── onboarding/
│       ├── dashboard-profile/
│       ├── kyc-verification/
│       ├── map-listing/
│       ├── booking-flow/
│       └── payments-chat/
├── build.gradle.kts             # Root Gradle build script (Kotlin DSL)
├── settings.gradle.kts          # Gradle project settings
├── gradle.properties            # Gradle/project properties
├── gradlew                      # Gradle wrapper (Unix)
├── gradlew.bat                  # Gradle wrapper (Windows)
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (latest stable)
- JDK 17+
- A **Google Maps API key** (Maps SDK for Android enabled in Google Cloud Console)

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/Kavi-Cs/P2PRentalApp.git
cd P2PRentalApp

# 2. Open in Android Studio
# File → Open... → select the P2PRentalApp folder
```

**3. Add your Google Maps API key** — create (or edit) `local.properties` in the project root:

```properties
MAPS_API_KEY=your_google_maps_api_key_here
```

> 🔐 **Never commit `local.properties` or any file containing your API key to GitHub.** It's already ignored via `.gitignore` — double-check before your first push.

```bash
# 4. Sync Gradle
# Android Studio will prompt "Sync Now" — click it, or run:
./gradlew sync

# 5. Build & run
./gradlew assembleDebug
# or just click ▶ Run in Android Studio on an emulator / device
```

---

## 🗺️ Roadmap / Future Enhancements

- [ ] **Insurance add-on** — high-margin rental protection option
- [ ] **Verified badge tier** — premium, faster identity checks
- [ ] **Featured listings** — boosted visibility for owners
- [ ] Ratings & reviews system for both renters and owners
- [ ] In-app wallet / automated payouts
- [ ] Dispute resolution workflow for damaged or late returns
- [ ] Sinhala & Tamil localization

---

## ✍️ Author & Contact

**Kaveesha Induwara** (Desaa T.K.I)
University of Colombo — PH 3037 | s17229

[![GitHub](https://img.shields.io/badge/GitHub-Kavi--Cs-181717?style=flat-square&logo=github)](https://github.com/Kavi-Cs)
📧 induwara@p2prenta.com

<div align="center">

**Trusted. Local. Sustainable.**

</div>
