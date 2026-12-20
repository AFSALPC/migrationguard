-- Existing employees can register an address later.
ALTER TABLE employees ADD COLUMN email varchar(120) UNIQUE;
UPDATE employees SET email = 'sam@example.org' WHERE id = 1;
