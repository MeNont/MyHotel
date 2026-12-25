-- users tablosuna dokunulmaz.
-- Önce foreign key sırasına göre boşaltılır, sonra demo veri yüklenir.
-- Önceki hata işlemi açık bıraktıysa kapatır.

ROLLBACK;

BEGIN;

-- Referans tablosu varsa ve değer yoksa ekler. Tablo yoksa hiçbir şey yapmaz.
CREATE OR REPLACE FUNCTION ensure_lookup_value(src_table TEXT, src_column TEXT, needed TEXT)
RETURNS VOID
LANGUAGE plpgsql
AS $$
DECLARE
    ref_schema TEXT;
    ref_table TEXT;
    ref_column TEXT;
    already BOOLEAN;
    col RECORD;
    col_list TEXT := '';
    val_list TEXT := '';
    piece TEXT;
BEGIN
    SELECT n.nspname, c.relname, a.attname
    INTO ref_schema, ref_table, ref_column
    FROM pg_constraint con
    JOIN pg_class src ON src.oid = con.conrelid
    JOIN pg_namespace src_n ON src_n.oid = src.relnamespace
    JOIN pg_class c ON c.oid = con.confrelid
    JOIN pg_namespace n ON n.oid = c.relnamespace
    JOIN pg_attribute src_a ON src_a.attrelid = src.oid AND src_a.attnum = con.conkey[1]
    JOIN pg_attribute a ON a.attrelid = c.oid AND a.attnum = con.confkey[1]
    WHERE con.contype = 'f'
      AND src_n.nspname = 'public'
      AND src.relname = src_table
      AND src_a.attname = src_column
      AND array_length(con.conkey, 1) = 1
    LIMIT 1;

    IF ref_table IS NULL THEN
        RETURN;
    END IF;

    EXECUTE format(
        'SELECT EXISTS (SELECT 1 FROM %I.%I WHERE %I::text = $1)',
        ref_schema, ref_table, ref_column
    ) INTO already USING needed;

    IF already THEN
        RETURN;
    END IF;

    FOR col IN
        SELECT column_name, data_type, is_nullable, column_default, character_maximum_length, is_generated
        FROM information_schema.columns
        WHERE table_schema = ref_schema
          AND table_name = ref_table
        ORDER BY ordinal_position
    LOOP
        IF col.is_generated = 'ALWAYS' OR col.column_default IS NOT NULL THEN
            IF col.column_name <> ref_column THEN
                CONTINUE;
            END IF;
        END IF;

        IF col.column_name = ref_column THEN
            piece := quote_literal(needed);
        ELSIF col.is_nullable = 'YES' OR col.column_default IS NOT NULL THEN
            CONTINUE;
        ELSIF col.data_type IN ('character varying', 'character', 'text') THEN
            piece := quote_literal(left(needed, COALESCE(col.character_maximum_length, 50)));
        ELSIF col.data_type IN ('smallint', 'integer', 'bigint', 'numeric', 'real', 'double precision') THEN
            piece := '1';
        ELSIF col.data_type = 'boolean' THEN
            piece := 'TRUE';
        ELSE
            RAISE EXCEPTION '% tablosundaki % sütunu için demo değer üretilemedi', ref_table, col.column_name;
        END IF;

        col_list := col_list || quote_ident(col.column_name) || ', ';
        val_list := val_list || piece || ', ';
    END LOOP;

    EXECUTE format(
        'INSERT INTO %I.%I (%s) VALUES (%s)',
        ref_schema,
        ref_table,
        left(col_list, length(col_list) - 2),
        left(val_list, length(val_list) - 2)
    );
END $$;

DELETE FROM payments;
DELETE FROM reservation_services;
DELETE FROM reservation_guests;
DELETE FROM event_bookings;
DELETE FROM reservations;
DELETE FROM campaigns;
DELETE FROM rooms;
DELETE FROM room_types;
DELETE FROM room_categories;
DELETE FROM service_catalog;
DELETE FROM service_categories;
DELETE FROM event_areas;
DELETE FROM guests;

