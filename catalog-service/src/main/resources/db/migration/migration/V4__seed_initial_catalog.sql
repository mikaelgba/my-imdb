-- 1. PESSOAS (Diretores, Atores e Dubladores)
INSERT INTO people (id, name, bio, birth_date, photo_url, created_at, updated_at)
VALUES ('01950000-0000-7000-8000-000000000101', 'Christopher Nolan',
        'Cineasta britânico-americano conhecido por narrativas não lineares.', '1970-07-30', 'https://catalogo.com',
        NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000102', 'Cillian Murphy', 'Ator irlandês vencedor do Oscar por Oppenheimer.',
        '1976-05-25', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000103', 'Keiichiro Saito', 'Diretor japonês de animação.', '1993-02-18',
        'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000104', 'Atsumi Tanezaki', 'Dubladora japonesa (voz de Frieren e Anya Forger).',
        '1990-09-27', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000105', 'David Attenborough',
        'Naturalista e narrador britânico de documentários.', '1926-05-08', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000106', 'Vince Gilligan',
        'Roteirista, produtor e diretor criador de Breaking Bad.', '1967-02-10', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000107', 'Bryan Cranston', 'Ator americano vencedor de múltiplos prêmios Emmy.',
        '1956-03-07', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000108', 'Elizabeth Chai Vasarhelyi',
        'Diretora de documentários vencedora do Oscar.', '1979-01-01', 'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000109', 'Alex Honnold', 'Alpinista norte-americano especialista em solo livre.',
        '1985-08-17', 'https://catalogo.com', NOW(), NOW()) ON CONFLICT (id) DO NOTHING;

-- 2. TÍTULOS (2 Filmes, 1 Documentário, 1 Série e 1 Anime)
INSERT INTO titles (id, original_title, localized_title, synopsis, media_type, status, age_rating,
                    duration_in_minutes, release_date, poster_url, banner_url, created_at, updated_at, created_by,
                    updated_by)
VALUES
-- Título 1: Filme (Oppenheimer)
('01950000-0000-7000-8000-000000000201',
 'Oppenheimer',
 'Oppenheimer',
 'A história do físico teórico J. Robert Oppenheimer e o desenvolvimento da primeira bomba atômica.',
 'MOVIE', 'FINISHED', 'AGE_16', 180, '2023-07-21',
 'https://catalogo.com',
 'https://catalogo.com',
 NOW(), NOW(), 'seed-admin', 'seed-admin'),
-- Título 2: Filme Documentário (Free Solo)
('01950000-0000-7000-8000-000000000202',
 'Free Solo',
 'Free Solo',
 'Documentário acompanha Alex Honnold em sua tentativa histórica de escalar o El Capitan sem cordas.',
 'MOVIE', 'FINISHED', 'AGE_10', 100, '2018-09-28',
 'https://catalogo.com',
 'https://catalogo.com',
 NOW(), NOW(), 'seed-admin', 'seed-admin'),
-- Título 3: Anime (Sousou no Frieren)
('01950000-0000-7000-8000-000000000203',
 'Sousou no Frieren',
 'Frieren e a Jornada para o Além',
 'Após derrotar o Rei Demônio, a maga elfa Frieren inicia uma jornada para compreender a humanidade.',
 'ANIME', 'ONGOING', 'AGE_12', NULL, '2023-09-29',
 'https://catalogo.com',
 'https://catalogo.com',
 NOW(), NOW(), 'seed-admin', 'seed-admin'),
-- Título 4: Série (Breaking Bad)
('01950000-0000-7000-8000-000000000204',
 'Breaking Bad',
 'Breaking Bad: A Química do Mal',
 'Um professor de química diagnosticado com câncer passa a produzir metanfetamina para sustentar sua família.',
 'SERIES', 'FINISHED', 'AGE_18', NULL, '2008-01-20',
 'https://catalogo.com',
 'https://catalogo.com',
 NOW(), NOW(), 'seed-admin', 'seed-admin'),
-- Título 5: Série Documental (Our Planet)
('01950000-0000-7000-8000-000000000205',
 'Our Planet',
 'Nosso Planeta',
 'Série documental que explora a beleza natural da Terra e os impactos das mudanças climáticas.',
 'SERIES', 'FINISHED', 'L', NULL, '2019-04-05',
 'https://catalogo.com',
 'https://catalogo.com',
 NOW(), NOW(), 'seed-admin', 'seed-admin') ON CONFLICT (id) DO NOTHING;

-- 3. VÍNCULO COM GÊNEROS (Usando os IDs da V2)
INSERT INTO title_genres (title_id, genre_id)
VALUES ('01950000-0000-7000-8000-000000000201', '01950000-0000-7000-8000-000000000005'), -- Oppenheimer -> Drama
       ('01950000-0000-7000-8000-000000000202', '01950000-0000-7000-8000-000000000004'), -- Free Solo -> Documentário
       ('01950000-0000-7000-8000-000000000202', '01950000-0000-7000-8000-000000000002'), -- Free Solo -> Aventura
       ('01950000-0000-7000-8000-000000000203', '01950000-0000-7000-8000-000000000002'), -- Frieren -> Aventura
       ('01950000-0000-7000-8000-000000000203', '01950000-0000-7000-8000-000000000006'), -- Frieren -> Fantasia
       ('01950000-0000-7000-8000-000000000203', '01950000-0000-7000-8000-000000000005'), -- Frieren -> Drama
       ('01950000-0000-7000-8000-000000000204', '01950000-0000-7000-8000-000000000005'), -- Breaking Bad -> Drama
       ('01950000-0000-7000-8000-000000000204', '01950000-0000-7000-8000-000000000008'), -- Breaking Bad -> Suspense
       ('01950000-0000-7000-8000-000000000205', '01950000-0000-7000-8000-000000000004')  -- Our Planet -> Documentário
    ON CONFLICT DO NOTHING;

