package com.morello.crud_forum.topicos;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicoRepository extends JpaRepository<Topico, Long> {
    boolean existsByTituloIgnoreCaseAndMensagemIgnoreCase(String titulo, String mensagem);
    boolean existsByTituloIgnoreCaseAndMensagemIgnoreCaseAndIdNot(String titulo, String mensagem, Long id);

}
