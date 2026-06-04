-- Jeu de donnees SMALL: 8 lignes par table.

SET SESSION cte_max_recursion_depth = 100;
SET FOREIGN_KEY_CHECKS = 0;
SET UNIQUE_CHECKS = 0;
SET autocommit = 0;

TRUNCATE TABLE comments;
TRUNCATE TABLE articles;
TRUNCATE TABLE users;

DROP TEMPORARY TABLE IF EXISTS seq_numbers;
CREATE TEMPORARY TABLE seq_numbers (
  n INT PRIMARY KEY
) ENGINE=MEMORY;

INSERT INTO seq_numbers (n)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < 8
)
SELECT n FROM seq;

INSERT INTO users (username, email)
SELECT CONCAT('user_', n), CONCAT('user_', n, '@example.com')
FROM seq_numbers
ORDER BY n;

INSERT INTO articles (title, content, created_at, author_id)
SELECT
  CONCAT('Article ', n),
  CONCAT('Contenu article ', n),
  NOW() - INTERVAL MOD(n, 30) DAY,
  1 + MOD((n * 37), 8)
FROM seq_numbers
ORDER BY n;

INSERT INTO comments (content, created_at, article_id, user_id)
SELECT
  CONCAT('Commentaire ', n),
  NOW() - INTERVAL MOD(n, 15) DAY,
  1 + MOD((n * 53), 8),
  1 + MOD((n * 71), 8)
FROM seq_numbers
ORDER BY n;

COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
SET UNIQUE_CHECKS = 1;
SET autocommit = 1;