INSERT INTO room_categories(code, display_name) VALUES
    ('STD', 'Standart Oda'),
    ('SUP', 'Superior Oda'),
    ('DLX', 'Deluxe Oda'),
    ('FAM', 'Aile Odası'),
    ('STE', 'Suit');

INSERT INTO room_types(id, category_code, capacity, price, bed_description) VALUES
    ('STD01', 'STD', 2, 2850.00, '1 çift kişilik yatak'),
    ('STD02', 'STD', 2, 2950.00, '2 tek kişilik yatak'),
    ('SUP01', 'SUP', 2, 3650.00, '1 king yatak, şehir manzarası'),
    ('DLX01', 'DLX', 3, 4550.00, '1 king yatak ve oturma alanı'),
    ('FAM01', 'FAM', 4, 5450.00, '1 çift kişilik ve 2 tek kişilik yatak'),
    ('STE01', 'STE', 4, 7800.00, '1 king yatak, salon ve çalışma alanı');

INSERT INTO rooms(number, floor, type_id, status) VALUES
    ('101', '1', 'STD01', 'available'),
    ('102', '1', 'STD01', 'dirty'),
    ('103', '1', 'STD02', 'available'),
    ('104', '1', 'STD02', 'occupied'),
    ('105', '1', 'SUP01', 'available'),
    ('106', '1', 'SUP01', 'maintenance'),
    ('201', '2', 'SUP01', 'occupied'),
    ('202', '2', 'SUP01', 'available'),
    ('203', '2', 'DLX01', 'occupied'),
    ('204', '2', 'DLX01', 'available'),
    ('205', '2', 'DLX01', 'dirty'),
    ('206', '2', 'DLX01', 'available'),
    ('301', '3', 'DLX01', 'available'),
    ('302', '3', 'FAM01', 'occupied'),
    ('303', '3', 'FAM01', 'available'),
    ('304', '3', 'FAM01', 'available'),
    ('305', '3', 'STE01', 'available'),
    ('306', '3', 'STE01', 'occupied'),
    ('401', '4', 'STE01', 'available'),
    ('402', '4', 'STE01', 'dirty'),
    ('403', '4', 'STE01', 'maintenance'),
    ('404', '4', 'FAM01', 'available'),
    ('405', '4', 'SUP01', 'available'),
    ('406', '4', 'STD01', 'available');

INSERT INTO guests(id, national_id, name, surname, phone, email) VALUES
    ('G0000001', '12345678901', 'Ayşe', 'Yılmaz', '05321234501', 'ayse.yilmaz@mail.com'),
    ('G0000002', '12345678902', 'Mehmet', 'Kaya', '05321234502', 'mehmet.kaya@mail.com'),
    ('G0000003', '12345678903', 'Elif', 'Demir', '05321234503', 'elif.demir@mail.com'),
    ('G0000004', '12345678904', 'Can', 'Çelik', '05321234504', 'can.celik@mail.com'),
    ('G0000005', '12345678905', 'Zeynep', 'Aydın', '05321234505', 'zeynep.aydin@mail.com'),
    ('G0000006', '12345678906', 'Emre', 'Şahin', '05321234506', 'emre.sahin@mail.com'),
    ('G0000007', '12345678907', 'Deniz', 'Arslan', '05321234507', 'deniz.arslan@mail.com'),
    ('G0000008', '12345678908', 'Selin', 'Koç', '05321234508', 'selin.koc@mail.com'),
    ('G0000009', '12345678909', 'Burak', 'Öztürk', '05321234509', 'burak.ozturk@mail.com'),
    ('G0000010', '12345678910', 'Merve', 'Acar', '05321234510', 'merve.acar@mail.com'),
    ('G0000011', '12345678911', 'Onur', 'Kurt', '05321234511', 'onur.kurt@mail.com'),
    ('G0000012', '12345678912', 'İrem', 'Polat', '05321234512', 'irem.polat@mail.com'),
    ('G0000013', '12345678913', 'Kerem', 'Yıldız', '05321234513', 'kerem.yildiz@mail.com'),
    ('G0000014', '12345678914', 'Naz', 'Erdoğan', '05321234514', 'naz.erdogan@mail.com'),
    ('G0000015', '12345678915', 'Hakan', 'Aslan', '05321234515', 'hakan.aslan@mail.com'),
    ('G0000016', '12345678916', 'Ceren', 'Güneş', '05321234516', 'ceren.gunes@mail.com'),
    ('G0000017', '12345678917', 'Barış', 'Tekin', '05321234517', 'baris.tekin@mail.com'),
    ('G0000018', '12345678918', 'Derya', 'Aksoy', '05321234518', 'derya.aksoy@mail.com'),
    ('G0000019', '12345678919', 'Tolga', 'Çetin', '05321234519', 'tolga.cetin@mail.com'),
    ('G0000020', '12345678920', 'Ece', 'Yavuz', '05321234520', 'ece.yavuz@mail.com'),
    ('G0000021', '12345678921', 'Lara', 'Kılıç', '05321234521', 'lara.kilic@mail.com'),
    ('G0000022', '12345678922', 'Mert', 'Özdemir', '05321234522', 'mert.ozdemir@mail.com'),
    ('G0000023', '12345678923', 'Sude', 'Karaca', '05321234523', 'sude.karaca@mail.com'),
    ('G0000024', '12345678924', 'Alp', 'Doğan', '05321234524', 'alp.dogan@mail.com');

