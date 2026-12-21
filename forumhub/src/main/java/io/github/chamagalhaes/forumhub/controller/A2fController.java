package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.usuario.Usuario;
import io.github.chamagalhaes.forumhub.domain.usuario.UsuarioService;
import io.github.chamagalhaes.forumhub.domain.usuario.a2f.TipoA2f;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class A2fController {
    private final UsuarioService usuarioService;

    public A2fController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PatchMapping("configurar-a2f")
    public ResponseEntity<String> configurarA2f(@AuthenticationPrincipal Usuario logado, @RequestParam TipoA2f tipoA2f){
        var resposta = usuarioService.configurarA2f(logado, tipoA2f);
        return ResponseEntity.ok(resposta);
    }

    @PatchMapping("ativar-a2f")
    public ResponseEntity<Void> ativarA2f(@RequestParam String codigo, @AuthenticationPrincipal Usuario logado, @RequestParam TipoA2f tipoA2f){
        usuarioService.ativarA2f(codigo, logado, tipoA2f);
        return ResponseEntity.noContent().build();

    }


}
