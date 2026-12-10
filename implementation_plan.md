# Java CLI Lost and Found Management System

A simple, robust, interactive Command Line Interface (CLI) application written in Java for managing "Lost and Found" items. It includes features for reporting lost/found items, searching, automatic matching, claiming, and local text-based file persistence.

## User Review Required

> [!NOTE]
> **No External Dependencies**: We will write the system using pure Java (Standard Edition) with standard libraries only, so that it can be compiled and executed directly using standard Java command line tools (`javac` and `java`) without needing Maven, Gradle, or external JSON libraries.

> [!IMPORTANT]
> **Data Persistence**: Data will be saved in a human-readable CSV format or a custom text format in the workspace folder (e.g., `lost_and_found_data.csv`) so that it persists between application runs.

## Proposed Architecture & Class Design

We will structure the application into clean, modular Java classes within a single package or default package:

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class LostAndFoundSystem {
        -List~Item~ items
        -List~Claim~ claims
        -final String DATA_FILE
        +reportLostItem()
        +reportFoundItem()
        +viewAllItems()
        +searchItems()
        +processClaim()
        +findMatches(Item item)
        +loadData()
        +saveData()
    }
    class Item {
        -String id
        -String type
        -String title
        -String description
        -String category
        -String date
        -String location
        -String contactInfo
        -String status
        +toCSV() String
        +fromCSV(String csvLine) Item
    }
    class Claim {
        -String claimId
        -String itemId
        -String claimantName
        -String claimantContact
        -String proofOfOwnership
        -String claimDate
        -String status
        +toCSV() String
        +fromCSV(String csvLine) Claim
    }
    class Matcher {
        +calculateMatchScore(Item item1, Item item2) double
    }
    LostAndFoundSystem *-- Item
    LostAndFoundSystem *-- Claim
    LostAndFoundSystem ..> Matcher
    Main ..> LostAndFoundSystem
```

### 1. Model Classes (`Item.java`, `Claim.java`)
- **`Item.java`**: Holds properties of a lost or found item.
  - Fields: `id` (UUID), `type` ("LOST" or "FOUND"), `title`, `description`, `category` (e.g. Electronics, Keys, Wallet, Documents, Clothing, Other), `date`, `location`, `contactInfo` (reporter name and details), `status` ("ACTIVE", "CLAIMED", "RESOLVED").
- **`Claim.java`**: Represents a claim made by someone claiming to be the owner of a found item.
  - Fields: `claimId`, `itemId` (reference to the found item), `claimantName`, `claimantContact`, `proofOfOwnership` (description of how they can prove ownership), `claimDate`, `status` ("PENDING", "APPROVED", "REJECTED").

### 2. Matcher Utility (`Matcher.java`)
- Computes matching score between a "LOST" item and a "FOUND" item.
- Score is calculated based on:
  - Exact category match (high weight).
  - Common keywords in titles and descriptions (using simple text token splitting and case-insensitive check).
  - Location similarity (keyword check).
- When a user reports a lost or found item, the system automatically checks for potential matches and displays them.

### 3. Application Core & UI (`LostAndFoundSystem.java`, `Main.java`)
- Handles console input/output with color highlights (using ANSI escape codes).
- Standard CRUD options:
  1. Report Lost Item
  2. Report Found Item
  3. Search / Filter Items (by Type, Category, Keyword, Status)
  4. View All Items (nicely formatted ASCII table)
  5. Process Claims (Claim a found item, Approve/Reject pending claims)
  6. Auto-match Suggestion Engine
  7. Exit & Save
- Persistence logic reads and writes data files at startup and shutdown.

---

## Proposed Changes

We will create the following Java source files in the workspace directory `c:\Users\himan\OneDrive\Desktop\New folder`:

### [Component: Core Engine & Models]
#### [NEW] [Item.java](file:///c:/Users/himan/OneDrive/Desktop/New%20folder/Item.java)
Defines the `Item` data model and CSV serialization/deserialization.

#### [NEW] [Claim.java](file:///c:/Users/himan/OneDrive/Desktop/New%20folder/Claim.java)
Defines the `Claim` data model and CSV serialization/deserialization.

#### [NEW] [Matcher.java](file:///c:/Users/himan/OneDrive/Desktop/New%20folder/Matcher.java)
Implements keyword-based matching algorithm to pair lost items with found items.

#### [NEW] [LostAndFoundSystem.java](file:///c:/Users/himan/OneDrive/Desktop/New%20folder/LostAndFoundSystem.java)
Contains core management logic, state lists, loading/saving data, and interactive CLI controller.

#### [NEW] [Main.java](file:///c:/Users/himan/OneDrive/Desktop/New%20folder/Main.java)
Application entry point that initializes `LostAndFoundSystem` and runs the CLI loop.

---

## Verification Plan

### Automated / Interactive Verification
- Compile all Java files with:
  ```cmd
  javac *.java
  ```
- Run the system with:
  ```cmd
  java Main
  ```
- We will verify features through manual interaction:
  1. Add a lost item (e.g. "Black leather wallet with credit cards", Location: "Central Park", Category: "Wallet").
  2. Add a found item (e.g. "Leather wallet, black, found near park bench", Location: "Central Park", Category: "Wallet").
  3. Verify that the auto-matcher reports a high-probability match between the two.
  4. Submit a claim for the found item.
  5. Approve the claim and verify status changes to "CLAIMED" / "RESOLVED".
  6. Exit the program, restart, and confirm all data is loaded correctly from the CSV database.
