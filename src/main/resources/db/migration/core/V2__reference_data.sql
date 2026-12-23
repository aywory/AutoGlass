INSERT INTO suppliers (name) VALUES
    ('Автостекло-Дон'),
    ('СтеклоСервис'),
    ('Прайм Гласс'),
    ('ЮгАвтостекло'),
    ('АвтоКомплект');

INSERT INTO glass_types (name) VALUES
    ('Многослойное'),
    ('Закалённое'),
    ('Акустическое многослойное'),
    ('Атермальное многослойное'),
    ('Многослойное с обогревом');

INSERT INTO car_models (make, model, body_type, year_from, year_to) VALUES
    ('Toyota', 'Camry XV70', 'седан', 2017, 2020),
    ('Toyota', 'Camry XV70', 'седан', 2021, 2023),
    ('Volkswagen', 'Golf VII', 'хэтчбек', 2012, 2019),
    ('Kia', 'Rio IV', 'седан', 2017, 2022),
    ('Lada', 'Vesta', 'седан', 2015, 2022),
    ('Skoda', 'Octavia A7', 'лифтбэк', 2013, 2020),
    ('Hyundai', 'Solaris II', 'седан', 2017, 2022),
    ('Renault', 'Logan II', 'седан', 2014, 2022);
