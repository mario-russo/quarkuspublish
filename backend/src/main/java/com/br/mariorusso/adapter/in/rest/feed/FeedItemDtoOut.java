package com.br.mariorusso.adapter.in.rest.feed;

import com.br.mariorusso.adapter.in.rest.usuario.UsuarioDtoOut;
import com.br.mariorusso.domain.model.FeedItem;
import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.LocalDateTime;

@RegisterForReflection
public record FeedItemDtoOut(
        Long publicacao_id,
        UsuarioDtoOut usuario,
        String conteudo,
        long totalLikes,
        long totalComentarios,
        boolean curtidoPeloUsuario,
        LocalDateTime dataPublicacao
) {
    public static FeedItemDtoOut from(FeedItem item) {
        return new FeedItemDtoOut(
                item.getPublicacaoId(),
                UsuarioDtoOut.dtoOut(item.getUsuario()),
                item.getConteudo(),
                item.getTotalLikes(),
                item.getTotalComentarios(),
                item.isCurtidoPeloUsuario(),
                item.getDataPublicacao()
        );
    }
}
