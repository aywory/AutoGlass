INSERT INTO suppliers (name) VALUES ('Поставщик 01'), ('Поставщик 02'), ('Поставщик 03');

INSERT INTO car_models (make, model, body_type, year_from, year_to) VALUES
    ('Toyota', 'Camry XV70', 'седан', 2017, 2023),
    ('Volkswagen', 'Golf VII', 'хэтчбек', 2012, 2019),
    ('Kia', 'Rio IV', 'седан', 2017, 2022),
    ('Lada', 'Vesta', 'седан', 2015, NULL),
    ('Skoda', 'Octavia A7', 'лифтбэк', 2013, 2020),
    ('Hyundai', 'Solaris II', 'седан', 2017, 2022),
    ('Renault', 'Logan II', 'седан', 2014, 2022);

INSERT INTO glass_cards
    (euro_code, name, manufacturer, glass_type, location, configuration, price, published, supplier_id)
VALUES
    ('2468AGNBL', 'Лобовое Toyota Camry XV70', 'Pilkington', 'Многослойное', 'Лобовое', 'Обогрев, датчик дождя', 12400, true, 1),
    ('5301AGSMV', 'Лобовое VW Golf VII', 'AGC', 'Многослойное', 'Лобовое', '', 9800, true, 2),
    ('7208ACLV', 'Заднее Kia Rio IV', 'Guardian', 'Закалённое', 'Заднее', '', 6200, true, 2),
    ('4119BGSVZ', 'Боковое Lada Vesta', 'Бор', 'Закалённое', 'Боковое', '', 3100, false, 3),
    ('8012AGNCS', 'Лобовое Skoda Octavia A7', 'Pilkington', 'Многослойное', 'Лобовое', '', 10900, true, 1);

INSERT INTO glass_fitment (glass_id, model_id) VALUES (1,1), (2,2), (3,3), (4,4), (5,5);

INSERT INTO orders DEFAULT VALUES;
INSERT INTO order_items (order_id, glass_id, quantity, price) VALUES (1,1,1,12400);
