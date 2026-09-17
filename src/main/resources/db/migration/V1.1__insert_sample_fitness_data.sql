INSERT INTO users (username, email)
VALUES
    ('alex_fit', 'alex@example.com'),
    ('kate_sport', 'kate@example.com');

INSERT INTO workout (user_id, title, duration_minutes, calories_burned, workout_date)
VALUES
    (1, 'Morning Running', 45, 420, CURRENT_DATE),
    (1, 'Cardio Training', 30, 250, CURRENT_DATE),
    (2, 'Yoga Session', 60, 180, CURRENT_DATE);