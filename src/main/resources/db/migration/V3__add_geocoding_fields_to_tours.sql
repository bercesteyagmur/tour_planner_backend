ALTER TABLE tours
    ADD COLUMN from_longitude DOUBLE PRECISION,
    ADD COLUMN from_latitude DOUBLE PRECISION,
    ADD COLUMN to_longitude DOUBLE PRECISION,
    ADD COLUMN to_latitude DOUBLE PRECISION,
    ADD COLUMN from_feature_json TEXT,
    ADD COLUMN to_feature_json TEXT;
