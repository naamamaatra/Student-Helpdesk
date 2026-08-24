# Campus Online Help Desk — System Architecture & Explanation

The **Campus Online Help Desk** is a command-line interface (CLI) application written in Java. It allows students, staff, and administrators to submit, track, assign, and resolve campus-related support tickets (such as IT, library, hostel, canteen, and academic issues).

Instead of relying on an external SQL/NoSQL database, the system runs entirely in memory using **Java Collections**, maintaining state across a single session.

---

## 1. Project Architecture

The codebase follows a clean, decoupled **Layered (3-Tier) Architecture** to separate concern logic from display code.

```mermaid
graph TD
    Main[Main Entry Point] --> UI[UI Layer]
    UI --> Service[Service Layer]
    Service --> DataStore[DataStore - InMemory Database]
    DataStore --> Models[Model Entities]
```

### [UI Layer](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/ui)
Handles all console print statements, input reading, menu loops, and user validation.
- [LoginScreen.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/ui/LoginScreen.java): Handles student self-registration and credential validation.
- [StudentMenu.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/ui/StudentMenu.java): Portal containing features dedicated to student actions.
- [StaffMenu.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/ui/StaffMenu.java): Portal containing ticket management tools for staff.
- [AdminMenu.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/ui/AdminMenu.java): Core dashboard containing system-wide actions and database queries.

### [Service Layer](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/service)
Acts as the intermediary containing business logic, searching, filters, and statistics calculation.
- [UserService.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/service/UserService.java): Manages user logging in, checking credentials, changing passwords, and creating staff members.
- [TicketService.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/service/TicketService.java): Handles CRUD logic, searches, assignments, and compiles aggregations for charts.

### [Model Layer](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/model)
Defines the structure of the data objects used throughout the program.
- [User.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/model/User.java): Stores username, password, full name, email, and role (`STUDENT`, `STAFF`, `ADMIN`).
- [Ticket.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/model/Ticket.java): Stores ticket ID, title, description, category, status, priority, creators, assignees, and comments.
- [Comment.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/model/Comment.java): Represents single feedback entries made within ticket tickets.

### [Utility & Data Store Layer](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/util)
- [DataStore.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/util/DataStore.java): A thread-safe Singleton class serving as the mock database. Seeds starting data (default users, tickets) upon initialization.
- [Console.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/util/Console.java): Common utility methods for parsing menu selections, reading typed lines securely, adding colored CLI outputs (ANSI escape codes), and pausing flow.

---

## 2. Key Java Collections Used

The app utilizes specialized collections to manage in-memory data efficiently:

| Collection Type | Java Class | Used For | Rationale |
| :--- | :--- | :--- | :--- |
| **Map** | `LinkedHashMap<String, User>` | User Database | Quick $O(1)$ lookups by username while maintaining insertion order for listings. |
| **Map** | `LinkedHashMap<Integer, Ticket>` | Ticket Database | Rapid retrieval of tickets using their unique numeric ID. |
| **List** | `ArrayList<Comment>` | Ticket Conversation | Holds comment logs in chronological order. Easy appending of new comments. |
| **List** | `ArrayList<Ticket>` | Search & Filtering | Dynamically gathers matching subsets of tickets during keyword searches or category filtering. |
| **Map** | `LinkedHashMap<Enum, Long>` | Admin Statistics | Aggregates counts of tickets by status, priority, and category to draw ASCII bar charts on the dashboard. |

---

## 3. User Role & Feature Matrix

Depending on who logs in, the menu adjusts to present different choices:

```
                  ┌──────────────────────┐
                  │      LoginScreen     │
                  └──────────┬───────────┘
                             │
            ┌────────────────┼────────────────┐
            ▼                ▼                ▼
     [ STUDENT ]         [ STAFF ]        [ ADMIN ]
  ┌─────────────────┐ ┌───────────────┐ ┌───────────────────┐
  │ - Raise Ticket  │ │ - View Open   │ │ - Live Dashboard  │
  │ - Own Tickets   │ │ - Assigned    │ │ - Reassign Staff  │
  │ - Search/Comment│ │ - Comments    │ │ - Manage Users    │
  └─────────────────┘ └───────────────┘ └───────────────────┘
```

### 👤 Student Features
- **Raise Ticket**: Fill out title, description, and assign severity (`LOW`, `MEDIUM`, `HIGH`, `URGENT`) and department category (`IT_SUPPORT`, `LIBRARY`, `HOSTEL`, `ACADEMICS`, `CANTEEN`, `TRANSPORT`, `OTHER`).
- **Track Status**: View status updates (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`).
- **Post Comments**: Have a back-and-forth discussion on the ticket with resolving staff.
- **Search**: Filter down their own tickets using keywords.

### 💼 Staff Features
- **View Queue**: Look at all unassigned `OPEN` tickets or tickets specifically assigned to them.
- **Update Status**: Modify ticket progress as they work to resolve it.
- **Add Responses**: Post official replies to tickets.

### 🔑 Administrator Features
- **Graphical Dashboard**: Renders text-based horizontal bar charts showing breakdown statistics of all tickets:
  ```text
  Tickets by Status:
    OPEN            : ██████████████████    9
    IN_PROGRESS     : ████████              4
    RESOLVED        : ████                  2
  ```
- **Reassignment**: Manually route tickets to selected staff members.
- **User Administration**: View list of registered accounts and provision new staff credentials.

---

## 4. Entry Point & Lifecyle

The execution cycle begins inside [Main.java](file:///d:/Coding/ANUDIP%20PROJECT/helpdesk_project_v2/helpdesk/src/helpdesk/Main.java):

1. **Instantiation**: The `DataStore` initializes and seeds default users (such as `admin`, `staff1`, `student1`) and mock tickets.
2. **Main Loop**:
   - Renders the login selection.
   - Upon authentication, reads the user's `Role`.
   - Delegates control to the corresponding sub-menu handler class (`StudentMenu`, `StaffMenu`, or `AdminMenu`).
   - If a user logs out, they are returned back to the credential verification screen.
3. **Exit**: Gracefully terminates memory storage upon choosing the menu exit option.


## 5.  Run it from your Terminal
If you want to run it from your existing terminal without changing folders in the IDE, run these two commands in your terminal:

powershell
# 1. Compile all Java files into the output directory
javac -d helpdesk_project_v2/helpdesk/out (Get-ChildItem -Path helpdesk_project_v2/helpdesk/src -Filter *.java -Recurse | Select-Object -ExpandProperty FullName)
# 2. Run the class with its fully qualified package name (helpdesk.Main)
java -cp helpdesk_project_v2/helpdesk/out helpdesk.Main
# Run the pre-built JAR
java -jar helpdesk_project_v2/helpdesk/HelpDesk.jar

