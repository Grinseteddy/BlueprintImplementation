-- Meal-plan requests (B1-S01, US-CA-01a, INV-27, INV-29, INV-33): the Chef picked by name, the
-- reviewOf link and the Occasion as flat columns, the offset kept apart from the instant
-- (decided 2026-12-02); other kinds of request carry none
alter table help_request
    add column chef                   uuid,
    add column review_of              text,
    add column occasion_name          text,
    add column occasion_at            timestamptz,
    add column occasion_utc_offset    text,
    add column occasion_guests        int,
    add column occasion_dietary_needs text[],
    add column occasion_budget        numeric,
    add column occasion_tastes        text;

-- the provider asked by name on a side (INV-29: the Chef)
alter table asked_provider add column provider uuid;
