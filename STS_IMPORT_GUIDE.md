# How to Import into Spring Tool Suite (STS)

## Project Structure

This is now a **clean Maven project** suitable for STS:

```
backend/
├── pom.xml                 (Maven configuration)
└── src/
    └── main/
        ├── java/          (Java source code)
        │   └── com/volunteer/match/
        └── resources/     (Application properties & data)
```

## Import Steps in STS

### Method 1: Import Existing Maven Project (Recommended)

1. Open **Spring Tool Suite**
2. Go to **File → Import...**
3. Select **Maven → Existing Maven Projects**
4. Click **Next**
5. **Browse** to: `backend` folder
6. Click **Finish**

STS will automatically detect the project and set it up.

### Method 2: Import as Existing Project

1. Go to **File → Import...**
2. Select **General → Existing Projects into Workspace**
3. Select the `backend` folder
4. Click **Finish**

### Method 3: From Command Line

```bash
cd backend
mvn clean install
```

Then import into STS.

---

## Build & Run in STS

### Build Project
- **Right-click project → Run As → Maven Build**
- Goals: `clean package -DskipTests`

### Run Spring Boot App
- **Right-click project → Run As → Spring Boot App**
- Or right-click and select **Run As → Maven Build**
- Goals: `spring-boot:run`

---

## Project Details

| Property | Value |
|----------|-------|
| **Group ID** | com.volunteer |
| **Artifact ID** | social-impact-volunteer-platform-backend |
| **Version** | 0.0.1-SNAPSHOT |
| **Java Version** | 11 |
| **Spring Boot Version** | 2.7.0 |
| **Database** | H2 (In-Memory) |
| **Port** | 8085 (configured in application.properties) |

---

## Main Java Classes

- `VolunteerApplication.java` - Spring Boot entry point
- `VolunteerController.java` - REST API endpoints
- Entity classes: `User.java`, `Project.java`, `Application.java`, `Notification.java`
- Repository classes for database operations
- `MatchingService.java` - Business logic

---

## API Endpoints

Once running on port 8085:

- **GET** `/api/projects` - Get all projects
- **GET** `/api/users` - Get all users
- **POST** `/api/users` - Create user
- **POST** `/api/login` - User login
- **POST** `/api/projects/{projectId}/apply` - Volunteer applies to project

---

## Troubleshooting

### Maven Dependencies Not Downloaded
- Right-click project → **Maven → Download Sources**
- Or run: `mvn clean install`

### Java Version Issues
- Ensure Java 11+ is installed and set as project JDK
- Right-click project → **Properties → Java Build Path → Libraries**

### Port Already in Use
- Change port in: `backend/src/main/resources/application.properties`
- Change `server.port=8085` to a different port

---

## Optional: Frontend (React)

The frontend has been separated. To run separately:

```bash
cd ../frontend
npm install
npm start
```

Frontend runs on port 3000 and connects to backend on port 8085.
