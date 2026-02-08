# Python Backend with Google OAuth

## Requirements

- Python 3.12 (Python 3.14+ not supported yet due to package compatibility)
- PostgreSQL 15+

## Setup

1. Install Python 3.12 (if not already installed):
```bash
# macOS
brew install python@3.12

# Verify installation
python3.12 --version
```

2. Create virtual environment with Python 3.12:
```bash
python3.12 -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
```

3. Install dependencies:
```bash
pip install --upgrade pip
pip install -r requirements.txt
```

4. Create `.env` file (copy from `.env.example`)

5. Run the server:
```bash
# Development
uvicorn main:app --reload --port 8000

# Production
python main.py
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

## Troubleshooting

### Package Installation Issues

If you encounter issues with `psycopg2-binary` or `pydantic-core` compilation:
- Ensure you're using Python 3.12 (not 3.14+)
- Make sure PostgreSQL is installed: `brew install postgresql@15`
- Add PostgreSQL to PATH: `export PATH="/usr/local/opt/postgresql@15/bin:$PATH"`
