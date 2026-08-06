-- liquibase formatted sql

-- changeset emerson:create-teams-table
CREATE SEQUENCE IF NOT EXISTS seq_teams
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE teams (
    id BIGINT NOT NULL DEFAULT nextval('seq_teams'),
    name VARCHAR(100) NOT NULL,
    crest_url VARCHAR(500),
    crest_shape VARCHAR(20),
    foundation_date DATE,
    city VARCHAR(100),
    description VARCHAR(280),
    home_field VARCHAR(150),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_teams PRIMARY KEY (id)
);

ALTER SEQUENCE seq_teams OWNED BY teams.id;
