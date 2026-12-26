INSERT INTO usuarios (nome, email, senha, roles)
SELECT
    'Usuario ' || i,
    'usuario' || i || '@email.com',
    '123456',
    ARRAY[1]::smallint[]
FROM generate_series(1,50000) i;

INSERT INTO publicacao
(conteudo, data_publicacao, usuario_id)
SELECT
    md5(random()::text),
    NOW() - (random() * interval '365 days'),
    floor(random()*50000 + 1)
FROM generate_series(1,500000);


INSERT INTO comentario
(conteudo, data_comentario, publicacao_id, usuario_id)
SELECT
    md5(random()::text),
    NOW() - (random() * interval '365 days'),
    floor(random()*500000 + 1),
    floor(random()*50000 + 1)
FROM generate_series(1,2000000);


INSERT INTO perfil (titulo, sobre, usuario_id)
SELECT
    'Desenvolvedor ' || id,
    'Descrição do perfil do usuário ' || id,
    id
FROM usuarios;


INSERT INTO curtida
(criado_em, publicacao_id, usuario_id)
SELECT
    NOW() - (random() * interval '365 days'),
    floor(random()*500000 + 1),
    floor(random()*50000 + 1)
FROM generate_series(1,7000000)
ON CONFLICT (usuario_id, publicacao_id)
DO NOTHING;