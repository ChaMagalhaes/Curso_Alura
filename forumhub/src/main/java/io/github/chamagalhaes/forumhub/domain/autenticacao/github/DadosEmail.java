package io.github.chamagalhaes.forumhub.domain.autenticacao.github;

public record DadosEmail(String email, Boolean primary, Boolean verified, String visibility) {
}
