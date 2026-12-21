package io.github.chamagalhaes.forumhub.domain.usuario;

import io.github.chamagalhaes.forumhub.domain.perfil.DadosPerfil;
import io.github.chamagalhaes.forumhub.domain.perfil.PerfilNome;
import io.github.chamagalhaes.forumhub.domain.perfil.PerfilRepository;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import io.github.chamagalhaes.forumhub.infra.email.EmailService;
import io.github.chamagalhaes.forumhub.infra.exception.RegraDeNegocioException;
import io.github.chamagalhaes.forumhub.infra.seguranca.HierarquiaService;
import io.github.chamagalhaes.forumhub.infra.seguranca.totp.TotpService;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class UsuarioService implements UserDetailsService {

    private static final SecureRandom GERADOR_CODIGO = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final PerfilRepository perfilRepository;
    private final HierarquiaService hierarquiaService;
    private final TotpService totpService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, EmailService emailService, PerfilRepository perfilRepository, HierarquiaService hierarquiaService, TotpService totpService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.perfilRepository = perfilRepository;
        this.hierarquiaService = hierarquiaService;
        this.totpService = totpService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return usuarioRepository.findByEmailIgnoreCaseAndVerificadoTrueAndAtivoTrue(username)
                .orElseThrow(() -> new UsernameNotFoundException("O usuário não foi encontrado!"));
    }

    @Transactional
    public Usuario cadastrar(DadosCadastroUsuario dados) {
        var usuario = criarUsuario(dados, false);

        emailService.enviarEmailVerificacao(usuario);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario cadastrarVerificado(DadosCadastroUsuario dados) {
        return usuarioRepository.save(criarUsuario(dados, true));
    }

    private Usuario criarUsuario(DadosCadastroUsuario dados, boolean verificado) {
        var senhaCriptografada = passwordEncoder.encode(dados.senha());
        var perfil = perfilRepository.findByNome(PerfilNome.ESTUDANTE);
        return new Usuario(dados, senhaCriptografada, perfil, verificado);
    }

    @Transactional
    public void verificarEmail(String codigo) {
        var usuario = usuarioRepository.findByToken(codigo).orElseThrow();
        usuario.verificar();
    }

    public Usuario buscarPeloNomeUsuario(String nomeUsuario) {
        return usuarioRepository.findByNomeUsuarioIgnoreCaseAndVerificadoTrueAndAtivoTrue(nomeUsuario).orElseThrow(
                () -> new RegraDeNegocioException("Usuário não encontrado!"));
    }

    @Transactional
    public Usuario editarPerfil(Usuario usuario, DadosEdicaoUsuario dados) {
        return usuario.alterarDados(dados);
    }

    @Transactional
    public void alterarSenha(DadosAlteracaoSenha dados, Usuario logado) {
        if (!passwordEncoder.matches(dados.senhaAtual(), logado.getPassword())) {
            throw new RegraDeNegocioException("Senha digitada não confere com senha atual!");
        }

        if (!dados.novaSenha().equals(dados.novaSenhaConfirmacao())) {
            throw new RegraDeNegocioException("Senha e confirmação não conferem!");
        }

        String senhaCriptografada = passwordEncoder.encode(dados.novaSenha());
        logado.alterarSenha(senhaCriptografada);
    }

    @Transactional
    public void desativarUsuario(Long id, Usuario logado) {
        var usuario = usuarioRepository.findById(id).orElseThrow();

        if (hierarquiaService.usuarioNaoTemPermissoes(logado, usuario, "ROLE_ADMIN"))
            throw new AccessDeniedException("Não é possivel realizar essa operação!");

        usuario.desativar();
    }

    @Transactional
    public Usuario adicionarPerfil(Long id, DadosPerfil dados) {
        var usuario = usuarioRepository.findById(id).orElseThrow();
        var perfil = perfilRepository.findByNome(dados.perfilNome());
        usuario.adicionarPerfil(perfil);
        return usuario;
    }

    @Transactional
    public void reativarUsuario(Long id) {
        var usuario = usuarioRepository.findById(id).orElseThrow();
        usuario.reativar();
    }

    @Transactional
    public String configurarA2f(Usuario logado, TipoA2f tipoA2f) {
        validarA2fDesativada(logado);

        return switch (tipoA2f) {
            case AUTHENTICATOR -> {
                logado.gerarSecret(totpService.gerarSecret());
                usuarioRepository.save(logado);
                yield totpService.gerarQrCode(logado);
            }
            case EMAIL -> {
                enviarCodigoEmail(logado);
                // O código nunca vai na resposta, só no e-mail
                yield "Código de verificação enviado para o seu e-mail!";
            }
            case DESATIVADO -> throw new RegraDeNegocioException("Tipo de autenticação de dois fatores inválido!");
        };
    }

    @Transactional
    public void ativarA2f(String codigo, Usuario logado, TipoA2f tipoA2f) {
        validarA2fDesativada(logado);
        verificarSegundoFator(logado, codigo, tipoA2f);

        logado.ativarA2f(tipoA2f);
        usuarioRepository.save(logado);
    }

    @Transactional
    public void enviarCodigoEmail(Usuario usuario) {
        // %06d mantém os zeros à esquerda, garantindo sempre 6 dígitos
        var codigo = String.format("%06d", GERADOR_CODIGO.nextInt(1_000_000));

        usuario.gerarCodigoEmail(codigo);
        usuarioRepository.save(usuario);
        emailService.enviarEmailA2f(usuario, codigo);
    }

    @Transactional
    public void verificarSegundoFator(Usuario usuario, String codigo, TipoA2f tipoA2f) {
        boolean codigoValido = switch (tipoA2f) {
            case AUTHENTICATOR -> usuario.getSecret() != null && totpService.verificarCodigo(codigo, usuario);
            case EMAIL -> usuario.codigoEmailValido(codigo);
            case DESATIVADO -> false;
        };

        if (!codigoValido) {
            throw new RegraDeNegocioException("Código inválido ou expirado!");
        }

        if (tipoA2f == TipoA2f.EMAIL) {
            usuario.invalidarCodigoEmail();
            usuarioRepository.save(usuario);
        }
    }

    public Usuario buscarPeloId(Long id) {
        return usuarioRepository.findById(id).orElseThrow();
    }

    private void validarA2fDesativada(Usuario usuario) {
        if (usuario.getTipoA2f() != TipoA2f.DESATIVADO) {
            throw new RegraDeNegocioException("Sua autenticação de dois fatores já está ativada!");
        }
    }
}
