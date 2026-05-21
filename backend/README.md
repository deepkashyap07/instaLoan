# InstaLoan Backend

Spring Boot API for authentication, loan applications, admin review, document uploads, notifications, and AI risk integration.

## Requirements

- Java 21
- MongoDB Atlas or local MongoDB
- AI service running on port `8000`

## Setup

1. Open this service folder:

```bash
cd backend
```

2. Configure environment variables. At minimum, set:

```bash
export MONGODB_URI="your-mongodb-connection-string"
export JWT_SECRET="change-this-to-a-long-random-secret"
export AI_SERVICE_URL="http://localhost:8000"
export FRONTEND_URL="http://localhost:5173"
```

Optional admin seed values:

```bash
export ADMIN_NAME="InstaLoan Admin"
export ADMIN_EMAIL="admin@instaloan.local"
export ADMIN_PASSWORD="admin123"
```

3. Make sure `src/main/resources/application.properties` reads the Mongo URI from the environment:

```properties
spring.data.mongodb.uri=${MONGODB_URI}
```

4. Start the backend:

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

## Useful Commands

Compile:

```bash
./mvnw -DskipTests compile
```

Run tests:

```bash
./mvnw test
```

## Main APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/loans`
- `GET /api/loans/my`
- `GET /api/loans/{id}`
- `POST /api/loans/{loanId}/documents`
- `GET /api/loans/{loanId}/documents`
- `GET /api/admin/loans?page=0&size=10`
- `PATCH /api/admin/loans/{id}/approve`
- `PATCH /api/admin/loans/{id}/reject`
- `GET /api/notifications`

## Deployment

For Render, use:

```text
Root Directory: backend
Build Command: ./mvnw -DskipTests package
Start Command: java -jar target/backend-0.0.1-SNAPSHOT.jar
```

Set environment variables:

```env
JAVA_VERSION=21
MONGODB_URI=your-mongodb-atlas-uri
JWT_SECRET=your-long-random-secret
AI_SERVICE_URL=https://your-ai-service.onrender.com
FRONTEND_URL=https://your-vercel-app.vercel.app
ADMIN_EMAIL=admin@instaloan.local
ADMIN_PASSWORD=use-a-strong-password
```

## Notes

- Uploaded files are stored in `uploads/` by default and are ignored by Git.
- Do not commit real MongoDB credentials or JWT secrets.
- Restart this service after changing environment variables.
