CREATE TABLE tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ticket_key VARCHAR(24) NOT NULL,
    title VARCHAR(140) NOT NULL,
    description VARCHAR(2400) NOT NULL,
    category VARCHAR(24) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    status VARCHAR(24) NOT NULL,
    requester VARCHAR(90) NOT NULL,
    requester_email VARCHAR(180) NOT NULL,
    assignee VARCHAR(90),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    due_at DATETIME(6) NOT NULL,
    resolved_at DATETIME(6),
    version BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_ticket_key UNIQUE (ticket_key),
    INDEX idx_ticket_status_priority (status, priority),
    INDEX idx_ticket_created (created_at)
);

CREATE TABLE ticket_activities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    type VARCHAR(24) NOT NULL,
    actor VARCHAR(90) NOT NULL,
    message VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_activity_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id) ON DELETE CASCADE,
    INDEX idx_activity_ticket_time (ticket_id, created_at)
);
