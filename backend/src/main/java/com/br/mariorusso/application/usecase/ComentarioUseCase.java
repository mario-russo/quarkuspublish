package com.br.mariorusso.application.usecase;

import java.util.List;

import com.br.mariorusso.adapter.out.persistence.repository.ComentarioRepository;
import com.br.mariorusso.domain.model.Comentario;
import com.br.mariorusso.application.ports.out.RepositoryCore;
import com.br.mariorusso.application.ports.in.ServiceCore;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;


@ApplicationScoped
public class ComentarioUseCase implements ServiceCore<Comentario>{

    @Inject
    RepositoryCore<Comentario> repository;

    @Override
    public void save(Comentario object) {   
        repository.save(object);
        
    }

    @Override
    public void update(Comentario object) {
        repository.update(object);
    }

    @Override
    public void delete(Comentario object) {
        repository.delete(object);
    }

    @Override
    public Comentario findById(Long id) {
        return repository.findById(id);

    }

    @Override
    public List<Comentario> findAll() {
       return repository.findAll();
    }

    public List<Comentario> findByPublicacaoId(Long publicacaoId, int pagina, int tamanhoPagina) {
        ComentarioRepository comentarioRepository = (ComentarioRepository) repository;
        return comentarioRepository.findByPublicacaoId(publicacaoId, pagina, tamanhoPagina);
    }

}
