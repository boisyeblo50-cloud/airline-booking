-- Tabel maskapai. Aturan penting dijaga database, bukan hanya kode Java.
CREATE TABLE airlines (
    id           UUID PRIMARY KEY,
    iata_code    VARCHAR(2)   NOT NULL,      -- 2 karakter huruf/angka, contoh GA, 3K
    icao_code    VARCHAR(3),                 -- opsional, 3 huruf
    name         VARCHAR(150) NOT NULL,
    country_code VARCHAR(2)   NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL,
    updated_at   TIMESTAMPTZ  NOT NULL,
    version      BIGINT       NOT NULL,      -- optimistic locking untuk endpoint update
    CONSTRAINT uk_airlines_iata UNIQUE (iata_code),
    CONSTRAINT uk_airlines_icao UNIQUE (icao_code),  -- banyak NULL tetap diizinkan
    CONSTRAINT ck_airlines_iata CHECK (iata_code ~ '^[A-Z0-9]{2}$'),
    CONSTRAINT ck_airlines_icao CHECK (icao_code IS NULL OR icao_code ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_airlines_country CHECK (country_code ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_airlines_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
);