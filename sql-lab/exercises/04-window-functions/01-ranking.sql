-- RANK and DENSE_RANK intentionally share ties; ROW_NUMBER uses id as a deterministic tie breaker.
SELECT name, department_id, salary,
       ROW_NUMBER() OVER (PARTITION BY department_id ORDER BY salary DESC, id) AS row_number_in_department,
       RANK() OVER (PARTITION BY department_id ORDER BY salary DESC) AS salary_rank,
       DENSE_RANK() OVER (PARTITION BY department_id ORDER BY salary DESC) AS dense_salary_rank,
       NTILE(2) OVER (PARTITION BY department_id ORDER BY salary DESC, id) AS salary_bucket
FROM employees ORDER BY department_id, salary DESC, id;
