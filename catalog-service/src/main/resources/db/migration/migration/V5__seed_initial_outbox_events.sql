-- =============================================================================
-- V5: Enfileira os 5 títulos iniciais na tabela outbox_events para envio ao Kafka
-- =============================================================================

INSERT INTO outbox_events (id, aggregate_type, aggregate_id, event_type, payload, created_at)
VALUES

-- 1. Oppenheimer (MOVIE)
('01950000-0000-7000-8000-000000000901', 'TITLE', '01950000-0000-7000-8000-000000000201', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000901",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000201",
     "originalTitle": "Oppenheimer",
     "localizedTitle": "Oppenheimer",
     "synopsis": "A história do físico teórico J. Robert Oppenheimer e o desenvolvimento da primeira bomba atômica.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_16",
     "durationInMinutes": 180,
     "releaseDate": "2023-07-21",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000501",
         "personId": "01950000-0000-7000-8000-000000000101",
         "personName": "Christopher Nolan",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000502",
         "personId": "01950000-0000-7000-8000-000000000102",
         "personName": "Cillian Murphy",
         "role": "ACTOR",
         "characterName": "J. Robert Oppenheimer",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 2. Free Solo (MOVIE - Documentário)
('01950000-0000-7000-8000-000000000902', 'TITLE', '01950000-0000-7000-8000-000000000202', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000902",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000202",
     "originalTitle": "Free Solo",
     "localizedTitle": "Free Solo",
     "synopsis": "Documentário acompanha Alex Honnold em sua tentativa histórica de escalar o El Capitan sem cordas.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_10",
     "durationInMinutes": 100,
     "releaseDate": "2018-09-28",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000004",
         "name": "Documentário",
         "slug": "documentario"
       },
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000503",
         "personId": "01950000-0000-7000-8000-000000000108",
         "personName": "Elizabeth Chai Vasarhelyi",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000504",
         "personId": "01950000-0000-7000-8000-000000000109",
         "personName": "Alex Honnold",
         "role": "ACTOR",
         "characterName": "Alex Honnold (Self)",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 3. Dune: Part Two (MOVIE)
('01950000-0000-7000-8000-000000000906', 'TITLE', '01950000-0000-7000-8000-000000000206', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000906",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000206",
     "originalTitle": "Dune: Part Two",
     "localizedTitle": "Duna: Parte Dois",
     "synopsis": "Paul Atreides se une a Chani e aos Fremen em busca de vingança contra os conspiradores que destruíram sua família.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_14",
     "durationInMinutes": 166,
     "releaseDate": "2024-02-29",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000007",
         "name": "Ficção Científica",
         "slug": "ficcao-cientifica"
       },
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000520",
         "personId": "01950000-0000-7000-8000-000000000120",
         "personName": "Denis Villeneuve",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000521",
         "personId": "01950000-0000-7000-8000-000000000121",
         "personName": "Timothée Chalamet",
         "role": "ACTOR",
         "characterName": "Paul Atreides",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 4. Man of Steel / Superman 2013 (MOVIE)
('01950000-0000-7000-8000-000000000907', 'TITLE', '01950000-0000-7000-8000-000000000207', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000907",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000207",
     "originalTitle": "Man of Steel",
     "localizedTitle": "O Homem de Aço",
     "synopsis": "Clark Kent descobre suas origens alienígenas e precisa defender a Terra da invasão do General Zod.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_12",
     "durationInMinutes": 143,
     "releaseDate": "2013-06-14",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000001",
         "name": "Ação",
         "slug": "acao"
       },
       {
         "id": "01950000-0000-7000-8000-000000000007",
         "name": "Ficção Científica",
         "slug": "ficcao-cientifica"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000522",
         "personId": "01950000-0000-7000-8000-000000000122",
         "personName": "Zack Snyder",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000523",
         "personId": "01950000-0000-7000-8000-000000000123",
         "personName": "Henry Cavill",
         "role": "ACTOR",
         "characterName": "Clark Kent / Kal-El",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 5. The Godfather / O Poderoso Chefão 1 (MOVIE)
('01950000-0000-7000-8000-000000000908', 'TITLE', '01950000-0000-7000-8000-000000000208', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000908",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000208",
     "originalTitle": "The Godfather",
     "localizedTitle": "O Poderoso Chefão",
     "synopsis": "O patriarca idoso de uma dinastia do crime organizado transfere o controle de seu império clandestino para seu filho relutante.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_16",
     "durationInMinutes": 175,
     "releaseDate": "1972-03-24",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000524",
         "personId": "01950000-0000-7000-8000-000000000124",
         "personName": "Francis Ford Coppola",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000525",
         "personId": "01950000-0000-7000-8000-000000000125",
         "personName": "Marlon Brando",
         "role": "ACTOR",
         "characterName": "Don Vito Corleone",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 6. Blade Runner 2049 (MOVIE)
('01950000-0000-7000-8000-000000000909', 'TITLE', '01950000-0000-7000-8000-000000000209', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000909",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000209",
     "originalTitle": "Blade Runner 2049",
     "localizedTitle": "Blade Runner 2049",
     "synopsis": "Um jovem blade runner descobre um segredo enterrado há muito tempo que o leva a procurar o desaparecido Rick Deckard.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_16",
     "durationInMinutes": 164,
     "releaseDate": "2017-10-06",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000007",
         "name": "Ficção Científica",
         "slug": "ficcao-cientifica"
       },
       {
         "id": "01950000-0000-7000-8000-000000000008",
         "name": "Suspense",
         "slug": "suspense"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000526",
         "personId": "01950000-0000-7000-8000-000000000120",
         "personName": "Denis Villeneuve",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000527",
         "personId": "01950000-0000-7000-8000-000000000126",
         "personName": "Ryan Gosling",
         "role": "ACTOR",
         "characterName": "Agente K",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 7. Sinners / Pecadores 2025 (MOVIE)
('01950000-0000-7000-8000-000000000910', 'TITLE', '01950000-0000-7000-8000-000000000210', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000910",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000210",
     "originalTitle": "Sinners",
     "localizedTitle": "Pecadores",
     "synopsis": "Tentando deixar suas vidas conturbadas para trás, irmãos gêmeos retornam à sua cidade natal para recomeçar, mas descobrem um mal ainda maior à espreita.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_18",
     "durationInMinutes": 137,
     "releaseDate": "2025-04-18",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000009",
         "name": "Terror",
         "slug": "terror"
       },
       {
         "id": "01950000-0000-7000-8000-000000000008",
         "name": "Suspense",
         "slug": "suspense"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000528",
         "personId": "01950000-0000-7000-8000-000000000127",
         "personName": "Ryan Coogler",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000529",
         "personId": "01950000-0000-7000-8000-000000000128",
         "personName": "Michael B. Jordan",
         "role": "ACTOR",
         "characterName": "Smoke / Stack",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 2. Free Solo (MOVIE - Documentário)
('01950000-0000-7000-8000-000000000902',
 'TITLE',
 '01950000-0000-7000-8000-000000000202',
 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000902",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000202",
     "originalTitle": "Free Solo",
     "localizedTitle": "Free Solo",
     "synopsis": "Documentário acompanha Alex Honnold em sua tentativa histórica de escalar o El Capitan sem cordas.",
     "type": "MOVIE",
     "status": "FINISHED",
     "ageRating": "AGE_10",
     "durationInMinutes": 100,
     "releaseDate": "2018-09-28",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000004",
         "name": "Documentário",
         "slug": "documentario"
       },
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       }
     ],
     "seasons": [],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000503",
         "personId": "01950000-0000-7000-8000-000000000108",
         "personName": "Elizabeth Chai Vasarhelyi",
         "role": "DIRECTOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000504",
         "personId": "01950000-0000-7000-8000-000000000109",
         "personName": "Alex Honnold",
         "role": "ACTOR",
         "characterName": "Alex Honnold (Self)",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb,
 NOW()),

-- 3. Sousou no Frieren (ANIME)
('01950000-0000-7000-8000-000000000903',
 'TITLE',
 '01950000-0000-7000-8000-000000000203',
 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000903",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000203",
     "originalTitle": "Sousou no Frieren",
     "localizedTitle": "Frieren e a Jornada para o Além",
     "synopsis": "Após derrotar o Rei Demônio, a maga elfa Frieren inicia uma jornada para compreender a humanidade.",
     "type": "ANIME",
     "status": "ONGOING",
     "ageRating": "AGE_12",
     "durationInMinutes": 52,
     "releaseDate": "2023-09-29",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       },
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       },
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000301",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2023-09-29",
         "posterUrl": "https://catalogo.com",
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000401",
             "episodeNumber": 1,
             "title": "O Fim da Jornada",
             "synopsis": "O grupo de heróis retorna vitorioso à capital após 10 anos.",
             "durationInMinutes": 28,
             "releaseDate": "2023-09-29",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [
               {
                 "id": "01950000-0000-7000-8000-000000000509",
                 "personId": "01950000-0000-7000-8000-000000000103",
                 "personName": "Keiichiro Saito",
                 "role": "DIRECTOR",
                 "characterName": null,
                 "displayOrder": 0
               }
             ],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           },
           {
             "id": "01950000-0000-7000-8000-000000000402",
             "episodeNumber": 2,
             "title": "Não Precisava Ser Magia",
             "synopsis": "Frieren começa a treinar a jovem aprendiz Fern.",
             "durationInMinutes": 24,
             "releaseDate": "2023-09-29",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000505",
         "personId": "01950000-0000-7000-8000-000000000104",
         "personName": "Atsumi Tanezaki",
         "role": "VOICE_ACTOR",
         "characterName": "Frieren",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb,
 NOW()),

