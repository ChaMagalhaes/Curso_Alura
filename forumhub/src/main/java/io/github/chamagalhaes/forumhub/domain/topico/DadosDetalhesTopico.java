package io.github.chamagalhaes.forumhub.domain.topico;

import io.github.chamagalhaes.forumhub.domain.resposta.DadosListagemResposta;
import io.github.chamagalhaes.forumhub.domain.resposta.Resposta;

import java.util.List;

public record DadosDetalhesTopico(DadosListagemTopico dadosListagem, List<DadosListagemResposta> respostas) {
    public DadosDetalhesTopico(Topico topico, List<Resposta> respostas) {
        this(new DadosListagemTopico(topico), respostas.stream().map(DadosListagemResposta::new).toList());
    }
}