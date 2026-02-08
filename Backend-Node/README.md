# Node.js Backend with Google OAuth

## Setup

1. Install dependencies:
```bash
npm install
```

2. Create `.env` file (copy from `.env.example`)

3. Run the server:
```bash
# Development
npm run dev

# Production
npm start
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
