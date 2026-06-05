CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(128) NOT NULL,
    role VARCHAR(32) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS repository (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    platform VARCHAR(32) NOT NULL,
    owner VARCHAR(128) NOT NULL,
    repo_name VARCHAR(128) NOT NULL,
    repo_url VARCHAR(255) NOT NULL UNIQUE,
    token_cipher TEXT,
    default_branch VARCHAR(64) DEFAULT 'main',
    sync_strategy VARCHAR(64) DEFAULT 'MANUAL_AND_SCHEDULED',
    active SMALLINT DEFAULT 1,
    last_synced_at TIMESTAMP,
    local_path VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sync_task (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    message VARCHAR(255),
    error_msg TEXT,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS commit_record (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    sha VARCHAR(64) NOT NULL,
    author_name VARCHAR(128),
    author_email VARCHAR(128),
    authored_at TIMESTAMP NOT NULL,
    message TEXT,
    files_changed INT DEFAULT 0,
    additions INT DEFAULT 0,
    deletions INT DEFAULT 0,
    branch_name VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(repo_id, sha)
);

CREATE TABLE IF NOT EXISTS commit_file (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    commit_sha VARCHAR(64) NOT NULL,
    file_path VARCHAR(512) NOT NULL,
    dir_path VARCHAR(255),
    change_type VARCHAR(32),
    additions INT DEFAULT 0,
    deletions INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS pull_request (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    platform_pr_id BIGINT,
    pr_number INT NOT NULL,
    title VARCHAR(512),
    author VARCHAR(128),
    state VARCHAR(32),
    merged_at TIMESTAMP,
    created_at TIMESTAMP,
    merge_commit_sha VARCHAR(64),
    comments_count INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS review_record (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    pr_number INT NOT NULL,
    reviewer VARCHAR(128),
    state VARCHAR(64),
    submitted_at TIMESTAMP,
    comment_count INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS risk_event (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(128) NOT NULL,
    risk_type VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    level VARCHAR(32) NOT NULL,
    reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS report_snapshot (
    id BIGSERIAL PRIMARY KEY,
    repo_id BIGINT NOT NULL REFERENCES repository(id) ON DELETE CASCADE,
    report_type VARCHAR(32) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    input_json TEXT,
    output_markdown TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
