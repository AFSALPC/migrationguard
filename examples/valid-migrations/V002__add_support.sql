INSERT INTO departments VALUES (2, 'Support');
INSERT INTO roles VALUES (2, 'Specialist');
INSERT INTO employees (id, name, email) VALUES (2, 'Zoë Lane', 'zoe@example.org');
INSERT INTO employee_assignments VALUES (2, 2, 2);

DELETE FROM employee_assignments WHERE employee_id = 1 AND department_id = 2;
CREATE INDEX assignments_by_department ON employee_assignments (department_id);
