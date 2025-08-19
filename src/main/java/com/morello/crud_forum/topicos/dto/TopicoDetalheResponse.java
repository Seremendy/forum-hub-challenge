package com.morello.crud_forum.topicos.dto;

import com.morello.crud_forum.topicos.Topico;

import java.time.LocalDateTime;

public record TopicoDetalheResponse(
        Long id,
        String titulo,
        String mensagem,
        LocalDateTime dataCriacao,
        String estadoDoTopico,
        String autor,
        String curso
) {
    public TopicoDetalheResponse(Topico t) {
        this(
                t.getId(),
                t.getTitulo(),
                t.getMensagem(),
                t.getDataCriacao(),
                t.getEstadoDoTopico().name(),
                t.getAutor(),
                t.getCurso());
    }
}
