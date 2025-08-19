package com.morello.crud_forum.topicos.dto;

import com.morello.crud_forum.topicos.Topico;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TopicoUpdateRequest(

        @NotBlank
        String titulo,

        @NotBlank
        String mensagem,

        @NotBlank
        String autor,

        @NotBlank
        String curso,

        @NotNull
        Topico.EstadoTopico status
) {}
