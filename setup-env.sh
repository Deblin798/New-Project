#!/bin/bash

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${BLUE}=== Creating .env files for all backends ===${NC}\n"

# Get Google OAuth credentials
echo -e "${YELLOW}You'll need Google OAuth credentials from: https://console.cloud.google.com/${NC}"
echo -e "${YELLOW}Leave blank to use placeholder values (you can edit later)${NC}\n"

read -p "Enter Google Client ID (or press Enter to skip): " GOOGLE_CLIENT_ID
read -p "Enter Google Client Secret (or press Enter to skip): " GOOGLE_CLIENT_SECRET

# Use defaults if empty
GOOGLE_CLIENT_ID=${GOOGLE_CLIENT_ID:-"your_google_client_id_here"}
GOOGLE_CLIENT_SECRET=${GOOGLE_CLIENT_SECRET:-"your_google_client_secret_here"}

# Get current username for database
DB_USER=$(whoami)

echo -e "\n${BLUE}Creating .env files...${NC}\n"

# Node.js backend
cat > backend-node/.env << EOF
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=authdb
DB_USER=$DB_USER
DB_PASSWORD=

# JWT Configuration
JWT_SECRET=your_super_secret_jwt_key_change_this_in_production_12345
JWT_EXPIRES_IN=7d

# Google OAuth
GOOGLE_CLIENT_ID=$GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET=$GOOGLE_CLIENT_SECRET
GOOGLE_REDIRECT_URI=http://localhost:3000/api/auth/google/callback

# Server Configuration
PORT=3000
NODE_ENV=development
FRONTEND_URL=http://localhost:5173

# CORS Configuration
CORS_ORIGIN=http://localhost:5173
EOF

echo -e "${GREEN}✓ Created backend-node/.env${NC}"

# Python backend
cat > backend-python/.env << EOF
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=authdb
DB_USER=$DB_USER
DB_PASSWORD=

# JWT Configuration
JWT_SECRET=your_super_secret_jwt_key_change_this_in_production_12345
JWT_ALGORITHM=HS256
JWT_EXPIRES_IN=604800

# Google OAuth
GOOGLE_CLIENT_ID=$GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET=$GOOGLE_CLIENT_SECRET
GOOGLE_REDIRECT_URI=http://localhost:8000/api/auth/google/callback

# Server Configuration
PORT=8000
ENVIRONMENT=development
FRONTEND_URL=http://localhost:5173

# CORS Configuration
CORS_ORIGIN=http://localhost:5173
EOF

echo -e "${GREEN}✓ Created backend-python/.env${NC}"

# Java backend
cat > backend-java/.env << EOF
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=authdb
DB_USER=$DB_USER
DB_PASSWORD=

# JWT Configuration
JWT_SECRET=your_super_secret_jwt_key_change_this_in_production_12345
JWT_EXPIRATION=604800000

# Google OAuth
GOOGLE_CLIENT_ID=$GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET=$GOOGLE_CLIENT_SECRET
GOOGLE_REDIRECT_URI=http://localhost:8080/api/auth/google/callback

# Server Configuration
SERVER_PORT=8080
SPRING_PROFILES_ACTIVE=dev
FRONTEND_URL=http://localhost:5173

# CORS Configuration
CORS_ORIGIN=http://localhost:5173
EOF

echo -e "${GREEN}✓ Created backend-java/.env${NC}"

echo -e "\n${GREEN}=== Done! ===${NC}"
echo -e "\n${YELLOW}Next steps:${NC}"
echo -e "1. Get Google OAuth credentials at: ${BLUE}https://console.cloud.google.com/${NC}"
echo -e "2. Update the .env files with your credentials"
echo -e "3. Choose a backend and run it:"
echo -e "   ${BLUE}Node.js:${NC}  cd backend-node && npm install && npm run dev"
echo -e "   ${BLUE}Python:${NC}   cd backend-python && pip install -r requirements.txt && uvicorn main:app --reload"
echo -e "   ${BLUE}Java:${NC}     cd backend-java && mvn spring-boot:run"
