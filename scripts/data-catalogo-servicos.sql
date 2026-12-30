USE db_catalogo;

INSERT IGNORE INTO categorias (id, nome, descricao) VALUES
(1, 'Hardware', 'Computadores, impressoras e periféricos'),
(2, 'Software', 'Instalação e suporte de programas'),
(3, 'Rede', 'Internet, Wi-Fi e VPN'),
(4, 'Acessos', 'Usuários, senhas e permissões'),
(5, 'E-mail', 'Contas e caixas de e-mail');

INSERT IGNORE INTO slas (id, nome, prioridade, prazo_horas) VALUES
(1, 'Emergencial', 'CRITICA', 2),
(2, 'Urgente', 'ALTA', 8),
(3, 'Normal', 'MEDIA', 24),
(4, 'Baixa urgência', 'BAIXA', 72),
(5, 'Planejado', 'BAIXA', 120);

INSERT IGNORE INTO servicos (id, nome, descricao, ativo, categoria_id, sla_id) VALUES
(1, 'Queda de internet', 'Setor ou unidade sem conexão', TRUE, 3, 1),
(2, 'Redefinição de senha', 'Usuário bloqueado ou sem senha', TRUE, 4, 2),
(3, 'Computador não liga', 'Equipamento parado do usuário', TRUE, 1, 2),
(4, 'Instalação de software', 'Instalação de programa homologado', TRUE, 2, 3),
(5, 'Configuração de VPN', 'Acesso remoto para home office', TRUE, 3, 3),
(6, 'Troca de periférico', 'Mouse, teclado, headset ou monitor', TRUE, 1, 4),
(7, 'Criação de conta de e-mail', 'Conta para novo colaborador', TRUE, 5, 5),
(8, 'Suporte a fax', 'Serviço descontinuado', FALSE, 1, 5);
