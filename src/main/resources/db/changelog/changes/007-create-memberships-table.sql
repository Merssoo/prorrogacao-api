-- liquibase formatted sql

-- changeset emerson:create-memberships-table
CREATE SEQUENCE IF NOT EXISTS seq_memberships
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE memberships (
    id BIGINT NOT NULL DEFAULT nextval('seq_memberships'),
    team_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(20) NOT NULL,
    type VARCHAR(20),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_memberships PRIMARY KEY (id),
    CONSTRAINT uq_memberships_user_team UNIQUE (user_id, team_id),
    CONSTRAINT fk_memberships_team FOREIGN KEY (team_id) REFERENCES teams(id),
    CONSTRAINT fk_memberships_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_memberships_user_id ON memberships(user_id);
CREATE INDEX idx_memberships_team_id ON memberships(team_id);

ALTER SEQUENCE seq_memberships OWNED BY memberships.id;
