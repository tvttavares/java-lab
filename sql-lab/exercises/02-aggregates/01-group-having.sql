SELECT COUNT(*) AS all_employees, COUNT(department_id) AS assigned_employees,
       SUM(salary) AS total_salary, AVG(salary) AS average_salary,
       MIN(salary) AS lowest_salary, MAX(salary) AS highest_salary
FROM employees;

-- WHERE removes rows first; HAVING filters the groups produced afterwards.
SELECT department_id, COUNT(*) AS employee_count, AVG(salary) AS average_salary
FROM employees
WHERE salary >= 6000
GROUP BY department_id
HAVING COUNT(*) >= 2
ORDER BY department_id;

-- COUNT(*) includes the null-extended LEFT JOIN row; count a child column instead.
SELECT d.name, COUNT(e.id) AS employee_count
FROM departments d LEFT JOIN employees e ON e.department_id = d.id
GROUP BY d.id, d.name ORDER BY d.id;
