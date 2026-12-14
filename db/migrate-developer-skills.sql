-- Run once on an existing Lab 01 database with the application stopped.
BEGIN;
SET LOCAL lock_timeout = '5s';
ALTER TABLE developer_skills RENAME TO developer_skills_legacy;

INSERT INTO skills (name)
SELECT DISTINCT skills FROM developer_skills_legacy WHERE skills IS NOT NULL
ON CONFLICT (name) DO NOTHING;

CREATE TABLE developer_skills (
    developer_id bigint NOT NULL REFERENCES developers(id),
    skill_id bigint NOT NULL REFERENCES skills(id),
    PRIMARY KEY (developer_id, skill_id)
);

INSERT INTO developer_skills (developer_id, skill_id)
SELECT DISTINCT legacy.id, skill.id
FROM developer_skills_legacy legacy
JOIN skills skill ON skill.name = legacy.skills;

-- Keep the original rows for recovery without blocking future developer deletions.
DO $$
DECLARE fk record;
BEGIN
    FOR fk IN SELECT conname FROM pg_constraint
              WHERE conrelid = 'developer_skills_legacy'::regclass AND contype = 'f'
    LOOP
        EXECUTE format('ALTER TABLE developer_skills_legacy DROP CONSTRAINT %I', fk.conname);
    END LOOP;
END $$;
COMMIT;
