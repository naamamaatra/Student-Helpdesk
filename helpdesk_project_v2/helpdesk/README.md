# Campus Online Help Desk — CLI Java Application

A fully functional, CLI-based Help Desk system for a campus, built with
**Java Collections** (no database required).

## Quick Start

```bash
# Compile
javac -d out $(find src -name "*.java")

# Run from compiled classes
java -cp out helpdesk.Main

# Or run the pre-built JAR
java -jar HelpDesk.jar
```

## Demo Accounts (pre-seeded)

| Username  | Password  | Role    |
|-----------|-----------|---------|
| admin     | admin123  | Admin   |
| staff1    | staff123  | Staff   |
| staff2    | staff123  | Staff   |
| student1  | pass123   | Student |
| student2  | pass123   | Student |
| student3  | pass123   | Student |

## Project Structure

```
src/helpdesk/
├── Main.java                   ← Entry point
├── model/
│   ├── User.java               ← User entity (Student / Staff / Admin)
│   ├── Ticket.java             ← Ticket entity with Status, Priority, Category enums
│   └── Comment.java            ← Comment on a ticket
├── service/
│   ├── UserService.java        ← Login, registration, password change
│   └── TicketService.java      ← Full CRUD + assignment + stats
├── ui/
│   ├── LoginScreen.java        ← Login & registration screen
│   ├── StudentMenu.java        ← Student portal
│   ├── StaffMenu.java          ← Staff portal
│   └── AdminMenu.java          ← Admin portal with dashboard
└── util/
    ├── DataStore.java          ← Singleton in-memory store (HashMap + ArrayList)
    └── Console.java            ← Styled CLI output helpers
```

## Features

### Student
- Raise tickets (title, description, priority, category)
- View own tickets
- View ticket details and staff responses (comments)
- Add comments to own tickets
- Search own tickets by keyword
- Change password

### Staff
- View all open tickets
- View tickets assigned to self
- Update ticket status
- Add responses / comments
- Filter by category
- Search all tickets

### Admin
- Live dashboard with bar charts (by status / priority / category)
- View, filter, and search all tickets
- Assign tickets to staff
- Update status and priority
- Manage users (list, add staff accounts)

## Data Model

```
User           Ticket
────────       ──────────────────
username  ─→  raisedBy (FK)
              assignedTo (FK)
              status: OPEN | IN_PROGRESS | RESOLVED | CLOSED
              priority: LOW | MEDIUM | HIGH | URGENT
              category: IT_SUPPORT | LIBRARY | HOSTEL |
                        ACADEMICS | CANTEEN | TRANSPORT | OTHER
              comments: List<Comment>
```

## Collections Used

| Collection       | Used For                          |
|------------------|-----------------------------------|
| `LinkedHashMap`  | User store, Ticket store          |
| `ArrayList`      | Filtered result lists, Comments   |
| `Map` (stats)    | countByStatus / Priority / Category |
