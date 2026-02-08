# Java Spring Boot Backend with Google OAuth

## Setup

1. Make sure you have Java 17+ installed:
```bash
java -version
```

2. Install dependencies:
```bash
mvn clean install
```

3. Create `.env` file (copy from `.env.example`)

4. Run the server:
```bash
# Development
mvn spring-boot:run

# Or build and run JAR
mvn clean package
java -jar target/backend-java-1.0.0.jar
```

## API Endpoints

- `POST /api/auth/signup` - Sign up with email/password
- `POST /api/auth/signin` - Sign in with email/password
- `GET /api/auth/google` - Get Google OAuth URL
- `GET /api/auth/google/callback` - Google OAuth callback
- `GET /api/auth/me` - Get current user (requires auth token)
- `GET /health` - Health check

## Environment Variables

See `.env.example` for required variables.

## Build

```bash
mvn clean package
```

The JAR file will be in `target/` directory.
