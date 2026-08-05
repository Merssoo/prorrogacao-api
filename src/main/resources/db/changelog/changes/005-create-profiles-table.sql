-- liquibase formatted sql

-- changeset emerson:create-profiles-table
CREATE SEQUENCE IF NOT EXISTS seq_profiles
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE profiles (
    id BIGINT NOT NULL DEFAULT nextval('seq_profiles'),
    user_id BIGINT NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    position VARCHAR(20) NOT NULL,
    secondary_position VARCHAR(20),
    dominant_foot VARCHAR(20) NOT NULL,
    photo_url VARCHAR(500),
    birth_date DATE,
    preferred_jersey_number INT,
    attack_rating INT,
    defense_rating INT,
    physical_rating INT,
    skill_rating INT,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_profiles PRIMARY KEY (id),
    CONSTRAINT uq_profiles_user_id UNIQUE (user_id),
    CONSTRAINT fk_profiles_user FOREIGN KEY (user_id) REFERENCES users(id)
);

ALTER SEQUENCE seq_profiles OWNED BY profiles.id;
