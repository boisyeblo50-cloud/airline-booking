-- Tabel bandara. Aturan penting dijaga database, bukan hanya kode Java.
CREATE TABLE airports (
    id           UUID PRIMARY KEY,
    iata_code    VARCHAR(3)   NOT NULL,
    icao_code    VARCHAR(4),                 -- opsional
    name         VARCHAR(150) NOT NULL,
    city         VARCHAR(100) NOT NULL,
    country_code VARCHAR(2)   NOT NULL,
    time_zone    VARCHAR(64)  NOT NULL,      -- nama zona waktu IANA, contoh Asia/Jayapura
    status       VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    version      BIGINT       NOT NULL,      -- optimistic locking untuk endpoint update
    CONSTRAINT uk_airports_iata UNIQUE (iata_code),
    CONSTRAINT uk_airports_icao UNIQUE (icao_code),  -- banyak NULL tetap diizinkan
    CONSTRAINT ck_airports_iata CHECK (iata_code ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_airports_icao CHECK (icao_code IS NULL OR icao_code ~ '^[A-Z]{4}$'),
    CONSTRAINT ck_airports_country CHECK (country_code ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_airports_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);