CREATE TABLE comparison_report (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    version_a_id BIGINT NOT NULL REFERENCES area_version (id),
    version_b_id BIGINT NOT NULL REFERENCES area_version (id),
    r INT NOT NULL CHECK (r BETWEEN 1 AND 5),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    total_points INT NOT NULL CHECK (total_points >= 0),
    both_hit INT NOT NULL CHECK (both_hit >= 0),
    both_miss INT NOT NULL CHECK (both_miss >= 0),
    appeared INT NOT NULL CHECK (appeared >= 0),
    disappeared INT NOT NULL CHECK (disappeared >= 0),
    CONSTRAINT chk_versions_differ CHECK (version_a_id <> version_b_id),
    CONSTRAINT chk_counts_sum CHECK (both_hit + both_miss + appeared + disappeared = total_points)
);

CREATE INDEX idx_comparison_report_user_created
    ON comparison_report (user_id, created_at DESC);

CREATE TABLE comparison_point (
    report_id BIGINT NOT NULL REFERENCES comparison_report (id) ON DELETE CASCADE,
    x NUMERIC(8, 3) NOT NULL,
    y NUMERIC(8, 3) NOT NULL,
    hit_a BOOLEAN NOT NULL,
    hit_b BOOLEAN NOT NULL,
    PRIMARY KEY (report_id, x, y),
    CONSTRAINT chk_point_changed CHECK (hit_a <> hit_b)
);

CREATE TABLE report_cleanup (
    user_id BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    cleared_at TIMESTAMPTZ NOT NULL
);