-- 4. TEMPORADAS (Para Frieren, Breaking Bad e Our Planet)
INSERT INTO seasons (id, title_id, season_number, title, release_date, poster_url, created_at, updated_at)
VALUES ('01950000-0000-7000-8000-000000000301', '01950000-0000-7000-8000-000000000203', 1, 'Temporada 1', '2023-09-29',
        'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000302', '01950000-0000-7000-8000-000000000204', 1, 'Temporada 1', '2008-01-20',
        'https://catalogo.com', NOW(), NOW()),
       ('01950000-0000-7000-8000-000000000303', '01950000-0000-7000-8000-000000000205', 1, 'Temporada 1', '2019-04-05',
        'https://catalogo.com', NOW(), NOW()) ON CONFLICT (id) DO NOTHING;

-- 5. EPISÓDIOS (Com durações individuais)
INSERT INTO episodes (id, season_id, episode_number, title, synopsis, duration_in_minutes, release_date, thumbnail_url,
                      created_at, updated_at)
VALUES
-- Episódios de Frieren
('01950000-0000-7000-8000-000000000401', '01950000-0000-7000-8000-000000000301', 1, 'O Fim da Jornada',
 'O grupo de heróis retorna vitorioso à capital após 10 anos.', 28, '2023-09-29', 'https://catalogo.com', NOW(), NOW()),
('01950000-0000-7000-8000-000000000402', '01950000-0000-7000-8000-000000000301', 2, 'Não Precisava Ser Magia',
 'Frieren começa a treinar a jovem aprendiz Fern.', 24, '2023-09-29', 'https://catalogo.com', NOW(), NOW()),
-- Episódios de Breaking Bad
('01950000-0000-7000-8000-000000000403', '01950000-0000-7000-8000-000000000302', 1, 'Pilot',
 'Walter White recebe um diagnóstico devastador e toma uma decisão radical.', 58, '2008-01-20', 'https://catalogo.com',
 NOW(), NOW()),
('01950000-0000-7000-8000-000000000404', '01950000-0000-7000-8000-000000000302', 2, 'Cat''s in the Bag...',
 'Walter e Jesse lidam com as consequências do primeiro encontro.', 48, '2008-01-27', 'https://catalogo.com', NOW(),
 NOW()),
-- Episódios de Our Planet
('01950000-0000-7000-8000-000000000405', '01950000-0000-7000-8000-000000000303', 1, 'One Planet',
 'Uma viagem pelas conexões vitais entre todos os habitats da Terra.', 50, '2019-04-05', 'https://catalogo.com', NOW(),
 NOW()),
('01950000-0000-7000-8000-000000000406', '01950000-0000-7000-8000-000000000303', 2, 'Frozen Worlds',
 'A vida extrema nas regiões polares e o degelo acelerado.', 53, '2019-04-05', 'https://catalogo.com', NOW(),
 NOW()) ON CONFLICT (id) DO NOTHING;

-- 6. CRÉDITOS DO TÍTULO (Elenco Principal e Criadores)
INSERT INTO credits (id, person_id, title_id, episode_id, role, character_name, display_order)
VALUES ('01950000-0000-7000-8000-000000000501', '01950000-0000-7000-8000-000000000101',
        '01950000-0000-7000-8000-000000000201', NULL, 'DIRECTOR', NULL, 0),
       ('01950000-0000-7000-8000-000000000502', '01950000-0000-7000-8000-000000000102',
        '01950000-0000-7000-8000-000000000201', NULL, 'ACTOR', 'J. Robert Oppenheimer', 1),
       ('01950000-0000-7000-8000-000000000503', '01950000-0000-7000-8000-000000000108',
        '01950000-0000-7000-8000-000000000202', NULL, 'DIRECTOR', NULL, 0),
       ('01950000-0000-7000-8000-000000000504', '01950000-0000-7000-8000-000000000109',
        '01950000-0000-7000-8000-000000000202', NULL, 'ACTOR', 'Alex Honnold (Self)', 1),
       ('01950000-0000-7000-8000-000000000505', '01950000-0000-7000-8000-000000000104',
        '01950000-0000-7000-8000-000000000203', NULL, 'VOICE_ACTOR', 'Frieren', 0),
       ('01950000-0000-7000-8000-000000000506', '01950000-0000-7000-8000-000000000106',
        '01950000-0000-7000-8000-000000000204', NULL, 'CREATOR', NULL, 0),
       ('01950000-0000-7000-8000-000000000507', '01950000-0000-7000-8000-000000000107',
        '01950000-0000-7000-8000-000000000204', NULL, 'ACTOR', 'Walter White', 1),
       ('01950000-0000-7000-8000-000000000508', '01950000-0000-7000-8000-000000000105',
        '01950000-0000-7000-8000-000000000205', NULL, 'VOICE_ACTOR', 'Narrator', 0) ON CONFLICT (id) DO NOTHING;

-- 7. CRÉDITOS ESPECÍFICOS DE EPISÓDIO (Diretores de Episódio)
INSERT INTO credits (id, person_id, title_id, episode_id, role, character_name, display_order)
VALUES ('01950000-0000-7000-8000-000000000509', '01950000-0000-7000-8000-000000000103', NULL,
        '01950000-0000-7000-8000-000000000401', 'DIRECTOR', NULL, 0),
       ('01950000-0000-7000-8000-000000000510', '01950000-0000-7000-8000-000000000106', NULL,
        '01950000-0000-7000-8000-000000000403', 'DIRECTOR', NULL, 0) ON CONFLICT (id) DO NOTHING;