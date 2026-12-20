-- This succeeds only if V1 rolled back the CREATE TABLE.
CREATE TABLE onboarding (employee_id integer REFERENCES employees (id));
