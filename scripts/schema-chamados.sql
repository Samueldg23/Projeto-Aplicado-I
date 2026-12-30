USE db_chamados;

-- servico_id não tem chave estrangeira porque o catálogo fica no banco de outro serviço
CREATE TABLE IF NOT EXISTS chamados (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(120) NOT NULL,
    descricao VARCHAR(500) NOT NULL,
    solicitante VARCHAR(100) NOT NULL,
    tecnico VARCHAR(100) NULL,
    servico_id BIGINT NOT NULL,
    servico_nome VARCHAR(100) NULL,
    prioridade VARCHAR(20) NULL,
    status VARCHAR(30) NOT NULL,
    data_abertura DATETIME NOT NULL,
    prazo DATETIME NULL,
    data_encerramento DATETIME NULL,
    solucao VARCHAR(500) NULL,
    CONSTRAINT pk_chamados PRIMARY KEY (id),
    CONSTRAINT ck_chamados_prioridade CHECK (prioridade IN ('CRITICA', 'ALTA', 'MEDIA', 'BAIXA')),
    CONSTRAINT ck_chamados_status CHECK (status IN
        ('AGUARDANDO_CLASSIFICACAO', 'ABERTO', 'EM_ATENDIMENTO', 'ENCERRADO', 'CANCELADO')),
    INDEX idx_chamados_status (status),
    INDEX idx_chamados_servico (servico_id)
);

CREATE TABLE IF NOT EXISTS chamado_historico (
    id BIGINT NOT NULL AUTO_INCREMENT,
    chamado_id BIGINT NOT NULL,
    status_anterior VARCHAR(30) NULL,
    status_novo VARCHAR(30) NOT NULL,
    observacao VARCHAR(500) NULL,
    data_mudanca DATETIME NOT NULL,
    CONSTRAINT pk_chamado_historico PRIMARY KEY (id),
    CONSTRAINT fk_historico_chamado FOREIGN KEY (chamado_id) REFERENCES chamados (id) ON DELETE CASCADE,
    INDEX idx_historico_chamado (chamado_id)
);
