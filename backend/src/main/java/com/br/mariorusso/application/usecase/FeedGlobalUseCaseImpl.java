package com.br.mariorusso.application.usecase;

import com.br.mariorusso.domain.model.FeedItem;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.application.ports.out.BuscaFeedGlobalRespository;
import com.br.mariorusso.application.ports.in.IFeedGlobalUseCase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class FeedGlobalUseCaseImpl implements IFeedGlobalUseCase {

    private final BuscaFeedGlobalRespository buscaFeed;

    FeedGlobalUseCaseImpl(BuscaFeedGlobalRespository busca) {
        this.buscaFeed = busca;
    }

    @Override
    public List<Publicacao> buscarFeedGlobal(int pagina, int tamanhoPagina) {
        return buscaFeed.buscarPublicacoes(pagina, tamanhoPagina);
    }

    @Override
    public List<FeedItem> buscarFeedResumido(int pagina, int tamanhoPagina, Long usuarioLogadoId) {
        return buscaFeed.buscarFeedResumido(pagina, tamanhoPagina, usuarioLogadoId);
    }
}
