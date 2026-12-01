CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       username      VARCHAR(64)  NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role          VARCHAR(16)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
                       created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE area_version (
                              id           BIGSERIAL PRIMARY KEY,
                              base_shape   VARCHAR(64)    NOT NULL,
                              offset_x     NUMERIC(12, 6) NOT NULL DEFAULT 0,
                              offset_y     NUMERIC(12, 6) NOT NULL DEFAULT 0,
                              rotation_deg NUMERIC(8, 3)  NOT NULL DEFAULT 0,
                              published_at TIMESTAMPTZ    NOT NULL DEFAULT now(),
                              published_by BIGINT REFERENCES users (id)
);

CREATE FUNCTION forbid_area_version_change() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'area_version is immutable';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER area_version_immutable
    BEFORE UPDATE OR DELETE ON area_version
    FOR EACH ROW EXECUTE FUNCTION forbid_area_version_change();

CREATE TABLE area_draft (
                            id           BIGINT PRIMARY KEY,
                            offset_x     NUMERIC(12, 6) NOT NULL DEFAULT 0,
                            offset_y     NUMERIC(12, 6) NOT NULL DEFAULT 0,
                            rotation_deg NUMERIC(8, 3)  NOT NULL DEFAULT 0,
                            updated_by   BIGINT REFERENCES users (id),
                            updated_at   TIMESTAMPTZ    NOT NULL DEFAULT now(),
                            version      BIGINT         NOT NULL DEFAULT 0
);

CREATE TABLE point_result (
                              id              BIGSERIAL PRIMARY KEY,
                              user_id         BIGINT         NOT NULL REFERENCES users (id),
                              area_version_id BIGINT         NOT NULL REFERENCES area_version (id),
                              x               NUMERIC(12, 6) NOT NULL,
                              y               NUMERIC(12, 6) NOT NULL,
                              r               NUMERIC(12, 6) NOT NULL,
                              hit             BOOLEAN        NOT NULL,
                              checked_at      TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_point_result_user_time ON point_result (user_id, checked_at DESC);
CREATE INDEX idx_point_result_area_version ON point_result (area_version_id);

CREATE TABLE idempotency_key (
                                 user_id       BIGINT       NOT NULL REFERENCES users (id),
                                 idem_key      VARCHAR(255) NOT NULL,
                                 payload_hash  CHAR(64)     NOT NULL,
                                 response_body TEXT         NOT NULL,
                                 created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                 PRIMARY KEY (user_id, idem_key)
);

INSERT INTO area_version (base_shape) VALUES ('BASE');
INSERT INTO area_draft (id) VALUES (1);