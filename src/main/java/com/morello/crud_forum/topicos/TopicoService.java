package com.morello.crud_forum.topicos;

import com.morello.crud_forum.common.exception.DuplicateResourceException;
import com.morello.crud_forum.common.exception.ResourceNotFoundException;
import com.morello.crud_forum.topicos.dto.TopicoListResponse;
import com.morello.crud_forum.topicos.dto.TopicoRequest;
import com.morello.crud_forum.topicos.dto.TopicoDetalheResponse;
import com.morello.crud_forum.topicos.dto.TopicoUpdateRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TopicoService {

    private final TopicoRepository repository;

    public TopicoService(TopicoRepository repository) {
        this.repository = repository;
    }

    public List<TopicoListResponse> listarTodos() {
        return repository.findAll()
                .stream()
                .map(TopicoListResponse::new)
                .toList();
    }

    public TopicoDetalheResponse buscarPorId(Long id) {
        var topico = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tópico " + id + " não encontrado."));
        return new TopicoDetalheResponse(topico);
    }

    @Transactional
    public TopicoDetalheResponse criar(TopicoRequest body) {
        var titulo   = body.titulo().trim();
        var mensagem = body.mensagem().trim();
        var autor    = body.autor().trim();
        var curso    = body.curso().trim();

        if (repository.existsByTituloIgnoreCaseAndMensagemIgnoreCase(titulo, mensagem)) {
            throw new DuplicateResourceException("Já existe um tópico com o mesmo título e mensagem.");
        }

        var topico = new Topico(titulo, mensagem, autor, curso);
        topico = repository.save(topico);
        return new TopicoDetalheResponse(topico);
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Tópico " + id + " não encontrado.");
        }
        repository.deleteById(id);
    }

    @Transactional
    public TopicoDetalheResponse atualizar(Long id, TopicoUpdateRequest body) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID inválido. Informe um ID numérico positivo.");
        }

        var opt = repository.findById(id);
        if (opt.isEmpty()) {
            throw new ResourceNotFoundException("Tópico " + id + " não encontrado.");
        }
        var topico = opt.get();

        var titulo   = body.titulo().trim();
        var mensagem = body.mensagem().trim();
        var autor    = body.autor().trim();
        var curso    = body.curso().trim();
        var status   = body.status();

        if (repository.existsByTituloIgnoreCaseAndMensagemIgnoreCaseAndIdNot(titulo, mensagem, id)) {
            throw new DuplicateResourceException("Já existe um tópico com o mesmo título e mensagem.");
        }

        topico.atualizar(titulo, mensagem, autor, curso, status);

        topico = repository.save(topico);
        return new TopicoDetalheResponse(topico);
    }
}
