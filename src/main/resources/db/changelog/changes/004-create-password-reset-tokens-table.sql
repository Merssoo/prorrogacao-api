-- liquibase formatted sql

-- changeset emerson:create-password-reset-tokens-table
CREATE SEQUENCE IF NOT EXISTS seq_password_reset_tokens
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL DEFAULT nextval('seq_password_reset_tokens'),
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users(id),
    expiry_date TIMESTAMP NOT NULL,
    CONSTRAINT pk_password_reset_tokens PRIMARY KEY (id)
);

ALTER SEQUENCE seq_password_reset_tokens OWNED BY password_reset_tokens.id;
