-- Profile ownership is determined by accounts.profile_id, never by email.
-- Allow a new private profile alongside an unlinked legacy profile.
SET @profile_email_index = NULL;
SELECT INDEX_NAME INTO @profile_email_index
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'youth_profiles' AND INDEX_NAME <> 'PRIMARY'
GROUP BY INDEX_NAME
HAVING COUNT(*) = 1 AND MAX(COLUMN_NAME = 'email') = 1 AND MAX(NON_UNIQUE) = 0
LIMIT 1;
SET @profile_email_ddl = IF(@profile_email_index IS NULL, 'SELECT 1',
    CONCAT('ALTER TABLE youth_profiles DROP INDEX ', CHAR(96), REPLACE(@profile_email_index, CHAR(96), CONCAT(CHAR(96), CHAR(96))), CHAR(96)));
PREPARE profile_email_stmt FROM @profile_email_ddl;
EXECUTE profile_email_stmt;
DEALLOCATE PREPARE profile_email_stmt;
