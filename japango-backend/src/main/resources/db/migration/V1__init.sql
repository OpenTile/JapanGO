CREATE TABLE catalog_categories (
    id TEXT PRIMARY KEY,
    name_en TEXT NOT NULL,
    name_ru TEXT NOT NULL,
    icon TEXT NOT NULL,
    sort_order INTEGER NOT NULL UNIQUE
);

CREATE TABLE catalog_regions (
    id TEXT PRIMARY KEY,
    name_en TEXT NOT NULL,
    name_ru TEXT NOT NULL,
    sort_order INTEGER NOT NULL UNIQUE
);

CREATE TABLE catalog_places (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    name_jp TEXT NOT NULL,
    description_en TEXT NOT NULL,
    description_ru TEXT NOT NULL,
    category TEXT NOT NULL REFERENCES catalog_categories(id),
    rating DOUBLE PRECISION NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    address TEXT NOT NULL,
    address_jp TEXT NOT NULL,
    city TEXT NOT NULL,
    region TEXT NOT NULL REFERENCES catalog_regions(id),
    image_urls TEXT[] NOT NULL,
    image_credit TEXT,
    image_source_url TEXT,
    price TEXT NOT NULL,
    hours TEXT NOT NULL,
    closed_days TEXT,
    website TEXT,
    phone_number TEXT,
    nearest_station TEXT NOT NULL,
    walk_from_station INTEGER NOT NULL,
    tips_en TEXT NOT NULL,
    tips_ru TEXT NOT NULL,
    tags TEXT[] NOT NULL,
    season_recommendation TEXT,
    sort_order INTEGER NOT NULL UNIQUE
);

CREATE TABLE favorite_places (
    user_id TEXT NOT NULL,
    place_id TEXT NOT NULL REFERENCES catalog_places(id),
    note TEXT,
    PRIMARY KEY (user_id, place_id)
);
