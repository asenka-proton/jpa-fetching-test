-- Jeu de donnees LARGE: 200000 users, 5 articles/user, 20 commentaires/user.

SET @NB_USERS = 200000;
SET @ARTICLES_PER_USER = 5;
SET @COMMENTS_PER_USER = 20;

SET SESSION cte_max_recursion_depth = @NB_USERS;
SET FOREIGN_KEY_CHECKS = 0;
SET UNIQUE_CHECKS = 0;
SET autocommit = 0;

TRUNCATE TABLE comments;
TRUNCATE TABLE articles;
TRUNCATE TABLE users;

DROP TEMPORARY TABLE IF EXISTS seq_users;
CREATE TEMPORARY TABLE seq_users (
  n INT PRIMARY KEY
) ENGINE=MEMORY;

INSERT INTO seq_users (n)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < @NB_USERS
)
SELECT n FROM seq;

DROP TEMPORARY TABLE IF EXISTS seq_article_slot;
CREATE TEMPORARY TABLE seq_article_slot (
  n INT PRIMARY KEY
) ENGINE=MEMORY;

INSERT INTO seq_article_slot (n)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < @ARTICLES_PER_USER
)
SELECT n FROM seq;

DROP TEMPORARY TABLE IF EXISTS seq_comment_slot;
CREATE TEMPORARY TABLE seq_comment_slot (
  n INT PRIMARY KEY
) ENGINE=MEMORY;

INSERT INTO seq_comment_slot (n)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < @COMMENTS_PER_USER
)
SELECT n FROM seq;

INSERT INTO users (username, email)
SELECT CONCAT('user_', n), CONCAT('user_', n, '@example.com')
FROM seq_users
ORDER BY n;

INSERT INTO articles (title, content, created_at, author_id)
SELECT
  CONCAT('Article ', u.n, '-', a.n),
  CONCAT('Contenu article ', u.n, '-', a.n),
  NOW() - INTERVAL MOD((u.n * 17 + a.n), 730) DAY,
  u.n
FROM seq_users u
CROSS JOIN seq_article_slot a
ORDER BY u.n, a.n;

INSERT INTO comments (content, created_at, article_id, user_id)
SELECT
  CONCAT('Commentaire ', u.n, '-', c.n),
  NOW() - INTERVAL MOD((u.n * 19 + c.n), 365) DAY,
  ((u.n - 1) * @ARTICLES_PER_USER) + MOD(c.n - 1, @ARTICLES_PER_USER) + 1,
  u.n
FROM seq_users u
CROSS JOIN seq_comment_slot c
ORDER BY u.n, c.n;

COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
SET UNIQUE_CHECKS = 1;
SET autocommit = 1;
