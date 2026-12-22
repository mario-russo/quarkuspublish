create index if not exists idx_publicacao_data_id
    on publicacao (data_publicacao desc, id desc);

create index if not exists idx_publicacao_usuario_data
    on publicacao (usuario_id, data_publicacao desc);

create index if not exists idx_comentario_publicacao_data
    on comentario (publicacao_id, data_comentario desc, id desc);

create index if not exists idx_comentario_usuario_id
    on comentario (usuario_id);

create index if not exists idx_curtida_publicacao_id
    on curtida (publicacao_id);
