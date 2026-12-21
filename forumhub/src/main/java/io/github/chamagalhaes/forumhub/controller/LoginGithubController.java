package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.autenticacao.DadosToken;
import io.github.chamagalhaes.forumhub.domain.autenticacao.TokenService;
import io.github.chamagalhaes.forumhub.domain.autenticacao.github.LoginGithubService;
import io.github.chamagalhaes.forumhub.domain.usuario.Usuario;
import io.github.chamagalhaes.forumhub.domain.usuario.UsuarioRepository;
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
@RequestMapping("/login/github")
public class LoginGithubController {

    private final LoginGithubService loginGithubService;
    private final UsuarioService usuarioService;
    private final TokenService tokenService;

    public LoginGithubController(LoginGithubService loginGithubService, UsuarioService usuarioService, TokenService tokenService) {
        this.loginGithubService = loginGithubService;
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<Void> redirecionarGithub(){
        var url = loginGithubService.gerarUrl();

        var headers = new HttpHeaders();
        headers.setLocation(URI.create(url));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/autorizado")
    public ResponseEntity<DadosToken> autenticarUsuarioOAuth(@RequestParam String code){
        var email = loginGithubService.obterEmail(code);

        var usuario = (Usuario) usuarioService.loadUserByUsername(email);
        var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        String tokenAcesso = tokenService.gerarToken((Usuario) authentication.getPrincipal());
        String refreshToken = tokenService.gerarRefreshToken((Usuario) authentication.getPrincipal());


        return ResponseEntity.ok(new DadosToken(tokenAcesso, refreshToken, TipoA2f.DESATIVADO));
    }


    @GetMapping("/registro")

    public ResponseEntity<Void> redirecionarRegistroGithub(){

        var url = loginGithubService.gerarUrlRegistro();

        var headers = new HttpHeaders();
        headers.setLocation(URI.create(url));

        return new ResponseEntity<>(headers, HttpStatus.FOUND);

    }


    @GetMapping("/registro-autorizado")

    public ResponseEntity<DadosToken> registrarOAuth(@RequestParam String code){

        var dadosUsuario = loginGithubService.obterDadosOAuth( code);
        var usuario = usuarioService.cadastrarVerificado(dadosUsuario);
        var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String tokenAcesso = tokenService.gerarToken(usuario);
        String refreshToken = tokenService.gerarRefreshToken(usuario);

        return ResponseEntity.ok(new DadosToken(tokenAcesso, refreshToken, TipoA2f.DESATIVADO));

    }


}