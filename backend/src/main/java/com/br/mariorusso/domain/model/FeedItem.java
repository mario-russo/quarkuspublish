package com.br.mariorusso.domain.model;

import java.time.LocalDateTime;

public class FeedItem {

    private Long publicacaoId;
    private Usuario usuario;
    private String conteudo;
    private LocalDateTime dataPublicacao;
    private long totalLikes;
    private long totalComentarios;
    private boolean curtidoPeloUsuario;

    public FeedItem() {
    }

    public FeedItem(
            Long publicacaoId,
            Usuario usuario,
            String conteudo,
            LocalDateTime dataPublicacao,
            long totalLikes,
            long totalComentarios,
            boolean curtidoPeloUsuario
    ) {
        this.publicacaoId = publicacaoId;
        this.usuario = usuario;
        this.conteudo = conteudo;
        this.dataPublicacao = dataPublicacao;
        this.totalLikes = totalLikes;
        this.totalComentarios = totalComentarios;
        this.curtidoPeloUsuario = curtidoPeloUsuario;
    }

    public Long getPublicacaoId() {
        return publicacaoId;
    }

    public void setPublicacaoId(Long publicacaoId) {
        this.publicacaoId = publicacaoId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getConteudo() {
        return conteudo;
    }

    public void setConteudo(String conteudo) {
        this.conteudo = conteudo;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public long getTotalLikes() {
        return totalLikes;
    }

    public void setTotalLikes(long totalLikes) {
        this.totalLikes = totalLikes;
    }

    public long getTotalComentarios() {
        return totalComentarios;
    }

    public void setTotalComentarios(long totalComentarios) {
        this.totalComentarios = totalComentarios;
    }

    public boolean isCurtidoPeloUsuario() {
        return curtidoPeloUsuario;
    }

    public void setCurtidoPeloUsuario(boolean curtidoPeloUsuario) {
        this.curtidoPeloUsuario = curtidoPeloUsuario;
    }
}
