-- liquibase formatted sql

-- changeset emerson:create-refresh-tokens-table
CREATE SEQUENCE IF NOT EXISTS seq_refresh_tokens
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL DEFAULT nextval('seq_refresh_tokens'),
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    expiry_date TIMESTAMP NOT NULL,
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id)
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);

ALTER SEQUENCE seq_refresh_tokens OWNED BY refresh_tokens.id;
