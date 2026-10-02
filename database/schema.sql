CREATE DATABASE IF NOT EXISTS battleship_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE battleship_db;

DROP TABLE IF EXISTS shots;
DROP TABLE IF EXISTS ships;
DROP TABLE IF EXISTS games;
DROP TABLE IF EXISTS players;

CREATE TABLE players (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE games (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player1_id INT NOT NULL,
    player2_id INT NOT NULL,
    winner_id INT NULL,
    total_turns INT DEFAULT 0,
    status ENUM('setup', 'playing', 'finished') DEFAULT 'setup',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMP NULL,
    FOREIGN KEY (player1_id) REFERENCES players(id),
    FOREIGN KEY (player2_id) REFERENCES players(id),
    FOREIGN KEY (winner_id) REFERENCES players(id)
);

CREATE TABLE ships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT NOT NULL,
    player_id INT NOT NULL,
    ship_name VARCHAR(100) NOT NULL,
    start_row INT NOT NULL,
    start_col INT NOT NULL,
    direction ENUM('up', 'right', 'down', 'left') NOT NULL,
    size INT NOT NULL, -- онгоцны эзлэх нүдний тоо
    status ENUM('active', 'damaged', 'sunk') DEFAULT 'active',
    FOREIGN KEY (game_id) REFERENCES games(id),
    FOREIGN KEY (player_id) REFERENCES players(id)
);

CREATE TABLE shots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    game_id INT NOT NULL,
    shooter_id INT NOT NULL,
    target_player_id INT NOT NULL,
    row_index INT NOT NULL,
    col_index INT NOT NULL,
    result ENUM('miss', 'hit', 'sunk') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (game_id) REFERENCES games(id),
    FOREIGN KEY (shooter_id) REFERENCES players(id),
    FOREIGN KEY (target_player_id) REFERENCES players(id),
    UNIQUE KEY uniq_shot (game_id, shooter_id, target_player_id, row_index, col_index)
);

-- ---------------------------------------------------------------
-- Хуучин (10x10, horizontal/vertical) DB-ээс шинэчлэх ALTER:
-- ALTER TABLE ships MODIFY direction ENUM('up','right','down','left') NOT NULL;
-- UPDATE ships SET direction = 'right' WHERE direction = 'horizontal';
-- UPDATE ships SET direction = 'down'  WHERE direction = 'vertical';
-- Тэмдэглэл: талбар 11x11 болсон тул row_index / col_index утга 0..10.
-- ---------------------------------------------------------------
