-- Dijalankan Flyway satu kali. Setelah dijalankan, file ini jangan diubah.
CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(30)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uk_users_email UNIQUE (email),                      -- cegah email ganda
    CONSTRAINT ck_users_email_lower CHECK (email = lower(email)),
    CONSTRAINT ck_users_role CHECK (role IN
        ('SUPER_ADMIN','ADMIN','FLIGHT_MANAGER','BOOKING_STAFF','FINANCE_ADMIN','CUSTOMER'))
);