INSERT INTO campaigns(id, room_type_id, type, discount, start_time, end_time) VALUES
    ('K0000001', 'STD01', 'percentage', 15.00, '2026-12-01 00:00:00+03', '2026-12-31 23:59:00+03'),
    ('K0000002', 'STE01', 'fixed', 1200.00, '2026-12-20 00:00:00+03', '2027-01-05 23:59:00+03'),
    ('K0000003', 'DLX01', 'percentage', 10.00, '2026-12-01 00:00:00+03', '2026-12-20 23:59:00+03'),
    ('K0000004', 'FAM01', 'fixed', 800.00, '2026-12-15 00:00:00+03', '2026-12-28 23:59:00+03');

INSERT INTO reservations(
    id, room_number, guest_id, guest_count, price, check_in, check_out, status, campaign_id
) VALUES
    ('R0000001', '102', 'G0000001', 2, 11400.00, '2026-12-10', '2026-12-14', 'checked_out', NULL),
    ('R0000002', '205', 'G0000002', 2, 12285.00, '2026-12-12', '2026-12-15', 'checked_out', 'K0000003'),
    ('R0000003', '402', 'G0000003', 3, 31200.00, '2026-12-16', '2026-12-20', 'checked_out', NULL),
    ('R0000004', '104', 'G0000004', 2, 8850.00, '2026-12-19', '2026-12-22', 'checked_in', NULL),
    ('R0000005', '201', 'G0000005', 2, 14600.00, '2026-12-18', '2026-12-22', 'checked_in', NULL),
    ('R0000006', '203', 'G0000006', 3, 18200.00, '2026-12-20', '2026-12-24', 'checked_in', NULL),
    ('R0000007', '302', 'G0000007', 4, 21000.00, '2026-12-19', '2026-12-23', 'checked_in', 'K0000004'),
    ('R0000008', '306', 'G0000008', 2, 30000.00, '2026-12-21', '2026-12-25', 'checked_in', 'K0000002'),
    ('R0000009', '101', 'G0000009', 2, 7267.50, '2026-12-24', '2026-12-27', 'confirmed', 'K0000001'),
    ('R0000010', '204', 'G0000010', 2, 13650.00, '2026-12-26', '2026-12-29', 'confirmed', NULL),
    ('R0000011', '304', 'G0000011', 4, 21800.00, '2026-12-27', '2026-12-31', 'confirmed', NULL),
    ('R0000012', '401', 'G0000012', 3, 30000.00, '2026-12-28', '2027-01-01', 'pending', 'K0000002'),
    ('R0000013', '202', 'G0000013', 1, 7300.00, '2026-12-23', '2026-12-25', 'pending', NULL),
    ('R0000014', '103', 'G0000014', 2, 8850.00, '2026-12-22', '2026-12-25', 'confirmed', NULL),
    ('R0000015', '405', 'G0000015', 2, 10950.00, '2026-12-30', '2027-01-02', 'pending', NULL),
    ('R0000016', '301', 'G0000016', 2, 9100.00, '2026-12-08', '2026-12-10', 'cancelled', NULL),
    ('R0000017', '406', 'G0000017', 2, 4845.00, '2026-12-15', '2026-12-17', 'cancelled', 'K0000001'),
    ('R0000018', '105', 'G0000018', 2, 10950.00, '2026-12-05', '2026-12-08', 'checked_out', NULL),
    ('R0000019', '303', 'G0000019', 3, 16350.00, '2027-01-03', '2027-01-06', 'confirmed', NULL),
    ('R0000020', '404', 'G0000020', 4, 16350.00, '2026-12-31', '2027-01-03', 'pending', NULL);

