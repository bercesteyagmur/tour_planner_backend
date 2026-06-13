-- Add user ownership to tours
-- Existing tours (if any) will have user_id = NULL until re-created
ALTER TABLE tours ADD COLUMN user_id BIGINT;

ALTER TABLE tours
    ADD CONSTRAINT fk_tours_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE;
