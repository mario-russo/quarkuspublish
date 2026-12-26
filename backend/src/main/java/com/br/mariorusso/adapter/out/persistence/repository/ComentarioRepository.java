package com.br.mariorusso.adapter.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.br.mariorusso.domain.model.Comentario;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.domain.model.Usuario;
import com.br.mariorusso.application.ports.out.RepositoryCore;
import com.br.mariorusso.adapter.out.persistence.entity.ComentarioEntity;
import com.br.mariorusso.adapter.out.persistence.entity.PublicacaoEntity;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ComentarioRepository implements RepositoryCore<Comentario> {

    private static final int TAMANHO_MAXIMO_PAGINA = 100;

    @Inject
    EntityManager entityManager;

    @Override
    @Transactional
    public void save(Comentario object) {

        ComentarioEntity fromDomain = ComentarioEntity.fromDomain(object);
        fromDomain.persist();
    }

    @Override
    @Transactional
    public void update(Comentario object) {
        ComentarioEntity comentario = ComentarioEntity.findById(object.getId());
        if(comentario == null){
            throw new IllegalArgumentException("Publicação não encontrado");
        }
        comentario.conteudo =object.getConteudo();
        comentario.dataComentario = object.getDataComentario();
        comentario.publicacao = PublicacaoEntity.fromDomain(object.getPublicacao());
        comentario.persist();
    }

    @Override
    @Transactional
    public void delete(Comentario object) {
        ComentarioEntity comentario = ComentarioEntity.findById(object.getId());
        if(comentario == null){
            throw new IllegalArgumentException("Publicação não encontrado");
        }
        comentario.delete();
    }

    @Override
    public Comentario findById(Long id) {
        ComentarioEntity comentario = ComentarioEntity.findById(id);
        return comentario.toDomain();
    }

    @Override
    public List<Comentario> findAll() {
        List<ComentarioEntity> comentarios = ComentarioEntity.listAll();
        List<Comentario> objeto = comentarios.stream().map(ComentarioEntity::toDomain).toList();
        return objeto;
    }

    public List<Comentario> findByPublicacaoId(Long publicacaoId, int pagina, int tamanhoPagina) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanhoSeguro = Math.clamp(tamanhoPagina, 1, TAMANHO_MAXIMO_PAGINA);

        List<Object[]> rows = entityManager.createQuery(
                        "SELECT c.id, c.conteudo, c.dataComentario, c.publicacao.id, u.id, u.nome, u.email " +
                                "FROM ComentarioEntity c " +
                                "JOIN c.usuario u " +
                                "WHERE c.publicacao.id = :publicacaoId " +
                                "ORDER BY c.dataComentario DESC, c.id DESC",
                        Object[].class
                )
                .setParameter("publicacaoId", publicacaoId)
                .setFirstResult(paginaSegura * tamanhoSeguro)
                .setMaxResults(tamanhoSeguro)
                .getResultList();

        List<Comentario> resultado = new ArrayList<>(rows.size());
        for (Object[] row : rows) {
            Usuario autor = new Usuario();
            autor.setId((Long) row[4]);
            autor.setNome((String) row[5]);
            autor.setEmail((String) row[6]);

            Publicacao pubRef = new Publicacao();
            pubRef.setId((Long) row[3]);

            Comentario comentario = new Comentario();
            comentario.setId((Long) row[0]);
            comentario.setConteudo((String) row[1]);
            comentario.setDataComentario((LocalDateTime) row[2]);
            comentario.setUsuario(autor);
            comentario.setPublicacao(pubRef);
            resultado.add(comentario);
        }

        return resultado;
    }

}
