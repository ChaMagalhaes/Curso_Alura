package io.github.chamagalhaes.forumhub.domain.autenticacao;

import io.github.chamagalhaes.forumhub.domain.usuario.DadosCadastroUsuario;
import io.github.chamagalhaes.forumhub.domain.usuario.Usuario;
import io.github.chamagalhaes.forumhub.infra.exception.RegraDeNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private final TokenService service = new TokenService();
    private Usuario usuario;

    @BeforeEach
    void criarUsuario() {
        var dados = new DadosCadastroUsuario("ana@email.com", "123", "Ana", "ana", null, null);
        usuario = new Usuario(dados, "hash", null, true);
        ReflectionTestUtils.setField(usuario, "id", 1L);
    }

    @Test
    void tokenIntermediarioIdentificaUsuario() {
        var token = service.gerarTokenIntermediario(usuario);
        assertEquals("ana@email.com", service.verificarTokenIntermediario(token));
    }

    @Test
    void tokenIntermediarioNaoServeComoTokenDeAcesso() {
        var token = service.gerarTokenIntermediario(usuario);
        assertThrows(RegraDeNegocioException.class, () -> service.verificarToken(token));
    }

    @Test
    void outrosTokensNaoServemComoIntermediario() {
        var acesso = service.gerarToken(usuario);
        var refresh = service.gerarRefreshToken(usuario);
        assertEquals("ana@email.com", service.verificarToken(acesso));
        assertThrows(RegraDeNegocioException.class, () -> service.verificarTokenIntermediario(acesso));
        assertThrows(RegraDeNegocioException.class, () -> service.verificarTokenIntermediario(refresh));
    }
}
