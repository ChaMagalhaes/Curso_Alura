package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.autenticacao.*;
import io.github.chamagalhaes.forumhub.domain.usuario.Usuario;
import io.github.chamagalhaes.forumhub.domain.usuario.UsuarioRepository;
import io.github.chamagalhaes.forumhub.domain.usuario.UsuarioService;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import io.github.chamagalhaes.forumhub.infra.seguranca.totp.TotpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UsuarioService usuarioService;
    private final TotpService totpService;

    public AutenticacaoController(AuthenticationManager authenticationManager, TokenService tokenService, UsuarioService usuarioService, TotpService totpService) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.usuarioService = usuarioService;
        this.totpService = totpService;
    }

    @PostMapping("/login")
    public ResponseEntity<DadosToken> efetuarLogin(@Valid @RequestBody DadosLogin dados){
        var autenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        var authentication = authenticationManager.authenticate(autenticationToken);

        var usuario = (Usuario) authentication.getPrincipal();
        var tipoA2f = usuario.getTipoA2f();
        if(tipoA2f != TipoA2f.DESATIVADO){
            if(tipoA2f == TipoA2f.EMAIL){
                usuarioService.enviarCodigoEmail(usuario);
            }
            return ResponseEntity.ok(new DadosToken(null, null, tipoA2f, tokenService.gerarTokenIntermediario(usuario)));
        }


        String tokenAcesso = tokenService.gerarToken(usuario);
        String refreshToken = tokenService.gerarRefreshToken(usuario);

        return ResponseEntity.ok(new DadosToken(tokenAcesso, refreshToken, TipoA2f.DESATIVADO));
    }

    @PostMapping("/verificar-a2f")
    public ResponseEntity<DadosToken> verificarSegundoFator(@Valid @RequestBody DadosA2f dadosA2F){
        // O token intermediário prova que a senha já foi validada no /login
        var email = tokenService.verificarTokenIntermediario(dadosA2F.tokenIntermediario());
        var usuario = (Usuario) usuarioService.loadUserByUsername(email);

        usuarioService.verificarSegundoFator(usuario, dadosA2F.codigo(), usuario.getTipoA2f());
        String tokenAcesso = tokenService.gerarToken(usuario);
        String refreshToken = tokenService.gerarRefreshToken(usuario);

        return ResponseEntity.ok(new DadosToken(tokenAcesso, refreshToken, TipoA2f.DESATIVADO));
    }

    @PostMapping("/atualizar-token")
    public ResponseEntity<DadosToken> atualizarToken(@Valid @RequestBody DadosRefreshToken dados){
        var refreshToken = dados.refreshToken();
        Long idUsuario = Long.valueOf(tokenService.verificarToken(refreshToken));
        var usuario = usuarioService.buscarPeloId(idUsuario);

        String tokenAcesso = tokenService.gerarToken(usuario);
        String tokenAtualizacao = tokenService.gerarRefreshToken(usuario);

        return ResponseEntity.ok(new DadosToken(tokenAcesso, tokenAtualizacao, TipoA2f.DESATIVADO));
    }
}