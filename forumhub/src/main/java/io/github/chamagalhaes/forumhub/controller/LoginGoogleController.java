package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.autenticacao.DadosToken;
import io.github.chamagalhaes.forumhub.domain.autenticacao.TokenService;
import io.github.chamagalhaes.forumhub.domain.autenticacao.google.LoginGoogleService;
import io.github.chamagalhaes.forumhub.domain.usuario.Usuario;
import io.github.chamagalhaes.forumhub.domain.usuario.UsuarioService;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/login/google")
public class LoginGoogleController {

    private final LoginGoogleService loginGoogleService;
    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public LoginGoogleController(LoginGoogleService loginGoogleService, UsuarioService usuarioService, TokenService tokenService) {
        this.loginGoogleService = loginGoogleService;
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<Void> redirecionarGoogle() {
        return redirecionar(loginGoogleService.gerarUrl());
    }

    @GetMapping("/autorizado")
    public ResponseEntity<DadosToken> autenticarUsuarioOAuth(@RequestParam String code) {
        var email = loginGoogleService.obterEmail(code);
        var usuario = (Usuario) usuarioService.loadUserByUsername(email);
        return gerarTokens(usuario);
    }

    @GetMapping("/registro")
    public ResponseEntity<Void> redirecionarGoogleRegistro() {
        return redirecionar(loginGoogleService.gerarUrlRegistro());
    }

    @GetMapping("/registro-autorizado")
    public ResponseEntity<DadosToken> registrarUsuarioOAuth(@RequestParam String code) {
        var dados = loginGoogleService.obterDadosOAuth(code);
        var usuario = usuarioService.cadastrarVerificado(dados);
        return gerarTokens(usuario);
    }

    private ResponseEntity<Void> redirecionar(String url) {
        var headers = new HttpHeaders();
        headers.setLocation(URI.create(url));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    private ResponseEntity<DadosToken> gerarTokens(Usuario usuario) {
        var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var tokenAcesso = tokenService.gerarToken(usuario);
        var refreshToken = tokenService.gerarRefreshToken(usuario);

        return ResponseEntity.ok(new DadosToken(tokenAcesso, refreshToken, TipoA2f.DESATIVADO));
    }
}