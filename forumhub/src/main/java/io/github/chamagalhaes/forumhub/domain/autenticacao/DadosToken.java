package io.github.chamagalhaes.forumhub.domain.autenticacao;

import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;

public record DadosToken(String tokenAcesso, String refreshToken, TipoA2f a2f, String tokenIntermediario) {

    public DadosToken(String tokenAcesso, String refreshToken, TipoA2f a2f) {
        this(tokenAcesso, refreshToken, a2f, null);
    }
}