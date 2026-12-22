package com.br.mariorusso.adapter.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.br.mariorusso.domain.model.Comentario;
import com.br.mariorusso.domain.model.Curtida;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.domain.model.Usuario;
import com.br.mariorusso.application.ports.out.RepositoryCore;
import com.br.mariorusso.adapter.out.persistence.entity.PublicacaoEntity;

import com.br.mariorusso.adapter.in.rest.exception.NotFoundException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;


@ApplicationScoped
public class PublicacaoRepository implements RepositoryCore<Publicacao> {

    @Inject
    EntityManager entityManager;

    @Transactional
    @Override
    public void save(Publicacao object) {
        PublicacaoEntity entity = PublicacaoEntity.fromDomain(object);
        entity.persist();
    }

    @Transactional
    @Override
    public void update(Publicacao object) {
        PublicacaoEntity entity = PublicacaoEntity.findById(object.getId());
        if (entity == null) {
            throw new NotFoundException("Publicação não Encontrada!");
        }
        entity.conteudo = object.getConteudo();
        entity.persist();
    }

    @Transactional
    @Override
    public void delete(Publicacao object) {
        PublicacaoEntity entity = PublicacaoEntity.findById(object.getId());
        if (entity == null) {
            throw new NotFoundException("Publicação não Encontrada!");
        }
        entity.delete();
    }

    @Override
    public Publicacao findById(Long id) {
        List<PublicacaoEntity> list = entityManager.createQuery(
                        "SELECT p FROM PublicacaoEntity p JOIN FETCH p.usuario WHERE p.id = :id",
                        PublicacaoEntity.class
                )
                .setParameter("id", id)
                .getResultList();
        if (list.isEmpty()) {
            throw new NotFoundException("Publicação não Encontrada!");
        }
        return hydratePublicacoes(list).getFirst();
    }

    @Override
    public List<Publicacao> findAll() {
        List<PublicacaoEntity> publicacoes = entityManager.createQuery(
                        "SELECT p FROM PublicacaoEntity p JOIN FETCH p.usuario ORDER BY p.id ASC",
                        PublicacaoEntity.class
                )
                .getResultList();
        if (publicacoes.isEmpty()) {
            throw new IllegalArgumentException("Publicação não encontrado");
        }
        return hydratePublicacoes(publicacoes);
    }

    public List<Publicacao> findByfild(String key, String value) {
        List<PublicacaoEntity> list = PublicacaoEntity.find(
                "SELECT p FROM PublicacaoEntity p JOIN FETCH p.usuario WHERE p." + key + " = ?1 ORDER BY p.dataPublicacao DESC, p.id DESC",
                value
        ).list();
        return hydratePublicacoes(list);
    }

    public List<Publicacao> findByfild(String key, Long value) {
        List<PublicacaoEntity> list = PublicacaoEntity.find(
                "SELECT p FROM PublicacaoEntity p JOIN FETCH p.usuario WHERE p." + key + " = ?1 ORDER BY p.dataPublicacao DESC, p.id DESC",
                value
        ).list();
        return hydratePublicacoes(list);
    }

    private List<Publicacao> hydratePublicacoes(List<PublicacaoEntity> entities) {
        if (entities.isEmpty()) {
            return List.of();
        }

        List<Long> ids = entities.stream().map(p -> p.id).toList();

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

        List<Publicacao> result = new ArrayList<>(entities.size());
        for (PublicacaoEntity entity : entities) {
            Publicacao publicacao = new Publicacao();
            publicacao.setId(entity.id);
            publicacao.setConteudo(entity.conteudo);
            publicacao.setDataPublicacao(entity.dataPublicacao);
            publicacao.setUsuario(entity.usuario.toDomain());
            publicacao.setComentarios(comentariosPorPub.getOrDefault(entity.id, List.of()));
            publicacao.setLikes(likesPorPub.getOrDefault(entity.id, List.of()));
            result.add(publicacao);
        }

        return result;
    }

}
