CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email TEXT NOT NULL UNIQUE,
                       password TEXT NOT NULL,
                       full_name TEXT NOT NULL,
                       phone TEXT,
                       role TEXT NOT NULL CHECK (role IN ('CLIENT', 'PROVIDER', 'ADMIN')),
                       is_verified BOOLEAN DEFAULT FALSE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);