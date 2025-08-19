package com.morello.crud_forum.topicos.dto;

import com.morello.crud_forum.topicos.Topico;

import java.time.LocalDateTime;

public record TopicoListResponse(
        String titulo,
        String mensagem,
        LocalDateTime dataCriacao,
        String status,
        String autor,
        String curso
) {
    public TopicoListResponse(Topico t) {
        this(
                t.getTitulo(),
                t.getMensagem(),
                t.getDataCriacao(),
                t.getEstadoDoTopico().name(),
                t.getAutor(),
                t.getCurso()
        );
    }
}
