CREATE TABLE app_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','OPERATOR','VIEWER')),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE incident (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(30) NOT NULL CHECK (status IN ('OPEN','ASSIGNED','IN_PROGRESS','WAITING','RESOLVED','CLOSED')),
    priority VARCHAR(20) NOT NULL CHECK (priority IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    category VARCHAR(80) NOT NULL,
    assigned_to_id BIGINT REFERENCES app_user(id),
    created_by_id BIGINT NOT NULL REFERENCES app_user(id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    assigned_at TIMESTAMPTZ,
    resolved_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    sla_deadline TIMESTAMPTZ NOT NULL,
    sla_violated BOOLEAN NOT NULL DEFAULT FALSE,
    resolution TEXT,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_incident_status ON incident(status);
CREATE INDEX idx_incident_priority ON incident(priority);
CREATE INDEX idx_incident_assigned ON incident(assigned_to_id);
CREATE INDEX idx_incident_sla ON incident(sla_deadline, sla_violated);
CREATE INDEX idx_incident_created_at ON incident(created_at DESC);

CREATE TABLE incident_comment (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incident(id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES app_user(id),
    content TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE incident_history (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incident(id) ON DELETE CASCADE,
    action VARCHAR(80) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    performed_by_id BIGINT NOT NULL REFERENCES app_user(id),
    timestamp TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_history_incident ON incident_history(incident_id, timestamp);
