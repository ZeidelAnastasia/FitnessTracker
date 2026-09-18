INSERT INTO users (username, password)
VALUES
    ('alex_fit', '$2a$10$w81V7jG755t79gB3tXk8ve0t3.7XmSskzQy/0V7oQ06lUv68G.W.C'),
    ('kate_sport', '$2a$10$w81V7jG755t79gB3tXk8ve0t3.7XmSskzQy/0V7oQ06lUv68G.W.C')
ON CONFLICT (username) DO NOTHING;

INSERT INTO workout (title, type, duration, calories, date, user_id)
VALUES
    (
        'Morning Running',
        'RUNNING',
        45,
        420,
        CURRENT_DATE,
        (SELECT id FROM users WHERE username = 'alex_fit')
    ),
    (
        'Cardio Training',
        'CARDIO',
        30,
        250,
        CURRENT_DATE,
        (SELECT id FROM users WHERE username = 'alex_fit')
    ),
    (
        'Yoga Session',
        'YOGA',
        60,
        180,
        CURRENT_DATE,
        (SELECT id FROM users WHERE username = 'kate_sport')
    );