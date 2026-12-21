package com.br.mariorusso.adapter.out.persistence.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.br.mariorusso.domain.model.Publicacao;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;

@Entity
@Table(name = "publicacao")
public class PublicacaoEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String conteudo;

    @Column(nullable = false,name = "data_publicacao")
    public LocalDateTime dataPublicacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @JsonIgnore
    public UsuarioEntity usuario;

    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.LAZY)
    @JsonIgnore
    public Set<ComentarioEntity> comentarios = new HashSet<>();

    @OneToMany(mappedBy = "publicacao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    public Set<LikeEntity> likes = new HashSet<>();

    public static PublicacaoEntity fromDomain(Publicacao publicacao) {

        PublicacaoEntity entity = new PublicacaoEntity();

        entity.id = publicacao.getId();
        entity.conteudo = publicacao.getConteudo();
        entity.dataPublicacao = publicacao.getDataPublicacao();
        entity.usuario = UsuarioEntity.fromDomain(publicacao.getUsuario());
        entity.likes = publicacao.getLikes().stream().map(LikeEntity::fromDomain).collect(Collectors.toSet());
        entity.comentarios = publicacao.getComentarios().stream().map(ComentarioEntity::fromDomain).collect(Collectors.toSet());

        return entity;
    }

    public Publicacao toDomain() {
        Publicacao publicacao = new Publicacao();

        publicacao.setConteudo(this.conteudo);
        publicacao.setDataPublicacao(this.dataPublicacao);
        publicacao.setId(this.id);
        publicacao.setUsuario(this.usuario.toDomain());

//        publicacao.setComentarios(this.comentarios.stream().map(like -> like.toDomain()).toList());
//        publicacao.setLikes(this.likes.stream().map(like -> like.toDomain()).toList());

        publicacao.setComentarios(
                this.comentarios != null ?
                        this.comentarios.stream().map(ComentarioEntity::toDomain).toList() :
                        new ArrayList<>()
        );

        publicacao.setLikes(
                this.likes != null ?
                        this.likes.stream().map(LikeEntity::toDomain).toList() :
                        new ArrayList<>()
        );


//
//        publicacao.setComentarios(new ArrayList<>()); // Lista vazia
//        publicacao.setLikes(new ArrayList<>());
        return publicacao;
    }

}
