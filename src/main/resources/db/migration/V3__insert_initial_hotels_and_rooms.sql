
INSERT INTO hotel (id, name, location)
VALUES (1, 'Test Hotel', 'Test City')
ON CONFLICT (id) DO NOTHING;


DO $$
    BEGIN
        FOR i IN 1..100 LOOP
                INSERT INTO room (id, hotel_id, name)
                VALUES (i, 1, 'Room ' || i)
                ON CONFLICT (id) DO NOTHING;
            END LOOP;
    END $$;