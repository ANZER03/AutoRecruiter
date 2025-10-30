# AutoRecruiter

**AutoRecruiter** is an advanced Java desktop application designed for the management of companies, users, and internship candidates, providing secured access, intelligent search, mass email automation, and automated web scraping/data importing.

## Table of Contents
- [Features](#features)
- [Architecture](#architecture)
- [Setup & Installation](#setup--installation)
- [Usage](#usage)
- [Key Components](#key-components)
- [Database Schema](#database-schema)
- [Technologies](#technologies)
- [Contributing](#contributing)
- [Authors](#authors)

---

## Features

- **Account Management**: Sign up/login for users; admin accounts for full system management.
- **Company Search**: Find companies by city or activity; view, edit, and delete company records.
- **Bulk Postulation**: Select email template, city, and sector to send multiple applications automatically.
- **Data Scraping**: Fetch and update companies, cities, and activities from an external directory (marocannuaire.org).
- **Admin Dashboard**: Manage users, admins, trigger mass-operations, view statistics.
- **Modern Swing UI**: Built with Java Swing, FlatLaf theme, and rich visual elements.

---

## Architecture

- **Swing-based UI**: Responsive forms, tables, combo-boxes, dialogs.
- **MVC Structure**: Data models for users, companies; controllers for UI logic.
- **Database Layer**: MySQL for persistent storage (users, companies, activities, villes...).
- **Web Scraping**: Uses jsoup for parsing and parallel data ingestion.
- **Multi-threaded Operations**: For scraping and mail sending.

---

## Setup & Installation

1. **Requirements**:
    - Java 8 or above
    - MySQL
    - Maven (recommended) or add Swing/jsoup/FlatLaf manually

2. **Database Setup**:
    - Create a database `robot_recruteur`.
    - Import or create tables (`admin`, `compte`, `entreprise`, `email`, `ville`, `activite`, etc.).
    - Update `DatabaseConnection.java` with your DB `user` and `password`.

3. **Build & Run**:
    ```bash
    git clone <repo>
    cd StageApp
    # Compile using your IDE or use javac:
    javac -cp "lib/*" src/stageapp/*.java
    # Or use Maven for dependency management
    java -cp "lib/*;src" stageapp.main
    ```

---

## Usage

- **Login**: Start app and login with existing credentials or signup as new user.
- **Admin Panel**: Login as admin to manage users, company records, run web scraping, and email settings.
- **Company Search**: On successful login, use filters (city, activity) to search for companies.
- **Bulk Email**: In 'PostulationInterface', choose sector/city/template and automate your applications.
- **Web Scraping**: Use the admin dashboard to scrape and refresh entries from marocannuaire.org.

---

## Key Components

| Component             | Description |
|-----------------------|-------------|
| `LoginDesign.java`    | User/Admin login window                   |
| `SignUpDesign.java`   | Registration form for new users           |
| `Admin_interface.java`/`AdminInterface.java` | Admin dashboards |
| `App.java`            | Main user interface (search/display companies) |
| `SearchCompaniesUI.java`, `CompanyDetailsUI.java` | UI for company search/results/details |
| `PostulationInterface.java`, `EmailManagementApp.java` | Automated postulation features |
| `WebScraper.java`, `ScrapingFunctions.java` | Web scraping logic & utilities |
| `DatabaseConnection.java` | MySQL DB connectivity (update credentials as needed) |

---

## Database Schema

> See inline SQL or reference classes for needed structure. Main tables include: `admin`, `compte`, `entreprise`, `email`, `ville`, `activite`, `mail`...

---

## Technologies

- Java 8+ / Swing (UI)
- MySQL (DB)
- Jsoup (Web Scraping)
- FlatLaf (UI Theming)