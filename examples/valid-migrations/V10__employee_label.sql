/* Function body and text literal both contain semicolons. */
CREATE FUNCTION employee_label(employee_key integer) RETURNS text
LANGUAGE plpgsql AS $body$
DECLARE
    label text;
BEGIN
    SELECT name || '; ' || email INTO STRICT label
    FROM employees WHERE id = employee_key;
    RETURN label;
END;
$body$;

SELECT employee_label(2);
