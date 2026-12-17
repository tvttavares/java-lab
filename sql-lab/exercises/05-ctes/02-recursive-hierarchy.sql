-- Keep a visited path so malformed cyclic data cannot recurse forever.
WITH RECURSIVE tree AS (
    SELECT id, name, parent_id, 0 AS depth, CAST(CONCAT('/', id, '/') AS CHAR(500)) AS visited
    FROM categories WHERE parent_id IS NULL
    UNION ALL
    SELECT c.id, c.name, c.parent_id, tree.depth + 1, CONCAT(tree.visited, c.id, '/')
    FROM categories c JOIN tree ON c.parent_id = tree.id
    WHERE tree.depth < 20 AND LOCATE(CONCAT('/', c.id, '/'), tree.visited) = 0
)
SELECT id, name, parent_id, depth, visited FROM tree ORDER BY visited;

WITH RECURSIVE reporting AS (
    SELECT id, name, manager_id, 0 AS depth, CAST(CONCAT('/', id, '/') AS CHAR(500)) AS visited
    FROM employees WHERE manager_id IS NULL
    UNION ALL
    SELECT e.id, e.name, e.manager_id, r.depth + 1, CONCAT(r.visited, e.id, '/')
    FROM employees e JOIN reporting r ON e.manager_id = r.id
    WHERE r.depth < 20 AND LOCATE(CONCAT('/', e.id, '/'), r.visited) = 0
)
SELECT id, name, manager_id, depth FROM reporting ORDER BY visited;
