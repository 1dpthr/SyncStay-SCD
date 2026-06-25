# SyncStay — Java Web Application

Browser-based hostel management and roommate matching (SyncStay spec), built with **Spring Boot 3** + **Thymeleaf**. Existing domain models (`Student`, `Room`, `Building`, `RoommateMatchingEngine`, file storage) are reused from the original PBL project.

## Run

```bash
cd /home/jutt-saab/5th_sem/SCD/project/pbl
mvn spring-boot:run
```

Open **http://localhost:8080** — splash (~3s) → login.

Package and run JAR:

```bash
mvn package -DskipTests
java -jar target/pbl-1.0-SNAPSHOT.jar
```

## Demo accounts

| Role    | Email                 | Password   |
|---------|-----------------------|------------|
| Owner   | owner@hostel.com      | 123456     |
| Admin   | example@admin.com     | 123456     |
| Student | ali@student.com       | password   |
| Student | sara@student.com      | password   |

- Owner signup is disabled (hardcoded owner only).
- Student signup: only `*@student.com` at `/signup`.

## Main URLs

| Role    | Dashboard              |
|---------|------------------------|
| Owner   | `/owner/dashboard`     |
| Admin   | `/admin/dashboard`     |
| Student | `/student/home`        |

Student tabs: Home, Rooms, Roommates, Skills, Notifications, Profile (bottom nav).

## Business flow

1. **Owner** — create hostel (`/owner/hostels/add`); approve admin assignment requests on dashboard.
2. **Admin** — request unassigned hostels (`/admin/hostel-requests`); approve student join requests (`/admin/requests`); assign rooms; verify payments.
3. **Student** — complete profile → browse gender-matched hostels → join request → roommate matching (≥75%, same hostel when booked) → room assign → accept → payment → confirmed.

Blocked students: `/blocked` (after leaving assigned room).

## Data persistence

No database — **plain text files** under `data/` in the project folder:

| File | Contents |
|------|-------------------|
| `students.txt` | Login, profile, assigned room ID, payment |
| `rooms.txt` | Rooms, occupancy, status |
| `buildings.txt` | Hostels, admin assignment, Boys/Girls type |
| `hostel_join_requests.txt` | Student join + admin→owner requests |
| `building_requests.txt` | Admin hostel requests (owner approve) |
| `admins.txt` | Admin accounts |
| `requests.txt` | Roommate requests |
| `skill_requests.txt` | Skill share requests |

When admin or student data changes (approve, assign room, save profile), `AppStateService` updates memory and writes to these files (`LocalDataStore` / `Files.write`). On restart, `@PostConstruct` reloads from disk.

**Note:** Notifications and booking steps (ASSIGNED/PAID) are mostly in memory; **assigned room** is saved in `students.txt`. Join **BOOKED** status is stored in `hostel_join_requests.txt`.

## Legacy Swing UI

The old desktop app (`Main.java` / `AppFrame`) is still in the repo but **not** used by the web app. Entry point for web: `com.mycompany.pbl.SyncStayApplication`.
