INSERT IGNORE INTO expenses (title, amount, category, note, expense_date) VALUES
('Groceries', 850.00, 'FOOD', 'Weekly groceries', '2026-05-01'),
('Metro pass', 500.00, 'TRAVEL', 'Monthly pass', '2026-05-01'),
('Electricity bill', 1200.00, 'BILLS', 'May electricity', '2026-05-03'),
('Dinner out', 650.00, 'FOOD', 'Restaurant with friends', '2026-05-05'),
('Movie tickets', 400.00, 'ENTERTAINMENT', 'Weekend movie', '2026-05-07'),
('Cab ride', 320.00, 'TRAVEL', 'Office cab', '2026-05-08'),
('Lunch', 280.00, 'FOOD', NULL, '2026-05-10');

INSERT IGNORE INTO budgets (category, monthly_limit, month, year) VALUES
('FOOD', 2000.00, 5, 2026),
('TRAVEL', 700.00, 5, 2026),
('BILLS', 1500.00, 5, 2026),
('ENTERTAINMENT', 500.00, 5, 2026);
