SET @email_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'email'
);

SET @email_id_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'email_id'
);

SET @rename_email_sql := IF(
    @email_exists = 0 AND @email_id_exists = 1,
    'ALTER TABLE users CHANGE COLUMN email_id email VARCHAR(255) NOT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @rename_email_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_email_sql := IF(
    (SELECT COUNT(*)
     FROM information_schema.columns
     WHERE table_schema = DATABASE()
       AND table_name = 'users'
       AND column_name = 'email') = 0,
    'ALTER TABLE users ADD COLUMN email VARCHAR(255) NOT NULL DEFAULT ''''',
    'SELECT 1'
);
PREPARE stmt FROM @add_email_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @full_name_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'full_name'
);

SET @add_full_name_sql := IF(
    @full_name_exists = 0,
    'ALTER TABLE users ADD COLUMN full_name VARCHAR(255) NOT NULL DEFAULT ''''',
    'SELECT 1'
);
PREPARE stmt FROM @add_full_name_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @status_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'status'
);

SET @add_status_sql := IF(
    @status_exists = 0,
    'ALTER TABLE users ADD COLUMN status VARCHAR(255) NOT NULL DEFAULT ''ACTIVE''',
    'SELECT 1'
);
PREPARE stmt FROM @add_status_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @role_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'role'
);

SET @add_role_sql := IF(
    @role_exists = 0,
    'ALTER TABLE users ADD COLUMN role VARCHAR(255) NOT NULL DEFAULT ''CUSTOMER''',
    'SELECT 1'
);
PREPARE stmt FROM @add_role_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @password_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'password'
);

SET @add_password_sql := IF(
    @password_exists = 0,
    'ALTER TABLE users ADD COLUMN password VARCHAR(255) NOT NULL DEFAULT ''''',
    'SELECT 1'
);
PREPARE stmt FROM @add_password_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @created_at_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'created_at'
);

SET @add_created_at_sql := IF(
    @created_at_exists = 0,
    'ALTER TABLE users ADD COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)',
    'SELECT 1'
);
PREPARE stmt FROM @add_created_at_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @updated_at_exists := (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'users'
      AND column_name = 'last_updated_at'
);

SET @add_updated_at_sql := IF(
    @updated_at_exists = 0,
    'ALTER TABLE users ADD COLUMN last_updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)',
    'SELECT 1'
);
PREPARE stmt FROM @add_updated_at_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @drop_email_id_sql := IF(
    (SELECT COUNT(*)
     FROM information_schema.columns
     WHERE table_schema = DATABASE()
       AND table_name = 'users'
       AND column_name = 'email_id') = 1
    AND
    (SELECT COUNT(*)
     FROM information_schema.columns
     WHERE table_schema = DATABASE()
       AND table_name = 'users'
       AND column_name = 'email') = 1,
    'ALTER TABLE users DROP COLUMN email_id',
    'SELECT 1'
);
PREPARE stmt FROM @drop_email_id_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_email_unique_sql := IF(
    (SELECT COUNT(*)
     FROM information_schema.statistics
     WHERE table_schema = DATABASE()
       AND table_name = 'users'
       AND index_name = 'uk_user_email') = 0,
    'ALTER TABLE users ADD CONSTRAINT uk_user_email UNIQUE (email)',
    'SELECT 1'
);
PREPARE stmt FROM @add_email_unique_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
