CREATE TABLE topicos (
    id bigint not null auto_increment,
    titulo varchar(100) not null,
    mensagem varchar(100) not null,
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado_do_topico VARCHAR(50) NOT NULL,
    autor varchar(60) NOT NULL,
    curso varchar(60) NOT NULL,

    primary key (id)
);
