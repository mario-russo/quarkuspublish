package com.br.mariorusso.application.ports.in;

import com.br.mariorusso.domain.model.FeedItem;
import com.br.mariorusso.domain.model.Publicacao;

import java.util.List;

public interface IFeedGlobalUseCase {

    List<Publicacao> buscarFeedGlobal(int pagina, int tamanhoPagina);

    List<FeedItem> buscarFeedResumido(int pagina, int tamanhoPagina, Long usuarioLogadoId);
}
