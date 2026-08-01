-- liquibase formatted sql

-- changeset emerson:create-users-table
CREATE SEQUENCE IF NOT EXISTS seq_users
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE users (
    id BIGINT NOT NULL DEFAULT nextval('seq_users'),
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email_verified BOOLEAN NOT NULL DEFAULT false,
    verification_code VARCHAR(6),
    verification_code_expires_at TIMESTAMP,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP,
    accepted_terms BOOLEAN NOT NULL DEFAULT false,
    account_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_users PRIMARY KEY (id)
);

ALTER SEQUENCE seq_users OWNED BY users.id;
