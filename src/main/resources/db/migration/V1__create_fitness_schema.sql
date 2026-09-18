CREATE SEQUENCE IF NOT EXISTS users_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS workout_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS media_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE IF NOT EXISTS refresh_token_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE users (
    id BIGINT DEFAULT nextval('users_seq') PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE refresh_token (
    id BIGINT DEFAULT nextval('refresh_token_seq') PRIMARY KEY,
    token VARCHAR(500) UNIQUE,
    expiry_date TIMESTAMP WITH TIME ZONE,
    user_id BIGINT,
    CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE workout (
    id BIGINT DEFAULT nextval('workout_seq') PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    type VARCHAR(255) NOT NULL,
    date DATE NOT NULL,
    duration INT NOT NULL,
    calories INT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_workout_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE media (
    id BIGINT DEFAULT nextval('media_seq') PRIMARY KEY,
    file_name VARCHAR(255),
    file_path VARCHAR(1000),
    content_type VARCHAR(100),
    size BIGINT,
    uploaded_at TIMESTAMP,
    workout_id BIGINT,
    CONSTRAINT fk_media_workout FOREIGN KEY (workout_id) REFERENCES workout(id) ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_user ON refresh_token(user_id);
CREATE INDEX idx_workout_user ON workout(user_id);
CREATE INDEX idx_media_workout ON media(workout_id);