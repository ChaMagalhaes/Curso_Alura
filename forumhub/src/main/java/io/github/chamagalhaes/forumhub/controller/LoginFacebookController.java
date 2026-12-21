package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.autenticacao.facebook.LoginFacebookService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/login/facebook")
public class LoginFacebookController {

    private final LoginFacebookService service;

    public LoginFacebookController(LoginFacebookService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Void> redirecionar() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(service.gerarUrl()))
                .build();
    }

    @GetMapping("/autorizado")
    public ResponseEntity<String> autorizado(@RequestParam String code) {
        return ResponseEntity.ok(service.obterToken(code));
    }
}