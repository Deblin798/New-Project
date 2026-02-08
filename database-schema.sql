-- Database schema for authentication system
-- PostgreSQL 15+

-- Drop existing tables if they exist (for clean setup)
DROP TABLE IF EXISTS users CASCADE;

-- Users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255),
    google_id VARCHAR(255) UNIQUE,
    name VARCHAR(255),
    picture TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for better query performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_google_id ON users(google_id);

-- Comments
COMMENT ON TABLE users IS 'User accounts with email/password and Google OAuth support';
COMMENT ON COLUMN users.email IS 'User email address (unique)';
COMMENT ON COLUMN users.password_hash IS 'Bcrypt hashed password (null for Google OAuth users)';
COMMENT ON COLUMN users.google_id IS 'Google OAuth user ID (null for email/password users)';
COMMENT ON COLUMN users.name IS 'User full name (from Google profile or user input)';
COMMENT ON COLUMN users.picture IS 'Profile picture URL (from Google profile)';
COMMENT ON COLUMN users.created_at IS 'Account creation timestamp';