-- 4. Breaking Bad (SERIES)
('01950000-0000-7000-8000-000000000904',
 'TITLE',
 '01950000-0000-7000-8000-000000000204',
 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000904",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000204",
     "originalTitle": "Breaking Bad",
     "localizedTitle": "Breaking Bad: A Química do Mal",
     "synopsis": "Um professor de química diagnosticado com câncer passa a produzir metanfetamina para sustentar sua família.",
     "type": "SERIES",
     "status": "FINISHED",
     "ageRating": "AGE_18",
     "durationInMinutes": 106,
     "releaseDate": "2008-01-20",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       },
       {
         "id": "01950000-0000-7000-8000-000000000008",
         "name": "Suspense",
         "slug": "suspense"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000302",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2008-01-20",
         "posterUrl": "https://catalogo.com",
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000403",
             "episodeNumber": 1,
             "title": "Pilot",
             "synopsis": "Walter White recebe um diagnóstico devastador e toma uma decisão radical.",
             "durationInMinutes": 58,
             "releaseDate": "2008-01-20",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [
               {
                 "id": "01950000-0000-7000-8000-000000000510",
                 "personId": "01950000-0000-7000-8000-000000000106",
                 "personName": "Vince Gilligan",
                 "role": "DIRECTOR",
                 "characterName": null,
                 "displayOrder": 0
               }
             ],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           },
           {
             "id": "01950000-0000-7000-8000-000000000404",
             "episodeNumber": 2,
             "title": "Cat''s in the Bag...",
             "synopsis": "Walter e Jesse lidam com as consequências do primeiro encontro.",
             "durationInMinutes": 48,
             "releaseDate": "2008-01-27",
             "thumbnailUrl": "catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000506",
         "personId": "01950000-0000-7000-8000-000000000106",
         "personName": "Vince Gilligan",
         "role": "CREATOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000507",
         "personId": "01950000-0000-7000-8000-000000000107",
         "personName": "Bryan Cranston",
         "role": "ACTOR",
         "characterName": "Walter White",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 5. Our Planet (SERIES - Documentário)
('01950000-0000-7000-8000-000000000905',
 'TITLE',
 '01950000-0000-7000-8000-000000000205',
 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000905",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000205",
     "originalTitle": "Our Planet",
     "localizedTitle": "Nosso Planeta",
     "synopsis": "Série documental que explora a beleza natural da Terra e os impactos das mudanças climáticas.",
     "type": "SERIES",
     "status": "FINISHED",
     "ageRating": "L",
     "durationInMinutes": 103,
     "releaseDate": "2019-04-05",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000004",
         "name": "Documentário",
         "slug": "documentario"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000303",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2019-04-05",
         "posterUrl": "catalogo.com",
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000405",
             "episodeNumber": 1,
             "title": "One Planet",
             "synopsis": "Uma viagem pelas conexões vitais entre todos os habitats da Terra.",
             "durationInMinutes": 50,
             "releaseDate": "2019-04-05",
             "thumbnailUrl": "catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           },
           {
             "id": "01950000-0000-7000-8000-000000000406",
             "episodeNumber": 2,
             "title": "Frozen Worlds",
             "synopsis": "A vida extrema nas regiões polares e o degelo acelerado.",
             "durationInMinutes": 53,
             "releaseDate": "2019-04-05",
             "thumbnailUrl": "catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000508",
         "personId": "01950000-0000-7000-8000-000000000105",
         "personName": "David Attenborough",
         "role": "VOICE_ACTOR",
         "characterName": "Narrator",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 8. Sousou no Frieren (ANIME)
('01950000-0000-7000-8000-000000000903', 'TITLE', '01950000-0000-7000-8000-000000000203', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000903",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000203",
     "originalTitle": "Sousou no Frieren",
     "localizedTitle": "Frieren e a Jornada para o Além",
     "synopsis": "Após derrotar o Rei Demônio, a maga elfa Frieren inicia uma jornada para compreender a humanidade.",
     "type": "ANIME",
     "status": "ONGOING",
     "ageRating": "AGE_12",
     "durationInMinutes": 52,
     "releaseDate": "2023-09-29",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       },
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       },
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000301",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2023-09-29",
         "posterUrl": "https://catalogo.com",
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000401",
             "episodeNumber": 1,
             "title": "O Fim da Jornada",
             "synopsis": "O grupo de heróis retorna vitorioso à capital após 10 anos.",
             "durationInMinutes": 28,
             "releaseDate": "2023-09-29",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [
               {
                 "id": "01950000-0000-7000-8000-000000000509",
                 "personId": "01950000-0000-7000-8000-000000000103",
                 "personName": "Keiichiro Saito",
                 "role": "DIRECTOR",
                 "characterName": null,
                 "displayOrder": 0
               }
             ],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           },
           {
             "id": "01950000-0000-7000-8000-000000000402",
             "episodeNumber": 2,
             "title": "Não Precisava Ser Magia",
             "synopsis": "Frieren começa a treinar a jovem aprendiz Fern.",
             "durationInMinutes": 24,
             "releaseDate": "2023-09-29",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000505",
         "personId": "01950000-0000-7000-8000-000000000104",
         "personName": "Atsumi Tanezaki",
         "role": "VOICE_ACTOR",
         "characterName": "Frieren",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 9. Bleach (ANIME)
('01950000-0000-7000-8000-000000000911', 'TITLE', '01950000-0000-7000-8000-000000000211', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000911",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000211",
     "originalTitle": "Bleach",
     "localizedTitle": "Bleach",
     "synopsis": "O adolescente Ichigo Kurosaki adquire os poderes de um Ceifador de Almas e passa a proteger os humanos de espíritos malignos.",
     "type": "ANIME",
     "status": "FINISHED",
     "ageRating": "AGE_14",
     "durationInMinutes": 24,
     "releaseDate": "2004-10-05",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000001",
         "name": "Ação",
         "slug": "acao"
       },
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000311",
         "seasonNumber": 1,
         "title": "Temporada 1: O Substituto",
         "releaseDate": "2004-10-05",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000411",
             "episodeNumber": 1,
             "title": "O Dia em que me Tornei um Shinigami",
             "synopsis": "Ichigo conhece Rukia Kuchiki e recebe seus poderes.",
             "durationInMinutes": 24,
             "releaseDate": "2004-10-05",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000530",
         "personId": "01950000-0000-7000-8000-000000000129",
         "personName": "Masakazu Morita",
         "role": "VOICE_ACTOR",
         "characterName": "Ichigo Kurosaki",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 10. Berserk (ANIME)
('01950000-0000-7000-8000-000000000912', 'TITLE', '01950000-0000-7000-8000-000000000212', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000912",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000212",
     "originalTitle": "Kenpuu Denki Berserk",
     "localizedTitle": "Berserk",
     "synopsis": "Guts, um mercenário solitário marcado pelo destino, junta-se ao Bando do Falcão em um mundo medieval brutal e sombrio.",
     "type": "ANIME",
     "status": "FINISHED",
     "ageRating": "AGE_18",
     "durationInMinutes": 25,
     "releaseDate": "1997-10-07",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       },
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000312",
         "seasonNumber": 1,
         "title": "Arco da Era de Ouro",
         "releaseDate": "1997-10-07",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000412",
             "episodeNumber": 1,
             "title": "O Espadachim Negro",
             "synopsis": "Guts enfrenta o apóstolo Barão Serpente em uma taverna.",
             "durationInMinutes": 25,
             "releaseDate": "1997-10-07",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000531",
         "personId": "01950000-0000-7000-8000-000000000130",
         "personName": "Nobutoshi Canna",
         "role": "VOICE_ACTOR",
         "characterName": "Guts",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 11. Black Clover (ANIME)
('01950000-0000-7000-8000-000000000913', 'TITLE', '01950000-0000-7000-8000-000000000213', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000913",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000213",
     "originalTitle": "Black Clover",
     "localizedTitle": "Black Clover",
     "synopsis": "Asta, um garoto nascido sem magia em um mundo onde ela é tudo, treina incansavelmente para se tornar o Rei Mago.",
     "type": "ANIME",
     "status": "ONGOING",
     "ageRating": "AGE_12",
     "durationInMinutes": 24,
     "releaseDate": "2017-10-03",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000001",
         "name": "Ação",
         "slug": "acao"
       },
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000313",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2017-10-03",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000413",
             "episodeNumber": 1,
             "title": "Asta e Yuno",
             "synopsis": "Dois órfãos criados juntos na igreja de Hage recebem seus grimórios.",
             "durationInMinutes": 24,
             "releaseDate": "2017-10-03",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000532",
         "personId": "01950000-0000-7000-8000-000000000131",
         "personName": "Gakuto Kajiwara",
         "role": "VOICE_ACTOR",
         "characterName": "Asta",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 12. Jujutsu Kaisen (ANIME)
('01950000-0000-7000-8000-000000000914', 'TITLE', '01950000-0000-7000-8000-000000000214', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000914",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000214",
     "originalTitle": "Jujutsu Kaisen",
     "localizedTitle": "Jujutsu Kaisen",
     "synopsis": "Yuji Itadori engole um talismã amaldiçoado e entra para uma escola secreta de feiticeiros jujutsu para combater maldições.",
     "type": "ANIME",
     "status": "ONGOING",
     "ageRating": "AGE_16",
     "durationInMinutes": 24,
     "releaseDate": "2020-10-03",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000001",
         "name": "Ação",
         "slug": "acao"
       },
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000314",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2020-10-03",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000414",
             "episodeNumber": 1,
             "title": "Ryomen Sukuna",
             "synopsis": "Yuji Itadori engole o dedo do Rei das Maldições para salvar seus amigos.",
             "durationInMinutes": 24,
             "releaseDate": "2020-10-03",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000533",
         "personId": "01950000-0000-7000-8000-000000000132",
         "personName": "Junya Enoki",
         "role": "VOICE_ACTOR",
         "characterName": "Yuji Itadori",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),
-- 13. Attack on Titan (ANIME)
('01950000-0000-7000-8000-000000000915', 'TITLE', '01950000-0000-7000-8000-000000000215', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000915",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000215",
     "originalTitle": "Shingeki no Kyojin",
     "localizedTitle": "Attack on Titan",
     "synopsis": "A humanidade vive cercada por muralhas gigantescas para se proteger de Titãs devoradores de humanos.",
     "type": "ANIME",
     "status": "FINISHED",
     "ageRating": "AGE_18",
     "durationInMinutes": 24,
     "releaseDate": "2013-04-07",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000001",
         "name": "Ação",
         "slug": "acao"
       },
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000315",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2013-04-07",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000415",
             "episodeNumber": 1,
             "title": "Para Você, Daqui a 2000 Anos",
             "synopsis": "Após cem anos de paz, o Titã Colossal rompe a Muralha Maria.",
             "durationInMinutes": 24,
             "releaseDate": "2013-04-07",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000534",
         "personId": "01950000-0000-7000-8000-000000000133",
         "personName": "Yuki Kaji",
         "role": "VOICE_ACTOR",
         "characterName": "Eren Yeager",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 14. Breaking Bad (SERIES)
('01950000-0000-7000-8000-000000000904', 'TITLE', '01950000-0000-7000-8000-000000000204', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000904",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000204",
     "originalTitle": "Breaking Bad",
     "localizedTitle": "Breaking Bad: A Química do Mal",
     "synopsis": "Um professor de química diagnosticado com câncer passa a produzir metanfetamina para sustentar sua família.",
     "type": "SERIES",
     "status": "FINISHED",
     "ageRating": "AGE_18",
     "durationInMinutes": 106,
     "releaseDate": "2008-01-20",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       },
       {
         "id": "01950000-0000-7000-8000-000000000008",
         "name": "Suspense",
         "slug": "suspense"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000302",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2008-01-20",
         "posterUrl": "https://catalogo.com",
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000403",
             "episodeNumber": 1,
             "title": "Pilot",
             "synopsis": "Walter White recebe um diagnóstico devastador e toma uma decisão radical.",
             "durationInMinutes": 58,
             "releaseDate": "2008-01-20",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [
               {
                 "id": "01950000-0000-7000-8000-000000000510",
                 "personId": "01950000-0000-7000-8000-000000000106",
                 "personName": "Vince Gilligan",
                 "role": "DIRECTOR",
                 "characterName": null,
                 "displayOrder": 0
               }
             ],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           },
           {
             "id": "01950000-0000-7000-8000-000000000404",
             "episodeNumber": 2,
             "title": "Cat''s in the Bag...",
             "synopsis": "Walter e Jesse lidam com as consequências do primeiro encontro.",
             "durationInMinutes": 48,
             "releaseDate": "2008-01-27",
             "thumbnailUrl": "https://catalogo.com",
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000506",
         "personId": "01950000-0000-7000-8000-000000000106",
         "personName": "Vince Gilligan",
         "role": "CREATOR",
         "characterName": null,
         "displayOrder": 0
       },
       {
         "id": "01950000-0000-7000-8000-000000000507",
         "personId": "01950000-0000-7000-8000-000000000107",
         "personName": "Bryan Cranston",
         "role": "ACTOR",
         "characterName": "Walter White",
         "displayOrder": 1
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 15. The Office (SERIES)
('01950000-0000-7000-8000-000000000916', 'TITLE', '01950000-0000-7000-8000-000000000216', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000916",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000216",
     "originalTitle": "The Office",
     "localizedTitle": "The Office (US)",
     "synopsis": "Um falso documentário sobre o cotidiano excêntrico dos funcionários da filial de Scranton da empresa de papel Dunder Mifflin.",
     "type": "SERIES",
     "status": "FINISHED",
     "ageRating": "AGE_12",
     "durationInMinutes": 23,
     "releaseDate": "2005-03-24",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000003",
         "name": "Comédia",
         "slug": "comedia"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000316",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2005-03-24",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000416",
             "episodeNumber": 1,
             "title": "Pilot",
             "synopsis": "Uma equipe de documentário chega ao escritório da Dunder Mifflin.",
             "durationInMinutes": 23,
             "releaseDate": "2005-03-24",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000535",
         "personId": "01950000-0000-7000-8000-000000000134",
         "personName": "Steve Carell",
         "role": "ACTOR",
         "characterName": "Michael Scott",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 16. Hacks (SERIES)
('01950000-0000-7000-8000-000000000917', 'TITLE', '01950000-0000-7000-8000-000000000217', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000917",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000217",
     "originalTitle": "Hacks",
     "localizedTitle": "Hacks",
     "synopsis": "A relação mentora-pupila entre Deborah Vance, uma lendária comediante de Las Vegas, e Ava, uma jovem roteirista.",
     "type": "SERIES",
     "status": "ONGOING",
     "ageRating": "AGE_16",
     "durationInMinutes": 34,
     "releaseDate": "2021-05-13",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000003",
         "name": "Comédia",
         "slug": "comedia"
       },
       {
         "id": "01950000-0000-7000-8000-000000000005",
         "name": "Drama",
         "slug": "drama"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000317",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2021-05-13",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000417",
             "episodeNumber": 1,
             "title": "There Is No Line",
             "synopsis": "Deborah Vance tenta salvar sua residência em Las Vegas com a ajuda de Ava.",
             "durationInMinutes": 34,
             "releaseDate": "2021-05-13",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000536",
         "personId": "01950000-0000-7000-8000-000000000135",
         "personName": "Jean Smart",
         "role": "ACTOR",
         "characterName": "Deborah Vance",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),

-- 17. Fallout (SERIES)
('01950000-0000-7000-8000-000000000918', 'TITLE', '01950000-0000-7000-8000-000000000218', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000918",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000218",
     "originalTitle": "Fallout",
     "localizedTitle": "Fallout",
     "synopsis": "Duzentos anos após o apocalipse nuclear, moradores de abrigos subterrâneos precisam retornar à superfície irradiada.",
     "type": "SERIES",
     "status": "ONGOING",
     "ageRating": "AGE_18",
     "durationInMinutes": 74,
     "releaseDate": "2024-04-10",
     "posterUrl": "https://catalogo.com",
     "bannerUrl": "https://catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000007",
         "name": "Ficção Científica",
         "slug": "ficcao-cientifica"
       },
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000318",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2024-04-10",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000418",
             "episodeNumber": 1,
             "title": "The End",
             "synopsis": "Lucy deixa o Refúgio 33 em busca de seu pai sequestrado.",
             "durationInMinutes": 74,
             "releaseDate": "2024-04-10",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000537",
         "personId": "01950000-0000-7000-8000-000000000136",
         "personName": "Ella Purnell",
         "role": "ACTOR",
         "characterName": "Lucy MacLean",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),
-- 18. Sweetpea (SERIES)
('01950000-0000-7000-8000-000000000919', 'TITLE', '01950000-0000-7000-8000-000000000219', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000919",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000219",
     "originalTitle": "Sweetpea",
     "localizedTitle": "Sweetpea",
     "synopsis": "Rhiannon Lewis passa despercebida por todos até que uma série de eventos a leva a perder o controle e revelar um lado sombrio.",
     "type": "SERIES",
     "status": "ONGOING",
     "ageRating": "AGE_18",
     "durationInMinutes": 45,
     "releaseDate": "2024-10-10",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000008",
         "name": "Suspense",
         "slug": "suspense"
       },
       {
         "id": "01950000-0000-7000-8000-000000000003",
         "name": "Comédia",
         "slug": "comedia"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000319",
         "seasonNumber": 1,
         "title": "Temporada 1",
         "releaseDate": "2024-10-10",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000419",
             "episodeNumber": 1,
             "title": "Sorry for Your Loss",
             "synopsis": "Rhiannon chega ao seu limite após uma série de humilhações.",
             "durationInMinutes": 45,
             "releaseDate": "2024-10-10",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000538",
         "personId": "01950000-0000-7000-8000-000000000136",
         "personName": "Ella Purnell",
         "role": "ACTOR",
         "characterName": "Rhiannon Lewis",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()),
-- 19. A Knight of the Seven Kingdoms / O Cavaleiro dos Sete Reinos HBO (SERIES)
('01950000-0000-7000-8000-000000000920', 'TITLE', '01950000-0000-7000-8000-000000000220', 'TITLE_CREATED',
 '{
   "eventId": "01950000-0000-7000-8000-000000000920",
   "occurredAt": "2026-12-04T16:40:00Z",
   "title": {
     "id": "01950000-0000-7000-8000-000000000220",
     "originalTitle": "A Knight of the Seven Kingdoms",
     "localizedTitle": "O Cavaleiro dos Sete Reinos",
     "synopsis": "Um século antes dos eventos de Game of Thrones, o cavaleiro andante Sor Duncan, o Alto, e seu escudeiro Egg percorrem Westeros.",
     "type": "SERIES",
     "status": "UPCOMING",
     "ageRating": "AGE_16",
     "durationInMinutes": 55,
     "releaseDate": "2026-01-18",
     "posterUrl": "catalogo.com",
     "bannerUrl": "catalogo.com",
     "genres": [
       {
         "id": "01950000-0000-7000-8000-000000000006",
         "name": "Fantasia",
         "slug": "fantasia"
       },
       {
         "id": "01950000-0000-7000-8000-000000000002",
         "name": "Aventura",
         "slug": "aventura"
       }
     ],
     "seasons": [
       {
         "id": "01950000-0000-7000-8000-000000000320",
         "seasonNumber": 1,
         "title": "Temporada 1: O Cavaleiro Andante",
         "releaseDate": "2026-01-18",
         "posterUrl": null,
         "episodes": [
           {
             "id": "01950000-0000-7000-8000-000000000420",
             "episodeNumber": 1,
             "title": "O Torneio de Vaufreixo",
             "synopsis": "Dunk parte rumo ao torneio de Vaufreixo acompanhado do jovem Egg.",
             "durationInMinutes": 55,
             "releaseDate": "2026-01-18",
             "thumbnailUrl": null,
             "credits": [],
             "createdAt": "2026-12-04T16:40:00Z",
             "updatedAt": "2026-12-04T16:40:00Z",
             "deletedAt": null
           }
         ],
         "createdAt": "2026-12-04T16:40:00Z",
         "updatedAt": "2026-12-04T16:40:00Z",
         "deletedAt": null
       }
     ],
     "credits": [
       {
         "id": "01950000-0000-7000-8000-000000000539",
         "personId": "01950000-0000-7000-8000-000000000137",
         "personName": "Peter Claffey",
         "role": "ACTOR",
         "characterName": "Sor Duncan, o Alto",
         "displayOrder": 0
       }
     ],
     "createdAt": "2026-12-04T16:40:00Z",
     "updatedAt": "2026-12-04T16:40:00Z",
     "deletedAt": null,
     "createdBy": "seed-admin",
     "updatedBy": "seed-admin"
   }
 }'::jsonb, NOW()) ON CONFLICT (id) DO NOTHING;
