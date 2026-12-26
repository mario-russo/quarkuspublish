package com.br.mariorusso.application.ports.out;

import com.br.mariorusso.domain.model.FeedItem;
import com.br.mariorusso.domain.model.Publicacao;

import java.util.List;

public interface BuscaFeedGlobalRespository {
    List<Publicacao> buscarPublicacoes(int pagina, int tamanhoPagina);

    List<FeedItem> buscarFeedResumido(int pagina, int tamanhoPagina, Long usuarioLogadoId);
}
