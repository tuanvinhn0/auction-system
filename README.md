[![Java CI — Build, Test & Checkstyle](https://github.com/bqc2k7/auction-system-oop/actions/workflows/build.yml/badge.svg)](https://github.com/bqc2k7/auction-system-oop/actions/workflows/build.yml)

# Online Auction System
> Real-time multi-client auction platform built in Java 17 using a multi-module Maven architecture (`shared`, `server`, `client`), TCP/IP sockets, and a JavaFX desktop interface.

## 1. Overview & System Scope

### Overview
The Online Auction System enables multiple **Bidders** to place real-time bids on items listed by **Sellers**. The server enforces bid validation, continuously refreshes auction states, handles proxy auto-bidding and anti-sniping extensions, and determines the final winner when each auction closes. All domain data is persisted via Java Object Serialization.

### Scope
* **Architecture:** Multi-threaded Client-Server over TCP/IP sockets with real-time server-to-client push notifications (Observer pattern).
* **Role-Based Access Control (RBAC):**
  * **Admin:** Manages users (view, ban/unban with forced session termination), oversees all auctions, and cancels or updates auctions as needed.
  * **Seller:** Creates, updates, and deletes owned items, and schedules or manages auctions for those items.
  * **Bidder:** Browses and filters live auctions, inspects price history charts, places manual bids, configures automatic proxy bids, and tracks bid history.
* **Item Categories:** Supports polymorphic item types — **Art**, **Electronics**, and **Vehicle** — instantiated via the Factory Method pattern.

---

## 2. Tech Stack & Prerequisites

### Technology Stack
* **Language:** Java 17
* **Desktop UI:** JavaFX 17 + FXML (MVC + ViewModel subviews)
* **Networking:** TCP/IP Sockets (multi-threaded client handlers + Observer push updates)
* **Build Tool:** Apache Maven (multi-module project)
* **Testing:** JUnit 5 (with Fake Repository doubles and end-to-end multi-client socket tests)
* **Code Coverage:** JaCoCo Maven Plugin
* **Code Style:** Checkstyle (Google Java Style Guide)

### Environment & Prerequisites
* **OS:** Windows, Linux, or macOS
* **JDK:** Java 17 or higher
* **Maven:** Apache Maven 3.8.x or higher
* **Network Port:** Default server port is `3080`.
  > [!IMPORTANT]
  > Ensure port `3080` is available and not blocked by your firewall before starting the server.

---

## 3. Project Structure

The project is organized into three Maven modules:

```text
auction-system/
├── shared/                  # Common domain models, DTOs, exceptions, and utilities
│   ├── src/main/java/com/auction/
│   │   ├── model/           # User (Admin, Bidder, Seller), Item (Art, Electronics, Vehicle), Auction, Bid, AutoBid
│   │   ├── network/dto/     # Serializable request/response DTOs exchanged over sockets
│   │   ├── exception/       # Domain exceptions (InvalidBidException, AuctionClosedException, etc.)
│   │   └── util/            # AppConstant (system constants), BidIncrementUtil (dynamic bid increments)
├── server/                  # Multi-threaded socket server and business logic
│   ├── src/main/java/
│   │   ├── AuctionServer.java     # Server entry point (binds port 3080)
│   │   ├── ConnectedClient.java   # Per-client socket handler and AuctionObserver implementation
│   │   └── com/auction/server/
│   │       ├── service/     # Business services (AuctionServiceImpl, UserServiceImpl, ItemServiceImpl)
│   │       ├── manager/     # Thread-safe in-memory state managers (AuctionManager, AutoBidManager)
│   │       ├── repository/  # Persistent .dat storage via Java Object Serialization
│   │       ├── factory/     # Factory Method creators for Art, Electronics, and Vehicle items
│   │       ├── util/        # PasswordUtil (SHA-256 password hashing)
│   │       └── validator/   # Input validators (AuctionValidator, ItemValidator, UserValidator)
├── client/                  # JavaFX desktop client
│   ├── src/main/java/com/auction/client/
│   │   ├── Launcher.java          # Non-Application entry point for fat JAR compatibility
│   │   ├── MainApp.java           # JavaFX Application setup and global socket client
│   │   ├── Client.java            # Socket client with request-timeout queue and push listener
│   │   ├── SceneNavigator.java    # Scene switching while preserving window state
│   │   ├── MoneyFormatter.java    # Currency formatting utilities (VND)
│   │   ├── AuctionDisplayIds.java # Sequential display ID mapping for auction tables
│   │   ├── controller/            # Primary screen and modal dialog controllers
│   │   │   ├── LoginController.java, RegisterController.java, DashboardController.java...
│   │   │   ├── dashboard/         # Dashboard state, tabs, callbacks, and role capabilities
│   │   │   │   └── viewmodel/     # Immutable ViewModels for tables and detail screens
│   │   │   └── subview/           # Subview controllers (auction list, detail, history, management)
│   │   └── ui/                    # UI helpers (DialogStyleUtil for dark mode & custom dialog styling)
│   └── src/main/resources/com/auction/client/view/  # FXML layouts and CSS stylesheets
│       ├── styles/                # Stylesheets (auth.css, dashboard.css)
│       └── subview/               # Subview FXML layouts
```

---

## 4. Build Artifacts (.jar)

Packaging the project with Maven produces self-contained executable fat/shaded JARs:

* **Server JAR:** `server/target/server.jar`
* **Client JAR:** `client/target/client.jar`

---

## 5. Build & Run Instructions

You can run the application either from pre-built release JARs or by building from source.

### Option 1: Run from Pre-built JARs (No Build Required)

1. **Download:** Get `server.jar` and `client.jar` from [GitHub Releases](https://github.com/bqc2k7/auction-system-oop/releases) and place them in the same directory.
2. **Start the Server:** Open a terminal in that directory and run:
   ```bash
   java -jar server.jar
   ```
3. **Start the Client:** Open a **new terminal window** in the same directory and run:
   ```bash
   java -jar client.jar
   ```
   *(To simulate multiple concurrent users, open additional terminals and run `java -jar client.jar` in each.)*

---

### Option 2: Build and Run from Source

#### Step 1: Compile and Package
From the repository root (where the root `pom.xml` is located), build the executable fat JARs:
```bash
mvn package -DskipTests
```
*(Run `mvn package` without `-DskipTests` to include Checkstyle validation and all unit/integration tests.)*

#### Step 2: Run Tests & Check JaCoCo Coverage

1. **Execute tests and generate JaCoCo reports:**
   ```bash
   mvn verify
   ```
   *(On Windows, if `mvn clean verify` fails due to a locked `target/` directory, run `mvn verify` directly.)*

2. **Print per-module and total line coverage (PowerShell):**
   > [!IMPORTANT]
   > The coverage summary snippet below uses PowerShell cmdlets (`Import-Csv`, `Measure-Object`) and must be run in **PowerShell** (not `cmd.exe` or Git Bash):
   ```powershell
   $globalMiss = 0; $globalCov = 0; Get-ChildItem -Filter jacoco.csv -Recurse | Where-Object { $_.Directory.Name -eq 'jacoco' } | ForEach-Object { $lines = Import-Csv $_.FullName; $miss = ($lines | Measure-Object -Property LINE_MISSED -Sum).Sum; $cov = ($lines | Measure-Object -Property LINE_COVERED -Sum).Sum; $tot = $miss + $cov; if ($tot -gt 0) { $pct = [math]::Round(($cov / $tot) * 100, 2); Write-Output "$($_.Directory.Parent.Parent.Parent.Name) Module Coverage: $pct% ($cov/$tot lines)"; $globalMiss += $miss; $globalCov += $cov } }; $globalTot = $globalMiss + $globalCov; if ($globalTot -gt 0) { $globalPct = [math]::Round(($globalCov / $globalTot) * 100, 2); Write-Output "----------------------------------------"; Write-Output "TOTAL PROJECT COVERAGE: $globalPct% ($globalCov/$globalTot lines)" }
   ```

   **Example output:**
   ```text
   client Module Coverage: 44.63% (1080/2420 lines)
   server Module Coverage: 84.00% (1003/1194 lines)
   shared Module Coverage: 88.58% (411/464 lines)
   ----------------------------------------
   TOTAL PROJECT COVERAGE: 61.16% (2494/4078 lines)
   ```

#### Step 3: Start the Server (Must Start First)
```bash
java -jar server/target/server.jar
```
Wait until the console prints: `Auction Server Is Ready At Port: 3080`.

#### Step 4: Start One or More Clients
> [!NOTE]
> The server runs continuously and blocks its terminal. Open a **new terminal** at the project root before launching the client.

```bash
java -jar client/target/client.jar
```

> [!TIP]
> **Testing concurrent bidding:** Open additional terminal windows at the project root and run `java -jar client/target/client.jar` in each window to log in as multiple users simultaneously.

---

## 6. Key Features

### Core System & Server
- [x] **Multi-threaded TCP/IP Socket Server** handling concurrent client connections safely.
- [x] **SHA-256 Password Hashing** on the server for account credentials.
- [x] **Single Active Session Enforcement** preventing simultaneous logins with the same account.
- [x] **Automated Auction Lifecycle Updates** refreshing auction statuses (`OPEN`, `RUNNING`, `FINISHED`, `CANCELED`, `PAID`) in real time.
- [x] **Persistent Storage** automatically saving and loading `users.dat`, `items.dat`, and `auctions.dat` via Java Serialization.
- [x] **Real-Time Push Notifications (Observer Pattern)** broadcasting bid updates, auction status changes, and outbid alerts to connected clients.
- [x] **Anti-Sniping Protection** automatically extending an auction's end time when a late bid arrives within the final threshold window.
- [x] **Interactive Price History Chart** visualizing bid progression for every role (Admin, Seller, Bidder).

### Seller Features
- [x] Account registration and login as a Seller.
- [x] Full item management (create, edit, delete) across `ART`, `ELECTRONICS`, and `VEHICLE` categories.
- [x] Auction scheduling (start time, duration, minimum bid step) and editing/deletion for `OPEN` auctions.

### Bidder Features
- [x] Account registration and login as a Bidder.
- [x] Real-time auction table with search and status filtering (`OPEN`, `RUNNING`, `FINISHED`, `CANCELED`, `PAID`).
- [x] Live manual bidding with server-side validation and self-outbid prevention.
- [x] **Automatic Proxy Bidding (Auto-bid)** with configurable maximum limits and outbid notifications.
- [x] Live bid history feed and personal bid history view.
- [x] Winner finalization and payment status tracking.

### Admin Features
- [x] User management dashboard with search and ban/unban controls (including instant forced logout for active sessions).
- [x] System-wide auction oversight, including canceling active or scheduled auctions.

---

## 7. Documentation & Demo

* **Project Report (PDF):** https://drive.google.com/drive/folders/1Jeri-kqYZsk1HLjEArjg-Utk3WbLQWFd?usp=sharing
* **Demo Video:** https://www.youtube.com/watch?v=SUDHw22KdhY
