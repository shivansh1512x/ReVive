
CREATE TABLE ai_request_limits (
    user_email VARCHAR(255) NOT NULL,
    last_request_at DATETIME(6) NOT NULL,
    PRIMARY KEY (user_email)
) ENGINE=InnoDB;
