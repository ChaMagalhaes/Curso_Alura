package io.github.chamagalhaes.forumhub.domain.usuario;

import io.github.chamagalhaes.forumhub.domain.perfil.PerfilRepository;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import io.github.chamagalhaes.forumhub.infra.email.EmailService;
import io.github.chamagalhaes.forumhub.infra.exception.RegraDeNegocioException;
import io.github.chamagalhaes.forumhub.infra.seguranca.HierarquiaService;
import io.github.chamagalhaes.forumhub.infra.seguranca.totp.TotpService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class UsuarioServiceA2fEmailTest {

    private final EmailService emailService = mock(EmailService.class);
    private final UsuarioService service = new UsuarioService(mock(UsuarioRepository.class), mock(PasswordEncoder.class),
            emailService, mock(PerfilRepository.class), mock(HierarquiaService.class), new TotpService());
    private Usuario usuario;

    @BeforeEach
    void criarUsuario() {
        var dados = new DadosCadastroUsuario("ana@email.com", "123", "Ana", "ana", null, null);
        usuario = new Usuario(dados, "hash", null, true);
    }

    @Test
    void usuarioNovoComecaComA2fDesativado() {
        assertEquals(TipoA2f.DESATIVADO, usuario.getTipoA2f());
    }

    @Test
    void ativaComCodigoRecebidoSemExporCodigoNaResposta() {
        var resposta = service.configurarA2f(usuario, TipoA2f.EMAIL);
        var codigo = codigoEnviado();

        assertTrue(codigo.matches("\\d{6}"));
        assertFalse(resposta.contains(codigo));

        service.ativarA2f(codigo, usuario, TipoA2f.EMAIL);
        assertEquals(TipoA2f.EMAIL, usuario.getTipoA2f());
    }

    @Test
    void codigoSoPodeSerUsadoUmaVez() {
        service.enviarCodigoEmail(usuario);
        var codigo = codigoEnviado();

        service.verificarSegundoFator(usuario, codigo, TipoA2f.EMAIL);
        assertCodigoRejeitado(codigo, TipoA2f.EMAIL);
    }

    @Test
    void rejeitaCodigoErradoOuExpirado() {
        service.enviarCodigoEmail(usuario);
        assertCodigoRejeitado("errado", TipoA2f.EMAIL);

        ReflectionTestUtils.setField(usuario, "expiracaoToken", LocalDateTime.now().minusSeconds(1));
        assertCodigoRejeitado(codigoEnviado(), TipoA2f.EMAIL);
    }

    @Test
    void rejeitaVerificacaoQuandoA2fDesativado() {
        service.enviarCodigoEmail(usuario);
        assertCodigoRejeitado(codigoEnviado(), TipoA2f.DESATIVADO);
    }

    private void assertCodigoRejeitado(String codigo, TipoA2f tipo) {
        assertThrows(RegraDeNegocioException.class, () -> service.verificarSegundoFator(usuario, codigo, tipo));
    }

    private String codigoEnviado() {
        var captor = ArgumentCaptor.forClass(String.class);
        verify(emailService).enviarEmailA2f(eq(usuario), captor.capture());
        return captor.getValue();
    }
}
