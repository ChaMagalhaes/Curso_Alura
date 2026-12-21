package io.github.chamagalhaes.forumhub.domain.autenticacao;

import jakarta.validation.constraints.NotBlank;

public record DadosRefreshToken(@NotBlank String refreshToken) {
}