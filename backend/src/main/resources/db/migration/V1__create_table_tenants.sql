-- ============================================
-- Flyway Migration V1: Create Tenants Table
-- ============================================
-- Descrição: Cria a tabela base de Tenants (empresas)
-- que serão isoladas no modelo Multitenant.
-- ============================================

CREATE TABLE IF NOT EXISTS tenants (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(255)    NOT NULL,
    slug            VARCHAR(100)    NOT NULL UNIQUE,
    document        VARCHAR(20)     NULL,
    email           VARCHAR(255)    NULL,
    phone           VARCHAR(20)     NULL,
    address         TEXT            NULL,
    status          ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED') NOT NULL DEFAULT 'ACTIVE',
    plan_type       VARCHAR(50)     NULL DEFAULT 'BASIC',
    settings_json   JSON            NULL,
    created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_tenants_slug (slug),
    INDEX idx_tenants_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

