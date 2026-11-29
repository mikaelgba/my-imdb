-- 1. Gêneros (Documentário, Ação, Shonen, Sci-Fi, etc.)
CREATE TABLE genres
(
    id   UUID PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    slug VARCHAR(80) NOT NULL UNIQUE
);

-- 2. Pessoas (Elenco e Equipe Técnica)
CREATE TABLE people
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    bio        TEXT,
    birth_date DATE,
    photo_url  VARCHAR(500),
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_people_name ON people (name);

-- 3. Títulos (Agregado Raiz: MOVIE, SERIES, ANIME)
CREATE TABLE titles
(
    id                  UUID PRIMARY KEY,
    original_title      VARCHAR(255) NOT NULL,
    localized_title     VARCHAR(255),
    synopsis            TEXT,
    media_type          VARCHAR(20)  NOT NULL, -- MOVIE, SERIES, ANIME
    status              VARCHAR(20)  NOT NULL, -- UPCOMING, ONGOING, FINISHED, CANCELED
    age_rating          VARCHAR(10)  NOT NULL, -- L, AGE_10, AGE_12, AGE_14, AGE_16, AGE_18
    duration_in_minutes INTEGER,               -- Obrigatório para MOVIE
    release_date        DATE,
    poster_url          VARCHAR(500),
    banner_url          VARCHAR(500),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ,

    CONSTRAINT chk_movie_duration CHECK (
        media_type <> 'MOVIE' OR (duration_in_minutes IS NOT NULL AND duration_in_minutes > 0)
        )
);

-- Índices parciais: indexam apenas títulos ativos (deleted_at IS NULL)
CREATE INDEX idx_titles_type_release ON titles (media_type, release_date DESC) WHERE deleted_at IS NULL;
CREATE INDEX idx_titles_status ON titles (status) WHERE deleted_at IS NULL;

-- 4. Relacionamento N:N entre Title e Genre
CREATE TABLE title_genres
(
    title_id UUID NOT NULL REFERENCES titles (id) ON DELETE CASCADE,
    genre_id UUID NOT NULL REFERENCES genres (id) ON DELETE RESTRICT,
    PRIMARY KEY (title_id, genre_id)
);

CREATE INDEX idx_title_genres_genre ON title_genres (genre_id, title_id);

-- 5. Temporadas (1:N com Title)
CREATE TABLE seasons
(
    id            UUID PRIMARY KEY,
    title_id      UUID        NOT NULL REFERENCES titles (id) ON DELETE CASCADE,
    season_number INTEGER     NOT NULL CHECK (season_number > 0),
    title         VARCHAR(255),
    release_date  DATE,
    poster_url    VARCHAR(500),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at    TIMESTAMPTZ
);

CREATE UNIQUE INDEX uq_seasons_title_number ON seasons (title_id, season_number) WHERE deleted_at IS NULL;

-- 6. Episódios (1:N com Season)
CREATE TABLE episodes
(
    id                  UUID PRIMARY KEY,
    season_id           UUID         NOT NULL REFERENCES seasons (id) ON DELETE CASCADE,
    episode_number      INTEGER      NOT NULL CHECK (episode_number > 0),
    title               VARCHAR(255) NOT NULL,
    synopsis            TEXT,
    duration_in_minutes INTEGER      NOT NULL CHECK (duration_in_minutes > 0),
    release_date        DATE,
    thumbnail_url       VARCHAR(500),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    deleted_at          TIMESTAMPTZ
);

CREATE UNIQUE INDEX uq_episodes_season_number ON episodes (season_id, episode_number) WHERE deleted_at IS NULL;

-- 7. Créditos Unificados (Elenco/Equipe do Título OU de um Episódio específico)
CREATE TABLE credits
(
    id             UUID PRIMARY KEY,
    person_id      UUID        NOT NULL REFERENCES people (id) ON DELETE RESTRICT,
    title_id       UUID REFERENCES titles (id) ON DELETE CASCADE,
    episode_id     UUID REFERENCES episodes (id) ON DELETE CASCADE,
    role           VARCHAR(30) NOT NULL, -- ACTOR, VOICE_ACTOR, DIRECTOR, WRITER, PRODUCER, CREATOR
    character_name VARCHAR(150),
    display_order  INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT chk_credit_single_target CHECK (
        (title_id IS NOT NULL AND episode_id IS NULL) OR
        (title_id IS NULL AND episode_id IS NOT NULL)
        )
);

CREATE INDEX idx_credits_title ON credits (title_id, display_order) WHERE title_id IS NOT NULL;
CREATE INDEX idx_credits_episode ON credits (episode_id, display_order) WHERE episode_id IS NOT NULL;
CREATE INDEX idx_credits_person ON credits (person_id);

-- 8. Tabela Outbox para Kafka (Garante atomicidade entre salvar no banco e publicar evento)
CREATE TABLE outbox_events
(
    id             UUID PRIMARY KEY,
    aggregate_type VARCHAR(50) NOT NULL,
    aggregate_id   UUID        NOT NULL,
    event_type     VARCHAR(50) NOT NULL,
    payload        JSONB       NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at   TIMESTAMPTZ
);

CREATE INDEX idx_outbox_unprocessed ON outbox_events (created_at ASC) WHERE processed_at IS NULL;
