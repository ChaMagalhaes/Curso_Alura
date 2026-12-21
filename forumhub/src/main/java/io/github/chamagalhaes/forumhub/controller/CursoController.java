package io.github.chamagalhaes.forumhub.controller;

import io.github.chamagalhaes.forumhub.domain.curso.Categoria;
import io.github.chamagalhaes.forumhub.domain.curso.CursoService;
import io.github.chamagalhaes.forumhub.domain.curso.DadosCurso;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoService service;

    public CursoController(CursoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<DadosCurso>> listar(@RequestParam(required = false) Categoria categoria,
                                                   @PageableDefault(size = 10, sort = {"nome"}) Pageable paginacao){
        var pagina = service.listar(categoria, paginacao);
        return ResponseEntity.ok(pagina);
    }

}