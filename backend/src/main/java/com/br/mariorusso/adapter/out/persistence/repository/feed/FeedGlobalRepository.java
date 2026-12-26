package com.br.mariorusso.adapter.out.persistence.repository.feed;

import com.br.mariorusso.adapter.out.persistence.entity.PublicacaoEntity;
import com.br.mariorusso.application.ports.out.BuscaFeedGlobalRespository;
import com.br.mariorusso.domain.model.Comentario;
import com.br.mariorusso.domain.model.Curtida;
import com.br.mariorusso.domain.model.FeedItem;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.domain.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class FeedGlobalRepository implements BuscaFeedGlobalRespository {

    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    @Inject
    EntityManager entityManager;

    @Override
    public List<Publicacao> buscarPublicacoes(int pagina, int tamanhoPagina) {
        List<PublicacaoEntity> publicacoes = buscarPaginaPublicacoesComAutor(pagina, tamanhoPagina);
        if (publicacoes.isEmpty()) {
            return List.of();
        }

        List<Long> ids = publicacoes.stream().map(p -> p.id).toList();

        List<Object[]> comentariosRows = entityManager.createQuery(
                        "SELECT c.id, c.conteudo, c.dataComentario, c.publicacao.id, u.id, u.nome, u.email " +
                                "FROM ComentarioEntity c " +
                                "JOIN c.usuario u " +
                                "WHERE c.publicacao.id IN :ids " +
                                "ORDER BY c.dataComentario DESC, c.id DESC",
                        Object[].class
                )
                .setParameter("ids", ids)
                .getResultList();

        Map<Long, List<Comentario>> comentariosPorPub = new HashMap<>();
        for (Object[] row : comentariosRows) {
            Long pubId = (Long) row[3];
            Usuario autor = new Usuario();
            autor.setId((Long) row[4]);
            autor.setNome((String) row[5]);
            autor.setEmail((String) row[6]);

            Publicacao pubRef = new Publicacao();
            pubRef.setId(pubId);

            Comentario comentario = new Comentario();
            comentario.setId((Long) row[0]);
            comentario.setConteudo((String) row[1]);
            comentario.setDataComentario((LocalDateTime) row[2]);
            comentario.setUsuario(autor);
            comentario.setPublicacao(pubRef);

            comentariosPorPub.computeIfAbsent(pubId, k -> new ArrayList<>()).add(comentario);
        }

        List<Object[]> likesRows = entityManager.createQuery(
                        "SELECT l.id, l.criadoEm, l.publicacao.id, l.usuario.id " +
                                "FROM LikeEntity l " +
                                "WHERE l.publicacao.id IN :ids",
                        Object[].class
                )
                .setParameter("ids", ids)
                .getResultList();

        Map<Long, List<Curtida>> likesPorPub = new HashMap<>();
        for (Object[] row : likesRows) {
            Long pubId = (Long) row[2];
            Curtida curtida = new Curtida();
            curtida.setId((Long) row[0]);
            curtida.setDataLike((LocalDateTime) row[1]);
            curtida.setPublicacao(pubId);
            curtida.setUsuario((Long) row[3]);

            likesPorPub.computeIfAbsent(pubId, k -> new ArrayList<>()).add(curtida);
        }

        List<Publicacao> resultado = new ArrayList<>(publicacoes.size());
        for (PublicacaoEntity entity : publicacoes) {
            Publicacao publicacao = new Publicacao();
            publicacao.setId(entity.id);
            publicacao.setConteudo(entity.conteudo);
            publicacao.setDataPublicacao(entity.dataPublicacao);
            publicacao.setUsuario(entity.usuario.toDomain());
            publicacao.setComentarios(comentariosPorPub.getOrDefault(entity.id, List.of()));
            publicacao.setLikes(likesPorPub.getOrDefault(entity.id, List.of()));
            resultado.add(publicacao);
        }

        return resultado;
    }

    @Override
    public List<FeedItem> buscarFeedResumido(int pagina, int tamanhoPagina, Long usuarioLogadoId) {
        List<PublicacaoEntity> publicacoes = buscarPaginaPublicacoesComAutor(pagina, tamanhoPagina);
        if (publicacoes.isEmpty()) {
            return List.of();
        }

        List<Long> ids = publicacoes.stream().map(p -> p.id).toList();

        Map<Long, Long> likesPorPub = new HashMap<>();
        List<Object[]> likesCounts = entityManager.createQuery(
                        "SELECT l.publicacao.id, COUNT(l.id) " +
                                "FROM LikeEntity l " +
                                "WHERE l.publicacao.id IN :ids " +
                                "GROUP BY l.publicacao.id",
                        Object[].class
                )
                .setParameter("ids", ids)
                .getResultList();
        for (Object[] row : likesCounts) {
            likesPorPub.put((Long) row[0], ((Number) row[1]).longValue());
        }

        Map<Long, Long> comentariosPorPub = new HashMap<>();
        List<Object[]> comentariosCounts = entityManager.createQuery(
                        "SELECT c.publicacao.id, COUNT(c.id) " +
                                "FROM ComentarioEntity c " +
                                "WHERE c.publicacao.id IN :ids " +
                                "GROUP BY c.publicacao.id",
                        Object[].class
                )
                .setParameter("ids", ids)
                .getResultList();
        for (Object[] row : comentariosCounts) {
            comentariosPorPub.put((Long) row[0], ((Number) row[1]).longValue());
        }

        Set<Long> curtidasDoUsuario = new HashSet<>();
        if (usuarioLogadoId != null) {
            List<Long> curtidasIds = entityManager.createQuery(
                            "SELECT l.publicacao.id " +
                                    "FROM LikeEntity l " +
                                    "WHERE l.usuario.id = :usuarioId AND l.publicacao.id IN :ids",
                            Long.class
                    )
                    .setParameter("usuarioId", usuarioLogadoId)
                    .setParameter("ids", ids)
                    .getResultList();
            curtidasDoUsuario.addAll(curtidasIds);
        }

        List<FeedItem> resultado = new ArrayList<>(publicacoes.size());
        for (PublicacaoEntity entity : publicacoes) {
            resultado.add(new FeedItem(
                    entity.id,
                    entity.usuario.toDomain(),
                    entity.conteudo,
                    entity.dataPublicacao,
                    likesPorPub.getOrDefault(entity.id, 0L),
                    comentariosPorPub.getOrDefault(entity.id, 0L),
                    curtidasDoUsuario.contains(entity.id)
            ));
        }

        return resultado;
    }

    private List<PublicacaoEntity> buscarPaginaPublicacoesComAutor(int pagina, int tamanhoPagina) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanhoSeguro = Math.clamp(tamanhoPagina, 1, TAMANHO_MAXIMO_PAGINA);

        return entityManager.createQuery(
                        "SELECT p FROM PublicacaoEntity p " +
                                "JOIN FETCH p.usuario " +
                                "ORDER BY p.dataPublicacao DESC, p.id DESC",
                        PublicacaoEntity.class
                )
                .setFirstResult(paginaSegura * tamanhoSeguro)
                .setMaxResults(tamanhoSeguro)
                .getResultList();
    }
}
