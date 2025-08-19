package com.morello.crud_forum.topicos;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "topicos",
        uniqueConstraints = @UniqueConstraint(
        name = "uk_topicos_titulo_mensagem",
        columnNames = {"titulo", "mensagem"}))
public class Topico {

    public enum EstadoTopico { ABERTO, FECHADO, RESOLVIDO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column()
    private String titulo;

    @Column()
    private String mensagem;

    @Column(name = "data_criacao")
    private LocalDateTime dataCriacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_do_topico")
    private EstadoTopico estadoDoTopico = EstadoTopico.ABERTO; // default

    @Column()
    private String autor;

    @Column()
    private String curso;

    protected Topico() {}

    public Topico(String titulo, String mensagem, String autor, String curso) {
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.autor = autor;
        this.curso = curso;
        this.dataCriacao = LocalDateTime.now();
        this.estadoDoTopico = EstadoTopico.ABERTO;
    }

    // getters (adicione setters se precisar)
    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getMensagem() { return mensagem; }
    public LocalDateTime getDataCriacao() { return dataCriacao; }
    public EstadoTopico getEstadoDoTopico() { return estadoDoTopico; }
    public String getAutor() { return autor; }
    public String getCurso() { return curso; }

    public void atualizar(String titulo, String mensagem, String autor, String curso, EstadoTopico status) {
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.autor = autor;
        this.curso = curso;
        this.estadoDoTopico = status;
    }
}
