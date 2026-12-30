USE db_catalogo;

CREATE TABLE IF NOT EXISTS categorias (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(80) NOT NULL,
    descricao VARCHAR(255) NULL,
    CONSTRAINT pk_categorias PRIMARY KEY (id),
    CONSTRAINT uk_categorias_nome UNIQUE (nome)
);

CREATE TABLE IF NOT EXISTS slas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(60) NOT NULL,
    prioridade VARCHAR(20) NOT NULL,
    prazo_horas INT NOT NULL,
    CONSTRAINT pk_slas PRIMARY KEY (id),
    CONSTRAINT uk_slas_nome UNIQUE (nome),
    CONSTRAINT ck_slas_prioridade CHECK (prioridade IN ('CRITICA', 'ALTA', 'MEDIA', 'BAIXA')),
    CONSTRAINT ck_slas_prazo CHECK (prazo_horas > 0)
);

CREATE TABLE IF NOT EXISTS servicos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255) NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    categoria_id BIGINT NOT NULL,
    sla_id BIGINT NOT NULL,
    CONSTRAINT pk_servicos PRIMARY KEY (id),
    CONSTRAINT uk_servicos_nome UNIQUE (nome),
    CONSTRAINT fk_servicos_categoria FOREIGN KEY (categoria_id) REFERENCES categorias (id),
    CONSTRAINT fk_servicos_sla FOREIGN KEY (sla_id) REFERENCES slas (id),
    INDEX idx_servicos_categoria (categoria_id),
    INDEX idx_servicos_sla (sla_id)
);
