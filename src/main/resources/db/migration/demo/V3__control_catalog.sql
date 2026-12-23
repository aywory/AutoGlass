INSERT INTO glass_cards
    (euro_code, name, manufacturer, glass_type_id, location, configuration, price, published, supplier_id)
VALUES
    ('2468AGNBL', 'Лобовое Toyota Camry XV70', 'Pilkington', 1, 'Лобовое', 'Датчик дождя', 12400.00, true, 1),
    ('5301AGSMV', 'Лобовое Volkswagen Golf VII', 'AGC', 1, 'Лобовое', 'Окно под VIN', 9800.00, true, 2),
    ('7208ACLV', 'Заднее Kia Rio IV', 'Guardian', 2, 'Заднее', 'Обогрев', 6200.00, true, 2),
    ('4119BGSVZ', 'Боковое Lada Vesta', 'Бор', 2, 'Боковое', 'Передняя левая дверь', 3100.00, false, 3),
    ('8012AGNCS', 'Лобовое Skoda Octavia A7', 'Pilkington', 1, 'Лобовое', 'Крепление зеркала', 10900.00, true, 1),
    ('7802AGNA', 'Лобовое Hyundai Solaris II', 'AGC', 3, 'Лобовое', 'Акустический слой', 13550.25, true, 4),
    ('3216ACRT', 'Лобовое Renault Logan II', 'XYG', 4, 'Лобовое', 'Атермальное покрытие', 10650.75, false, 5),
    ('2470AGNH', 'Лобовое Toyota Camry XV70 с обогревом', 'NordGlass', 5, 'Лобовое', 'Обогрев зоны щёток', 15500.00, true, 1);

INSERT INTO glass_fitment (glass_id, model_id)
SELECT c.id, v.model_id
FROM (VALUES
    ('2468AGNBL', 1),
    ('2468AGNBL', 2),
    ('5301AGSMV', 3),
    ('7208ACLV', 4),
    ('4119BGSVZ', 5),
    ('8012AGNCS', 6),
    ('7802AGNA', 7),
    ('3216ACRT', 8),
    ('2470AGNH', 1),
    ('2470AGNH', 2)
) AS v(euro_code, model_id)
JOIN glass_cards c ON c.euro_code = v.euro_code;
