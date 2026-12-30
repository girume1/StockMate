<div align="center">

<img src="docs/logo.svg" alt="StockMate logo" width="110">

# StockMate

**Simple, offline-first inventory management for small shops**

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00)
![Database](https://img.shields.io/badge/Database-SQLite-003B57?logo=sqlite&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-23-2563EB)

[**Download the APK**](https://github.com/girume1/StockMate/releases) · [Features](#features) · [Run from source](#run-from-source) · [Team](#team)

</div>

---

## About

StockMate helps a small business record its products, see what is running low and know what its stock is worth. Products and accounts are stored on the phone, so the main features work without internet.

## Screenshots

<table>
  <tr>
    <th>Login</th>
    <th>Register</th>
    <th>Dashboard</th>
    <th>Inventory</th>
    <th>Menu</th>
  </tr>
  <tr>
    <td><img src="docs/login.png" alt="Login screen" width="180"></td>
    <td><img src="docs/register.png" alt="Register screen" width="180"></td>
    <td><img src="docs/dashboard.png" alt="Dashboard screen" width="180"></td>
    <td><img src="docs/inventory.png" alt="Inventory screen" width="180"></td>
    <td><img src="docs/menu.png" alt="Menu screen" width="180"></td>
  </tr>
</table>

## Features

| Area | What you can do |
| --- | --- |
| **Accounts** | Register, log in, show or hide passwords, reset with a security question |
| **Products** | Add, view, update and delete, with optional pictures |
| **Search and view** | Search by name and open pictures full screen |
| **Stock control** | Low-stock warnings (below 5) and totals in ETB |
| **Reports** | Summary, activity history and in-app notifications |
| **Profile** | Change photo, username and password |
| **Support** | Help center with a contact form, and a team page |

## Download

1. Open [Releases](https://github.com/girume1/StockMate/releases) and download the latest `.apk` file.
2. Open it on your Android phone (6.0 or newer).
3. If asked, allow installation from this source.

## Built with

Java · XML layouts · SQLite · RecyclerView · Material Components · [Lucide icons](https://lucide.dev) · [Formspree](https://formspree.io)

## Run from source

```bash
git clone https://github.com/girume1/StockMate.git
```

Open the folder in Android Studio, wait for the Gradle sync, then press **Run**.

## Project structure

```text
app/src/main/
├── java/com/a3bglm/stockmate/   Java classes
├── res/                         Layouts, icons and resources
└── AndroidManifest.xml          Screens and permissions
```

## Limitations and future work

- Data stays on one device, and all accounts on it share the same products.
- The security question and unsalted password hashing are not strong enough for commercial use.
- Planned: Firebase Authentication with email verification, online sync, staff roles and barcode scanning.

## Team

| | |
| --- | --- |
| Abiy Tekalign | Amanuel Bogale |
| Amanuel Nuri | Bereket Haji |
| Girum Adugnaw | Laikemaryam Bekalu |
| Mubarak Mohammed | |

## Course

Mobile Application Development · Department of Computer Science, 4th Year  
Admas University, Kality Campus · Instructor: Gebrehiwot Assefa
