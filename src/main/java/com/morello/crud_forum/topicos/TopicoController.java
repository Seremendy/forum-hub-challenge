package com.morello.crud_forum.topicos;

import com.morello.crud_forum.topicos.dto.TopicoListResponse;
import com.morello.crud_forum.topicos.dto.TopicoRequest;
import com.morello.crud_forum.topicos.dto.TopicoDetalheResponse;
import com.morello.crud_forum.topicos.dto.TopicoUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoService service;

    public TopicoController(TopicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TopicoDetalheResponse> criar(@RequestBody @Valid TopicoRequest body,
                                                       UriComponentsBuilder uriBuilder) {
        var dto = service.criar(body);
        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(uri).body(dto);
    }

    @GetMapping
    public ResponseEntity<List<TopicoListResponse>> listar() {
        var lista = service.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicoDetalheResponse> detalhar(@PathVariable Long id) {
        var dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicoDetalheResponse> atualizar(@PathVariable Long id,
                                                           @RequestBody @Valid TopicoUpdateRequest body) {
        var dto = service.atualizar(id, body);
        return ResponseEntity.ok(dto);
    }
}
