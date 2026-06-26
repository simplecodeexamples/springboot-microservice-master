CREATE TABLE customers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(200) NOT NULL,
  email VARCHAR(320) NULL
);

CREATE TABLE branches (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(200) NOT NULL
);

CREATE UNIQUE INDEX uk_branches_code ON branches(code);

ALTER TABLE accounts
  ADD COLUMN branch_id BIGINT NULL;

CREATE INDEX idx_accounts_branch_id ON accounts(branch_id);

