-- 管理者
CREATE TABLE admins (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- 店舗
CREATE TABLE shops (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(50) NOT NULL,
    phone            VARCHAR(20) CHECK (phone ~ '^[0-9-]+$'),
    genre            VARCHAR(20) CHECK (genre IN ('居酒屋','和食','洋食','イタリアン','ラーメン','焼肉','カフェ','その他')),
    postal_code      VARCHAR(8)  CHECK (postal_code ~ '^[0-9]{3}-[0-9]{4}$'),
    address          VARCHAR(100),
    building         VARCHAR(100),
    reservation_url  VARCHAR(2048) CHECK (reservation_url ~ '^https?://'),
    map_url          VARCHAR(2048),
    lat              DOUBLE PRECISION CHECK (lat BETWEEN -90 AND 90),
    lng              DOUBLE PRECISION CHECK (lng BETWEEN -180 AND 180),
    is_published     BOOLEAN     NOT NULL DEFAULT false,
    account_status   VARCHAR(20) NOT NULL DEFAULT 'pending' CHECK (account_status IN ('pending','registered')),
    approved_at      TIMESTAMPTZ,
    seats_updated_at TIMESTAMPTZ,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK ((lat IS NULL) = (lng IS NULL)),
    CHECK ((account_status = 'registered') = (approved_at IS NOT NULL))
);

-- 店舗担当者（ログイン情報も含む）
CREATE TABLE shop_managers (
    id            BIGSERIAL PRIMARY KEY,
    shop_id       BIGINT       NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    name          VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_primary    BOOLEAN      NOT NULL DEFAULT false,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_shop_managers_shop_id ON shop_managers (shop_id);
-- 代表者を1店舗に1人までにする
CREATE UNIQUE INDEX uq_shop_managers_primary ON shop_managers (shop_id) WHERE is_primary;

-- 店舗写真
CREATE TABLE shop_photos (
    id         BIGSERIAL PRIMARY KEY,
    shop_id    BIGINT        NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    image_url  VARCHAR(2048) NOT NULL,
    sort_order SMALLINT      NOT NULL CHECK (sort_order BETWEEN 1 AND 3),
    created_at TIMESTAMPTZ   NOT NULL DEFAULT now(),
    UNIQUE (shop_id, sort_order)
);

-- 営業時間（定休日は開店・閉店とも NULL）
CREATE TABLE business_hours (
    id         BIGSERIAL PRIMARY KEY,
    shop_id    BIGINT     NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    day        VARCHAR(3) NOT NULL CHECK (day IN ('mon','tue','wed','thu','fri','sat','sun')),
    open_time  TIME,
    close_time TIME,
    is_holiday BOOLEAN    NOT NULL DEFAULT false,
    UNIQUE (shop_id, day),
    CHECK (is_holiday = (open_time IS NULL) AND is_holiday = (close_time IS NULL))
);

-- 座席
CREATE TABLE seat_types (
    id       BIGSERIAL PRIMARY KEY,
    shop_id  BIGINT      NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    name     VARCHAR(50) NOT NULL,
    capacity INTEGER     NOT NULL CHECK (capacity >= 1),
    total    INTEGER     NOT NULL CHECK (total BETWEEN 1 AND 99),
    in_use   INTEGER     NOT NULL DEFAULT 0 CHECK (in_use >= 0),
    CHECK (in_use <= total)
);
CREATE INDEX idx_seat_types_shop_id ON seat_types (shop_id);

-- 月間売上
CREATE TABLE monthly_sales (
    id             BIGSERIAL PRIMARY KEY,
    shop_id        BIGINT      NOT NULL REFERENCES shops(id) ON DELETE CASCADE,
    target_month   DATE        NOT NULL CHECK (EXTRACT(DAY FROM target_month) = 1),
    amount         INTEGER     NOT NULL CHECK (amount BETWEEN 0 AND 999999999),
    report_sent_at TIMESTAMPTZ,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (shop_id, target_month)
);