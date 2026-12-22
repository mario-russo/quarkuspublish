package com.br.mariorusso.adapter.in.rest.comentarios;

import java.time.LocalDateTime;
import java.util.List;


import com.br.mariorusso.application.usecase.ComentarioUseCase;
import com.br.mariorusso.application.usecase.PublicacaoUseCase;
import com.br.mariorusso.application.usecase.UsuarioUseCase;
import com.br.mariorusso.domain.model.Comentario;
import com.br.mariorusso.domain.model.Publicacao;
import com.br.mariorusso.domain.model.Usuario;
import com.br.mariorusso.application.ports.in.ServiceCore;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.Claim;
import org.eclipse.microprofile.jwt.ClaimValue;

@Path("comentarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComentarioResource {

    private final ServiceCore<Comentario> service;
    private final ComentarioUseCase comentarioUseCase;
    private final ServiceCore<Publicacao> servicePub;
    private final ServiceCore<Usuario> serviceUser;

    @Inject
    @Claim("id")
    ClaimValue<Long> clamId;

    @Inject
    public ComentarioResource(ComentarioUseCase service, PublicacaoUseCase servicePub, UsuarioUseCase serviceUser){
        this.service = service;
        this.comentarioUseCase = service;
        this.servicePub = servicePub;
        this.serviceUser = serviceUser;
    }


    @POST
    @RolesAllowed("USER")

    public Response salvaComentrio(ComentarioDtoIn dto){
        try {
            Usuario usuario = serviceUser.findById(clamId.getValue());
            Publicacao publicacao = servicePub.findById(dto.publicacao_id());

            Comentario comentario = new Comentario();
            comentario.setConteudo(dto.conteudo());
            comentario.setDataComentario(LocalDateTime.now());

            comentario.setPublicacao(publicacao);
            comentario.setUsuario(usuario);
            service.save(comentario);

            System.out.println(comentario);

            return Response.ok("comentario salvo").build();

        }catch (Exception e){
            return  Response.status(Response.Status.NOT_FOUND).entity("Erro ao comentar!!!").build();
        }

    }

    @GET
    public Response buscaTodosComentarios(){
       return Response.ok( service.findAll()).build();
    }

    @Path("/{id}")
    @GET
    public Response BuscacomentarioPorId(@PathParam("id")Long id){
        Comentario comentario = service.findById(id);
        return Response.ok(comentario).build();
    }

    @Path("/publicacao/{publicacaoId}")
    @GET
    public Response buscaComentariosPorPublicacao(
            @PathParam("publicacaoId") Long publicacaoId,
            @QueryParam("pagina") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @DefaultValue("10") int tamanho
    ) {
        List<ComentaioDtoOut> response = comentarioUseCase
                .findByPublicacaoId(publicacaoId, pagina, tamanho)
                .stream()
                .map(ComentaioDtoOut::from)
                .toList();
        return Response.ok(response).build();
    }
    
}
