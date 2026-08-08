-- liquibase formatted sql

-- changeset emerson:create-game-series-table
CREATE SEQUENCE IF NOT EXISTS seq_game_series
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE game_series (
    id BIGINT NOT NULL DEFAULT nextval('seq_game_series'),
    team_id BIGINT NOT NULL,
    day_of_week VARCHAR(20) NOT NULL,
    time TIME NOT NULL,
    end_time TIME NOT NULL,
    venue VARCHAR(150) NOT NULL,
    spots INTEGER NOT NULL,
    home_side_name VARCHAR(40) NOT NULL,
    home_side_color VARCHAR(20) NOT NULL,
    away_side_name VARCHAR(40) NOT NULL,
    away_side_color VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_game_series PRIMARY KEY (id),
    CONSTRAINT fk_game_series_team FOREIGN KEY (team_id) REFERENCES teams(id)
);

CREATE INDEX idx_game_series_team_id ON game_series(team_id);

ALTER SEQUENCE seq_game_series OWNED BY game_series.id;
