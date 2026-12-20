CREATE TABLE departments (
    id integer PRIMARY KEY,
    name text NOT NULL UNIQUE
);

CREATE TABLE roles (
    id integer PRIMARY KEY,
    title text NOT NULL UNIQUE
);

CREATE TABLE employees (
    id integer PRIMARY KEY,
    name text NOT NULL,
    hours_per_week integer NOT NULL DEFAULT 40 CHECK (hours_per_week BETWEEN 1 AND 60)
);

CREATE TABLE employee_assignments (
    employee_id integer REFERENCES employees (id),
    department_id integer REFERENCES departments (id),
    role_id integer NOT NULL REFERENCES roles (id),
    PRIMARY KEY (employee_id, department_id)
);

INSERT INTO departments VALUES (1, 'Engineering');
INSERT INTO roles VALUES (1, 'Developer');
INSERT INTO employees (id, name) VALUES (1, 'Sam Rivera');
INSERT INTO employee_assignments VALUES (1, 1, 1);
