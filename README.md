# Full-Stack Authentication Project

A complete authentication system with email/password and Google OAuth, featuring:
- React + TypeScript frontend
- Three backend implementations: Node.js, Java (Spring Boot), and Python (FastAPI)
- PostgreSQL database
- JWT authentication

## Project Structure

```
.
├── frontend/              # React + TypeScript + Vite
├── backend-node/          # Node.js + Express backend
├── backend-java/          # Java + Spring Boot backend
├── backend-python/        # Python + FastAPI backend
└── setup-env.sh          # Environment setup script
```

## Quick Start

### 1. Database Setup

```bash
# Install PostgreSQL
brew install postgresql@15

# Start PostgreSQL service
brew services start postgresql@15

# Create database
psql postgres -c "CREATE DATABASE authdb;"

# Run schema
psql authdb -f database-schema.sql
```

### 2. Configure Environment Variables

```bash
# Run setup script to create .env files for all backends
chmod +x setup-env.sh
./setup-env.sh
```

Then edit each backend's `.env` file with your actual values:
- Database credentials
- JWT secret
- Google OAuth credentials (Client ID, Client Secret)

### 3. Google OAuth Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable Google+ API
4. Create OAuth 2.0 credentials
5. Add authorized redirect URIs:
   - `http://localhost:3000/api/auth/google/callback` (Node.js)
   - `http://localhost:8080/api/auth/google/callback` (Java)
   - `http://localhost:8000/api/auth/google/callback` (Python)
6. Add authorized JavaScript origins:
   - `http://localhost:5173` (Frontend)

### 4. Run the Project

#### Frontend
```bash
cd frontend
npm install
npm run dev
# Runs on http://localhost:5173
```

#### Backend - Choose One

**Node.js (Port 3000)**
```bash
cd backend-node
npm install
npm run dev
```

**Java (Port 8080)**
```bash
cd backend-java
# Ensure Java 17+ is installed
mvn clean install
mvn spring-boot:run
```

**Python (Port 8000)**
```bash
cd backend-python
# Use Python 3.12 (3.14+ not supported yet)
python3.12 -m venv venv
source venv/bin/activate
pip install --upgrade pip
pip install -r requirements.txt
uvicorn main:app --reload --port 8000
```

## Switching Backends

Update `frontend/.env` to point to the desired backend:

```bash
# For Node.js
VITE_API_URL=http://localhost:3000

# For Java
VITE_API_URL=http://localhost:8080

# For Python
VITE_API_URL=http://localhost:8000
```

**Important:** Restart the frontend after changing `.env` for changes to take effect.

## API Endpoints

All backends implement the same API:

- `POST /api/auth/signup` - Sign up with email/password
- `POST /api/auth/signin` - Sign in with email/password
- `GET /api/auth/google` - Get Google OAuth URL
- `GET /api/auth/google/callback` - Google OAuth callback
- `GET /api/auth/me` - Get current user (requires JWT token)
- `GET /health` - Health check

## Features

- ✅ Email/password authentication with bcrypt hashing
- ✅ Google OAuth 2.0 integration
- ✅ JWT token-based authentication
- ✅ Protected routes
- ✅ User profile with Google profile picture
- ✅ PostgreSQL database with proper schema
- ✅ CORS enabled for frontend-backend communication
- ✅ Three identical backend implementations

## Tech Stack

### Frontend
- React 18
- TypeScript
- Vite
- React Router v7
- Axios
- TailwindCSS
- Sonner (toast notifications)

### Backend
- **Node.js**: Express, pg, bcryptjs, jsonwebtoken, axios
- **Java**: Spring Boot, Spring Security, PostgreSQL Driver, JJWT
- **Python**: FastAPI, psycopg2, passlib, python-jose, httpx

### Database
- PostgreSQL 15+

## Troubleshooting

### Python Backend Package Issues
If you encounter compilation errors with `psycopg2-binary` or `pydantic-core`:
- Use Python 3.12 (not 3.14+)
- Install PostgreSQL: `brew install postgresql@15`
- Add to PATH: `export PATH="/usr/local/opt/postgresql@15/bin:$PATH"`

### Java Backend Build Issues
- Ensure Java 17+ is installed: `java -version`
- Use the correct JJWT API: `.parser()` instead of `.parserBuilder()`

### Frontend Not Connecting
- Check that the backend is running on the expected port
- Verify `frontend/.env` has the correct `VITE_API_URL`
- Restart the frontend after changing `.env`

### Google OAuth Not Working
- Verify all three callback URIs are added in Google Cloud Console
- Check that redirect URI matches exactly (no trailing slashes)
- Ensure `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` are set correctly

## License

MIT
