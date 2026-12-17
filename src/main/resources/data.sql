-- password_hash は「admin123」を BCrypt でハッシュにした値
INSERT INTO admins (name, email, password_hash)
VALUES ('管理者', 'admin@example.com', '$2a$10$RMCfy9lA0TOvXInBrq0ZEuZpbCaLeBzLaflu7rf24yRB1MirP5kdC')
ON CONFLICT (email) DO NOTHING;
