-- =====================================================================
-- SETUP SUPABASE KREALEARN (mengikuti Modul P13)
-- 1) Buat schema "mobile" lewat Table Editor -> Create a new schema
-- 2) Buat 3 tabel di schema "mobile" lewat Table Editor (RLS DIMATIKAN):
--
--    pengguna      : id int8 (identity, PK), nama text, email text (unique),
--                    password text, created_at timestamptz default now()
--    progres       : id int8 (identity, PK), email text, kelas_id int8,
--                    modul_selesai int8 default 0, created_at timestamptz default now()
--    kelas_kreator : id int8 (identity, PK), email_kreator text, judul text,
--                    kategori text, deskripsi text, harga text, modul text,
--                    status text, created_at timestamptz default now()
--
-- 3) Integrations -> Data API -> Settings -> centang "mobile" di Exposed schemas
-- 4) Jalankan GRANT di bawah ini lewat SQL Editor
-- =====================================================================

GRANT USAGE ON SCHEMA mobile TO anon;
GRANT USAGE ON SCHEMA mobile TO authenticated;

GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.pengguna TO anon;
GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.pengguna TO authenticated;

GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.progres TO anon;
GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.progres TO authenticated;

GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.kelas_kreator TO anon;
GRANT SELECT, INSERT, UPDATE, DELETE ON mobile.kelas_kreator TO authenticated;
