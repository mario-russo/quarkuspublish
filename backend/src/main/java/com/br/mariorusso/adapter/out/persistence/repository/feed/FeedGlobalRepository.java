package com.br.mariorusso.adapter.out.persistence.repository.feed;

import com.br.mariorusso.adapter.out.persistence.entity.PublicacaoEntity;
import com.br.mariorusso.adapter.out.persistence.entity.UsuarioEntity;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.application.ports.out.BuscaFeedGlobalRespository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@ApplicationScoped
public class FeedGlobalRepository  implements BuscaFeedGlobalRespository {

    @Override
    public List<Publicacao> buscarPublicacoes(int pagina, int tamanhoPagina) {
//        List<PublicacaoEntity> publicacoes =
//                PublicacaoEntity.findAll(
//                                Sort.descending("dataPublicacao"))
//                        .page(Page.of(pagina, tamanhoPagina))
//                        .list();
//        return publicacoes.stream().map(e-> e.toDomain()).toList();
        List<Long> ids = PublicacaoEntity.find(
                        "SELECT p.id FROM PublicacaoEntity p " +
                                "ORDER BY p.dataPublicacao DESC"
                )
                .page(Page.of(pagina, tamanhoPagina))
                .project(Long.class)
                .list();

        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        // 2. Depois, buscar as publicações completas com os IDs
        List<PublicacaoEntity> publicacoes =
                PublicacaoEntity.find(
                                "SELECT DISTINCT p FROM PublicacaoEntity p " +
                                        "LEFT JOIN FETCH p.usuario " +
                                        "LEFT JOIN FETCH p.comentarios c " +
                                        "LEFT JOIN FETCH c.usuario " +
                                        "LEFT JOIN FETCH p.likes l " +
                                        "LEFT JOIN FETCH l.usuario " +
                                        "WHERE p.id IN ?1 " +
                                        "ORDER BY p.dataPublicacao DESC",
                                ids
                        )
                        .list();

        // Manter a ordem original
        Map<Long, PublicacaoEntity> mapa = publicacoes.stream()
                .collect(Collectors.toMap(p -> p.id, p -> p));

        return ids.stream()
                .map(mapa::get)
                .filter(Objects::nonNull)
                .map(PublicacaoEntity::toDomain)
                .collect(Collectors.toList());
    }

    }
}
