ALTER TABLE opportunities
ADD COLUMN IF NOT EXISTS review_status VARCHAR(255);

UPDATE opportunities
SET review_status = 'PENDING'
WHERE review_status IS NULL;

ALTER TABLE opportunities
ALTER COLUMN review_status SET NOT NULL;

SELECT id, title, review_status
FROM opportunities;
