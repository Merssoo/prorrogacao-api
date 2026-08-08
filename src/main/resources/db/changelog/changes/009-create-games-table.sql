-- liquibase formatted sql

-- changeset emerson:create-games-table
CREATE SEQUENCE IF NOT EXISTS seq_games
    INCREMENT 1
    START 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE TABLE games (
    id BIGINT NOT NULL DEFAULT nextval('seq_games'),
    team_id BIGINT NOT NULL,
    series_id BIGINT,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    date_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    venue VARCHAR(150) NOT NULL,
    spots INTEGER NOT NULL,
    opponent_name VARCHAR(100),
    home_side_name VARCHAR(40),
    home_side_color VARCHAR(20),
    away_side_name VARCHAR(40),
    away_side_color VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT pk_games PRIMARY KEY (id),
    CONSTRAINT fk_games_team FOREIGN KEY (team_id) REFERENCES teams(id),
    CONSTRAINT fk_games_series FOREIGN KEY (series_id) REFERENCES game_series(id)
);

CREATE INDEX idx_games_team_id ON games(team_id);
CREATE INDEX idx_games_team_id_date_time ON games(team_id, date_time);

ALTER SEQUENCE seq_games OWNED BY games.id;
