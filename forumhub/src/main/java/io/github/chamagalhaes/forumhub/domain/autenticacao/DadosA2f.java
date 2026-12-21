package io.github.chamagalhaes.forumhub.domain.autenticacao;

import jakarta.validation.constraints.NotBlank;

public record DadosA2f(@NotBlank String tokenIntermediario,
                       @NotBlank String codigo) {
}