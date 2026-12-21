package io.github.chamagalhaes.forumhub.domain.resposta;

import jakarta.validation.constraints.NotBlank;

public record DadosCadastroResposta(
        @NotBlank String mensagem,
        @NotBlank String autor) {
}