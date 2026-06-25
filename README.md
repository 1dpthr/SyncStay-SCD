# SyncStay - Hostel Management & Roommate Matching System

A comprehensive web-based hostel management and roommate matching platform built with Spring Boot. SyncStay streamlines hostel administration, student accommodation, and intelligent roommate pairing for educational institutions.

![Java](https://img.shields.io/badge/Java-21-blue)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-green)
![MySQL](https://img.shields.io/badge/MySQL-8.4-orange)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)
![Maven](https://img.shields.io/badge/Maven-3.8.7-red)

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Quick Start](#quick-start)
- [Deployment](#deployment)
- [User Roles & Accounts](#user-roles--accounts)
- [Project Structure](#project-structure)
- [Testing](#testing)
- [Documentation](#documentation)
- [CI/CD](#cicd)
- [Contributing](#contributing)

## ✨ Features

### For Students
- **Roommate Matching**: Intelligent algorithm based on skills, preferences, and compatibility
- **Room Selection**: Browse and select available rooms with detailed information
- **Profile Management**: Update personal details, skills, and preferences
- **Booking System**: Request and manage hostel bookings
- **Inbox & Notifications**: Receive updates on requests and approvals
- **Reviews & Ratings**: Rate and review hostels and roommates

### For Owners
- **Hostel Management**: Register and manage multiple hostels
- **Room Management**: Add, update, and track room availability
- **Request Handling**: Review and process student booking requests
- **Dashboard**: Overview of occupancy, revenue, and requests
- **Payment Tracking**: Monitor payment records and history

### For Administrators
- **Platform Oversight**: Monitor all hostels, users, and transactions
- **Approval Workflows**: Review hostel registrations and owner accounts
- **Student Management**: View and manage student accounts
- **Payment Monitoring**: Oversee all payment transactions
- **System Configuration**: Manage platform settings and metadata

### For Super Admins
- **Full System Access**: Complete control over platform operations
- **User Management**: Block/unblock users, manage roles
- **Hostel Transfers**: Handle hostel ownership transfers
- **Warden Management**: Assign and manage wardens
- **System Analytics**: Platform-wide statistics and reports

## 🛠️ Tech Stack

### Backend
- **Framework**: Spring Boot 3.4.1
- **Language**: Java 21
- **Build Tool**: Maven 3.8.7
- **Database**: MySQL 8.4 (production), H2 (testing)
- **ORM**: Spring Data JPA / Hibernate
- **Architecture**: MVC (Model-View-Controller)

### Frontend
- **View Technology**: Server-side Java page rendering
- **Styling**: Custom CSS with theme support
- **JavaScript**: Vanilla JS for interactive features

### DevOps
- **Containerization**: Docker & Docker Compose
- **CI/CD**: GitHub Actions
- **Code Quality**: JaCoCo (85%+ coverage requirement)

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.8+
- Docker & Docker Compose
- MySQL 8.4 (optional, for production)

### Option 1: Docker Compose (Recommended)

```bash
# Clone the repository
git clone https://github.com/1dpthr/SyncStay-SCD.git
cd SyncStay-SCD

# Build and start all services
docker compose up -d --build

# View logs
docker compose logs -f

# Stop services
docker compose down
```

The application will be available at `http://localhost:8080`

### Option 2: Local Development

```bash
# Clone the repository
git clone https://github.com/1dpthr/SyncStay-SCD.git
cd SyncStay-SCD

# Build the project
mvn clean package -DskipTests

# Run with H2 (in-memory, no database setup needed)
mvn spring-boot:run

# Or run with MySQL profile
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Access the application at `http://localhost:8080`

## 🗄️ Database Configuration

### H2 (Default - Development)
- **Type**: In-memory database
- **Data Persistence**: Data clears on application restart
- **Use Case**: Development and testing
- **Activation**: Default profile (no configuration needed)

### MySQL (Production)
- **Type**: Persistent database
- **Data Persistence**: Data persists in Docker volume
- **Use Case**: Production deployment
- **Activation**: Set `SPRING_PROFILES_ACTIVE=mysql`

#### MySQL Connection Details
```properties
Host: localhost:3306
Database: syncstay
Username: syncstay
Password: syncstay
Root Password: root
```

## 👥 User Roles & Accounts

### Default Accounts

| Role | Email | Password | Description |
|------|-------|----------|-------------|
| Super Admin | `admin@syncstay.com` | `123456` | Full platform control |
| Owner | Sign up with `@owner.com` | - | Manage hostels |
| Warden | Sign up with `@warden.com` | - | Manage hostel operations |
| Student | Sign up with `@student.com` | - | Find accommodation |

### Registration Requirements

- **Owners**: Email with `@owner.com` domain
- **Wardens**: Email with `@warden.com` domain + gender
- **Students**: Email with `@student.com` domain + gender

## 📁 Project Structure

```
SyncStay-SCD/
├── src/main/java/com/mycompany/pbl/
│   ├── config/              # Configuration classes
│   ├── controller/          # MVC Controllers
│   ├── model/               # Entity models
│   ├── repository/          # Data access layer
│   ├── service/             # Business logic
│   ├── utility/             # Helper utilities
│   └── webview/             # View rendering
│       ├── admin/           # Admin pages
│       ├── auth/            # Authentication pages
│       ├── common/          # Shared components
│       ├── owner/           # Owner pages
│       ├── student/         # Student pages
│       └── superadmin/      # Super admin pages
├── src/main/resources/
│   ├── db/                  # SQL schemas and data
│   └── application.properties
├── src/test/                # Unit and integration tests
├── docs/uml/                # UML diagrams
├── Dockerfile               # Container configuration
├── docker-compose.yml       # Multi-container setup
└── pom.xml                  # Maven dependencies
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run with coverage report
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

**Test Coverage**: 85%+ line coverage required (enforced by JaCoCo)

### Test Categories
- **Unit Tests**: Model, utility, and service tests
- **Integration Tests**: Service layer integration
- **MVC Tests**: Controller and view rendering tests
- **Coverage Tests**: Comprehensive scenario testing

## 📚 Documentation

### SCD Documentation
- **[SCD.md](SCD.md)** - Complete Software Construction & Development mapping
- **[WORKFLOW.md](WORKFLOW.md)** - Development workflow and processes
- **[TODO.md](TODO.md)** - Project tasks and milestones

### UML Diagrams
- **[Class Diagram](docs/uml/class-diagram.puml)** - System architecture
- **[Use Case Diagram](docs/uml/use-case.puml)** - User interactions
- **[Sequence Diagrams](docs/uml/sequence-login.puml)** - Login flow
- **[Activity Diagrams](docs/uml/activity-assign-room.puml)** - Room assignment flow

### Additional Docs
- **[WEB.md](WEB.md)** - Web application details
- **[TODO_PROGRESS.md](TODO_PROGRESS.md)** - Progress tracking

## 🔄 CI/CD

GitHub Actions workflow configured at `.github/workflows/scd-ci.yml`:

- **Build**: Automated Maven build on push/PR
- **Test**: Run test suite with coverage
- **Quality Gates**: Enforce 85%+ code coverage
- **Docker Build**: Container image creation
- **Deploy**: Automated deployment (configure repository secrets)

## 🏗️ Architecture

### MVC Pattern
- **Model**: JPA entities in `model/` package
- **View**: Server-rendered HTML pages in `webview/`
- **Controller**: Request handlers in `controller/` package
- **Service**: Business logic in `service/` package
- **Repository**: Data access in `repository/` package

### Key Design Patterns
- **Repository Pattern**: Data access abstraction
- **Service Layer**: Business logic encapsulation
- **MVC Architecture**: Separation of concerns
- **Dependency Injection**: Spring IoC container

## 🔧 Configuration

### Application Properties
- **Development**: `src/main/resources/application.properties`
- **MySQL**: `src/main/resources/application-mysql.properties`
- **Testing**: `src/test/resources/application.properties`

### Environment Variables
```bash
SPRING_PROFILES_ACTIVE=mysql
SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/syncstay
SPRING_DATASOURCE_USERNAME=syncstay
SPRING_DATASOURCE_PASSWORD=syncstay
JAVA_OPTS="-Xmx512m"
```

## 📊 Database Schema

### Core Entities
- **User Management**: Student, OwnerAccount, AdminAccount
- **Hostel Management**: Building, Room, HostelReview
- **Booking System**: BookingStatus, PaymentRecord
- **Matching Engine**: RoommateRequest, RoommatePair, SkillRequest
- **Notifications**: AppNotification, InboxItem
- **Workflow**: HostelJoinRequest, HostelRegistrationRequest, UnblockRequest

### SQL Scripts
- `src/main/resources/db/schema-mysql.sql` - MySQL schema
- `src/main/resources/db/schema-h2.sql` - H2 schema
- `src/main/resources/db/data-demo.sql` - Sample data

## 🚢 Deployment

### Production Deployment

1. **Clone and Build**
```bash
git clone https://github.com/1dpthr/SyncStay-SCD.git
cd SyncStay-SCD
mvn clean package -DskipTests
```

2. **Docker Deployment**
```bash
docker compose up -d --build
```

3. **Verify Deployment**
```bash
docker compose ps
docker compose logs -f syncstay
```

4. **Access Application**
```
Web UI: http://localhost:8080
MySQL: localhost:3306
```

### Health Checks
- MySQL: `docker compose ps mysql` (should show "healthy")
- Application: Check logs for "Started SyncStayApplication"

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Guidelines
- Follow MVC architecture
- Maintain 85%+ test coverage
- Update documentation for new features
- Follow Java code conventions

## 📝 License

This project is part of the Software Construction & Development coursework.

## 👨‍💻 Author

**SyncStay SCD Team**
- GitHub: [@1dpthr](https://github.com/1dpthr)

## 🙏 Acknowledgments

- Spring Boot Team
- MySQL Team
- Docker Community
- Open Source Contributors

---

**Built with ❤️ for Software Construction & Development**

For detailed SCD mapping and methodology, see [SCD.md](SCD.md)