INSERT INTO reservation_guests(reservation_id, guest_id) VALUES
    ('R0000004', 'G0000021'),
    ('R0000006', 'G0000022'),
    ('R0000007', 'G0000023'),
    ('R0000007', 'G0000024'),
    ('R0000008', 'G0000020'),
    ('R0000011', 'G0000016');

INSERT INTO service_categories(category) VALUES
    ('Restaurant'),
    ('Spa'),
    ('Minibar'),
    ('Laundry'),
    ('Transfer');

INSERT INTO service_catalog(id, category, product, price) VALUES
    ('C0000001', 'Restaurant', 'Kahvaltı tabağı', 450.00),
    ('C0000002', 'Restaurant', 'Akşam yemeği menü', 1250.00),
    ('C0000003', 'Restaurant', 'Oda servisi kahve', 180.00),
    ('C0000004', 'Spa', 'Klasik masaj 50 dk', 2200.00),
    ('C0000005', 'Spa', 'Hamam ritüeli', 1800.00),
    ('C0000006', 'Minibar', 'Su 0.5 L', 60.00),
    ('C0000007', 'Minibar', 'Asorti atıştırmalık', 220.00),
    ('C0000008', 'Laundry', 'Gömlek ütü', 150.00),
    ('C0000009', 'Laundry', 'Kuru temizleme takım', 480.00),
    ('C0000010', 'Transfer', 'Havalimanı transfer', 1600.00),
    ('C0000011', 'Transfer', 'Şehir içi transfer', 900.00);

INSERT INTO reservation_services(id, reservation_id, service_id, quantity, price) VALUES
    ('S0000001', 'R0000004', 'C0000001', 2, 900.00),
    ('S0000002', 'R0000005', 'C0000004', 1, 2200.00),
    ('S0000003', 'R0000005', 'C0000006', 4, 240.00),
    ('S0000004', 'R0000006', 'C0000002', 3, 3750.00),
    ('S0000005', 'R0000007', 'C0000001', 4, 1800.00),
    ('S0000006', 'R0000007', 'C0000010', 1, 1600.00),
    ('S0000007', 'R0000008', 'C0000005', 2, 3600.00),
    ('S0000008', 'R0000008', 'C0000003', 2, 360.00),
    ('S0000009', 'R0000001', 'C0000008', 2, 300.00),
    ('S0000010', 'R0000003', 'C0000011', 1, 900.00),
    ('S0000011', 'R0000009', 'C0000010', 1, 1600.00),
    ('S0000012', 'R0000010', 'C0000007', 2, 440.00);

INSERT INTO event_areas(id, name, capacity, hourly_price, daily_price) VALUES
    ('A0000001', 'Boğaz Salonu', 180, 4500.00, 28000.00),
    ('A0000002', 'Toplantı A', 24, 1200.00, 7500.00),
    ('A0000003', 'Toplantı B', 16, 900.00, 5600.00),
    ('A0000004', 'Teras Bahçe', 80, 2500.00, 15000.00),
    ('A0000005', 'Yönetim Kurulu', 12, 800.00, 4800.00);

