-- Replica Schema for KeyMapper Engine & Cloud Sync
-- Local SQLite (Room) / Cloud Postgres

CREATE TABLE IF NOT EXISTS devices (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    device_type TEXT NOT NULL CHECK (device_type IN ('gamepad', 'keyboard', 'mouse', 'other')),
    vendor_id INTEGER NOT NULL DEFAULT 0,
    product_id INTEGER NOT NULL DEFAULT 0,
    deadzone_left REAL NOT NULL DEFAULT 0.10,
    deadzone_right REAL NOT NULL DEFAULT 0.10,
    sensitivity_x REAL NOT NULL DEFAULT 1.0,
    sensitivity_y REAL NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS games (
    package_name TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    icon_uri TEXT,
    last_played_at TIMESTAMP,
    active_profile_id TEXT
);

CREATE TABLE IF NOT EXISTS profiles (
    id TEXT PRIMARY KEY,
    game_package TEXT NOT NULL REFERENCES games(package_name) ON DELETE CASCADE,
    name TEXT NOT NULL,
    description TEXT,
    is_default BOOLEAN NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS key_mappings (
    id TEXT PRIMARY KEY,
    profile_id TEXT NOT NULL REFERENCES profiles(id) ON DELETE CASCADE,
    node_type TEXT NOT NULL CHECK (node_type IN ('tap', 'joystick_left', 'joystick_right_aim', 'macro', 'moba_cast', 'swipe')),
    screen_x REAL NOT NULL,
    screen_y REAL NOT NULL,
    radius REAL NOT NULL DEFAULT 40.0,
    hardware_key_code INTEGER NOT NULL,
    modifier_key_code INTEGER DEFAULT 0,
    properties TEXT NOT NULL DEFAULT '{}',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS macro_steps (
    id TEXT PRIMARY KEY,
    key_mapping_id TEXT NOT NULL REFERENCES key_mappings(id) ON DELETE CASCADE,
    step_order INTEGER NOT NULL,
    action_type TEXT NOT NULL CHECK (action_type IN ('touch_down', 'touch_move', 'touch_up', 'delay')),
    x REAL,
    y REAL,
    delay_ms INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_profiles_game ON profiles(game_package);
CREATE INDEX IF NOT EXISTS idx_mappings_profile ON key_mappings(profile_id);
CREATE INDEX IF NOT EXISTS idx_macro_steps_mapping ON macro_steps(key_mapping_id, step_order);
