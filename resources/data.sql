INSERT INTO departments (department_id, name, phone) VALUES
(1, 'Відділ розробки ПЗ', '+380441112233'),
(2, 'Відділ тестування', '+380442223344'),
(3, 'Відділ аналітики', NULL);

INSERT INTO employees (employee_id, last_name, first_name, position, department_id) VALUES
(101, 'Коваленко', 'Олександр', 'Senior Java Dev', 1),
(102, 'Мельник', 'Ірина', 'Java Developer', 1),
(103, 'Шевченко', 'Тарас', 'QA Engineer', 2),
(104, 'Бондар', 'Наталія', 'QA Lead', 2),
(105, 'Ткаченко', 'Дмитро', 'Business Analyst', 3),
(106, 'Савченко', 'Марія', NULL, 1);

INSERT INTO tasks (task_id, description, employee_id) VALUES
(1, 'Реалізувати модуль авторизації', 101),
(2, 'Налаштувати підключення до БД', 101),
(3, 'Створити REST API контролер', 102),
(4, 'Написати модульні тести JUnit', 103),
(5, 'Провести регресійне тестування', 104),
(6, 'Підготувати технічне завдання', 105);

ALTER TABLE tasks ALTER COLUMN task_id RESTART WITH 7;
