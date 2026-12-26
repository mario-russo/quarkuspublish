package com.br.mariorusso.adapter.in.rest.feed;

import com.br.mariorusso.adapter.in.rest.publicacao.PublicacaoDtoOut;
import com.br.mariorusso.application.ports.in.IFeedGlobalUseCase;
import com.br.mariorusso.domain.model.FeedItem;
import com.br.mariorusso.domain.model.Publicacao;
import jakarta.inject.Inject;
import jakarta.json.JsonNumber;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Path("/feed")
public class FeedGlobalResource {

    @Inject
    IFeedGlobalUseCase feedUseCase;

    @Inject
    JsonWebToken jwt;

    @Path("/global")
    @GET
    public Response buscaFeed(
            @QueryParam("pagina") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @DefaultValue("20") int tamanho
    ) {
        Long usuarioLogadoId = extrairUsuarioLogadoId();
        List<FeedItem> itens = feedUseCase.buscarFeedResumido(pagina, tamanho, usuarioLogadoId);
        List<FeedItemDtoOut> response = itens.stream()
                .map(FeedItemDtoOut::from)
                .toList();
        return Response.ok(response).build();
    }

    @Path("/global/completo")
    @GET
    public Response buscaFeedCompleto(
            @QueryParam("pagina") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @DefaultValue("20") int tamanho
    ) {
        List<Publicacao> publicacoes = feedUseCase.buscarFeedGlobal(pagina, tamanho);
        List<PublicacaoDtoOut> response = publicacoes.stream()
                .map(PublicacaoDtoOut::dtoOut)
                .toList();
        return Response.ok(response).build();
    }

    private Long extrairUsuarioLogadoId() {
        if (jwt == null || jwt.getRawToken() == null) {
            return null;
        }
        Object rawId = jwt.getClaim("id");
        if (rawId instanceof JsonNumber jsonNumber) {
            return jsonNumber.longValue();
        }
        if (rawId instanceof Number number) {
            return number.longValue();
        }
        if (rawId instanceof String str && !str.isBlank()) {
            return Long.valueOf(str);
        }
        return null;
    }
}
