# Food Saver Backend

## Getting Started

This Spring Boot service expects a MySQL database named `food_waste_db` by default.

1. Copy `.env.example` to `.env`.
2. Update `.env` with your local database credentials.
3. Export or load the values before starting the application:

```properties
DB_URL=jdbc:mysql://localhost:3306/food_waste_db
DB_USERNAME=root
DB_PASSWORD=your_password_here
```

The application also provides local fallback values in `src/main/resources/application.properties`, but the fallback password is intentionally not a real credential.

Run the backend from this folder:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```
