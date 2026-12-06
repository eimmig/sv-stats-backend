-- A fato passa a ter a data da aposta e a da liquidacao, ligadas a dim_date pela chave yyyymmdd. O
-- filtro de periodo usa a chave direto na fato; as somas diarias e o que as mantinha deixam de existir.
DROP TRIGGER trg_fact_bet_agg_dirty_day ON fact_bet;
DROP FUNCTION mark_agg_dirty_day();
DROP TABLE agg_daily_segment;
DROP TABLE agg_dirty_day;
DROP STATISTICS dim_date_day;

ALTER TABLE dim_date
    ADD COLUMN date_key INT,
    ADD COLUMN full_date DATE,
    ADD COLUMN week_of_year INT,
    ADD COLUMN is_weekend BOOLEAN;

UPDATE dim_date
SET full_date    = make_date(year, month, day),
    date_key     = year * 10000 + month * 100 + day,
    week_of_year = EXTRACT(WEEK FROM make_date(year, month, day)),
    is_weekend   = EXTRACT(ISODOW FROM make_date(year, month, day)) >= 6;

ALTER TABLE fact_bet
    ADD COLUMN placed_date_key INT,
    ADD COLUMN settled_date_key INT;

UPDATE fact_bet f
SET placed_date_key = d.date_key
FROM dim_date d
WHERE d.id = f.date_id;

-- Sem a data real de liquidacao das apostas ja gravadas, elas ficam no dia da aposta.
UPDATE fact_bet
SET settled_date_key = placed_date_key
WHERE status <> 'pending';

ALTER TABLE fact_bet DROP COLUMN date_id;

ALTER TABLE dim_date
    DROP CONSTRAINT uq_dim_date_day_month_year,
    DROP CONSTRAINT dim_date_pkey,
    DROP COLUMN id,
    ALTER COLUMN date_key SET NOT NULL,
    ALTER COLUMN full_date SET NOT NULL,
    ALTER COLUMN week_of_year SET NOT NULL,
    ALTER COLUMN is_weekend SET NOT NULL,
    ADD PRIMARY KEY (date_key);

ALTER TABLE fact_bet
    ADD CONSTRAINT fk_fact_bet_placed_date FOREIGN KEY (placed_date_key) REFERENCES dim_date (date_key),
    ADD CONSTRAINT fk_fact_bet_settled_date FOREIGN KEY (settled_date_key) REFERENCES dim_date (date_key);

CREATE INDEX idx_fact_bet_settled_date_key ON fact_bet (settled_date_key);
CREATE INDEX idx_fact_bet_placed_date_key ON fact_bet (placed_date_key);