-- Canlı şemada type, event_types gibi bir tabloya bağlı olabilir.
DO $$
BEGIN
    PERFORM ensure_lookup_value('event_bookings', 'type', 'daily');
END $$;

INSERT INTO event_bookings(
    id, type, area_id, guest_id, guest_count, price, description, start_time, end_time
) VALUES
    ('E0000001', 'daily', 'A0000002', 'G0000009', 18, 7500.00, 'Yıl sonu satış toplantısı', '2026-12-22 09:00:00+03', '2026-12-22 17:00:00+03'),
    ('E0000002', 'daily', 'A0000001', 'G0000012', 140, 28000.00, 'Yılbaşı gala yemeği', '2026-12-31 19:00:00+03', '2027-01-01 01:00:00+03'),
    ('E0000003', 'daily', 'A0000004', 'G0000005', 60, 15000.00, 'Nişan kokteyli', '2026-12-27 16:00:00+03', '2026-12-27 22:00:00+03'),
    ('E0000004', 'daily', 'A0000003', 'G0000015', 12, 5600.00, 'Ürün eğitimi', '2026-12-18 10:00:00+03', '2026-12-18 16:00:00+03'),
    ('E0000005', 'daily', 'A0000005', 'G0000018', 8, 4800.00, 'Yönetim değerlendirme', '2026-12-23 14:00:00+03', '2026-12-23 18:00:00+03'),
    ('E0000006', 'daily', 'A0000002', 'G0000002', 20, 7500.00, 'Tedarikçi görüşmesi', '2026-12-15 09:30:00+03', '2026-12-15 13:00:00+03');

DO $$
BEGIN
    PERFORM ensure_lookup_value('payments', 'type', 'cash');
    PERFORM ensure_lookup_value('payments', 'type', 'credit_card');
    PERFORM ensure_lookup_value('payments', 'type', 'bank_transfer');
END $$;

INSERT INTO payments(id, reservation_id, event_booking_id, type, amount) VALUES
    ('P0000001', 'R0000001', NULL, 'credit_card', 11700.00),
    ('P0000002', 'R0000002', NULL, 'cash', 12285.00),
    ('P0000003', 'R0000003', NULL, 'bank_transfer', 20000.00),
    ('P0000004', 'R0000003', NULL, 'credit_card', 12100.00),
    ('P0000005', 'R0000004', NULL, 'credit_card', 5000.00),
    ('P0000006', 'R0000005', NULL, 'cash', 8000.00),
    ('P0000007', 'R0000006', NULL, 'credit_card', 10000.00),
    ('P0000008', 'R0000007', NULL, 'bank_transfer', 15000.00),
    ('P0000009', 'R0000008', NULL, 'credit_card', 18000.00),
    ('P0000010', 'R0000009', NULL, 'bank_transfer', 4000.00),
    ('P0000011', 'R0000018', NULL, 'cash', 10950.00),
    ('P0000012', NULL, 'E0000004', 'credit_card', 5600.00),
    ('P0000013', NULL, 'E0000006', 'bank_transfer', 7500.00),
    ('P0000014', NULL, 'E0000001', 'cash', 3000.00),
    ('P0000015', NULL, 'E0000002', 'bank_transfer', 14000.00),
    ('P0000016', 'R0000014', NULL, 'credit_card', 8850.00);

SELECT setval('guest_id_seq', 24, true);
SELECT setval('reservation_id_seq', 20, true);
SELECT setval('reservation_service_id_seq', 12, true);
SELECT setval('event_id_seq', 6, true);
SELECT setval('payment_id_seq', 16, true);
DO $$
BEGIN
    IF to_regclass('public.catalog_id_seq') IS NOT NULL THEN
        PERFORM setval('catalog_id_seq', 11, true);
    END IF;
    IF to_regclass('public.event_area_id_seq') IS NOT NULL THEN
        PERFORM setval('event_area_id_seq', 5, true);
    END IF;
END $$;

DROP FUNCTION ensure_lookup_value(TEXT, TEXT, TEXT);

COMMIT;
