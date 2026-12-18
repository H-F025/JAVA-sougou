-- 開発用のデータ。パスワードはハッシュ化した値を入れている
-- 管理者：admin@example.com / admin1234
INSERT INTO admins (name, email, password_hash) VALUES
    ('田中', 'admin@example.com', '$2a$10$RAayLQTTFh3lTxz46OYnbO.jWpQjUaE2uABI2K1TXk1GJdyadYLNi');

-- 店舗（id は 1 から順に付く）
INSERT INTO shops (name, phone, genre, postal_code, address, building, reservation_url, map_url, lat, lng,
                  is_published, account_status, approved_at, seats_updated_at) VALUES
    ('焼き鳥居酒屋 太郎', '03-1234-5678', '居酒屋', '150-0013', '東京都渋谷区恵比寿1-2-3', '恵比寿ビル 2F',
      'https://example.com/yakitori', 'https://www.google.com/maps?q=35.6478,139.7112', 35.6478, 139.7112,
      true, 'registered', now(), now()),
    ('洋食屋 二郎', '03-2222-3333', NULL, NULL, '東京都港区芝5-1-1', NULL, NULL, NULL, NULL, NULL,
      false, 'pending', NULL, NULL),
    ('ラーメン三郎', '03-3333-4444', 'ラーメン', '150-0021', '東京都渋谷区恵比寿西1-4-1', NULL, NULL, NULL,
      35.6462, 139.7093, true, 'registered', now(), now());

-- 担当者（全員代表者）：パスワードは全員 password123
INSERT INTO shop_managers (shop_id, name, email, password_hash, is_primary) VALUES
    (1, '山田 太郎', 'yakitori@example.com', '$2a$10$DoV8bfLnLqfLLRBGaTan1e56FD/f/eU.Jbx5SVgvu11hI9Y/aHrVO', true),
    (2, '佐藤 花子', 'zirou@example.com', '$2a$10$DoV8bfLnLqfLLRBGaTan1e56FD/f/eU.Jbx5SVgvu11hI9Y/aHrVO', true),
    (3, '鈴木 一郎', 'saburou@example.com', '$2a$10$DoV8bfLnLqfLLRBGaTan1e56FD/f/eU.Jbx5SVgvu11hI9Y/aHrVO', true);

-- 営業時間（3店舗 × 7曜日）
INSERT INTO business_hours (shop_id, day, open_time, close_time)
SELECT s.id, d.day, '17:00', '23:00'
FROM shops s
CROSS JOIN unnest(ARRAY['mon','tue','wed','thu','fri','sat','sun']) AS d(day);

-- 太郎は月曜定休、金土日は深夜1時まで
UPDATE business_hours SET is_holiday = true, open_time = NULL, close_time = NULL WHERE shop_id = 1 AND day = 'mon';
UPDATE business_hours SET close_time = '01:00' WHERE shop_id = 1 AND day IN ('fri','sat','sun');

-- 座席
INSERT INTO seat_types (shop_id, name, capacity, total, in_use) VALUES
    (1, 'カウンター', 1, 6, 4),
    (1, 'テーブル(4人)', 4, 3, 2),
    (1, '個室(6人)', 6, 2, 2),
    (3, 'カウンター', 1, 10, 7);

-- 月間売上（太郎だけ、先々月の分）
INSERT INTO monthly_sales (shop_id, target_month, amount) VALUES
    (1, (date_trunc('month', now() AT TIME ZONE 'Asia/Tokyo') - interval '2 months')::date, 1200000);