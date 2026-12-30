USE db_chamados;

INSERT IGNORE INTO chamados (id, titulo, descricao, solicitante, tecnico, servico_id, servico_nome, prioridade, status, data_abertura, prazo, data_encerramento, solucao) VALUES
(1, 'Financeiro sem internet', 'Nenhum computador do setor conecta', 'Mariana Costa', 'Paulo Henrique', 1, 'Queda de internet', 'CRITICA', 'ENCERRADO', '2026-12-21 08:10:00', '2026-12-21 10:10:00', '2026-12-21 09:25:00', 'Switch do setor reiniciado e cabo trocado'),
(2, 'Senha do sistema bloqueada', 'Errei a senha três vezes e o acesso bloqueou', 'Rafael Lima', 'Juliana Alves', 2, 'Redefinição de senha', 'ALTA', 'EM_ATENDIMENTO', '2026-12-28 13:40:00', '2026-12-28 21:40:00', NULL, NULL),
(3, 'Notebook não liga', 'Não acende nem com o carregador conectado', 'Beatriz Rocha', NULL, 3, 'Computador não liga', 'ALTA', 'ABERTO', '2026-12-29 09:05:00', '2026-12-29 17:05:00', NULL, NULL),
(4, 'Instalar leitor de PDF', 'Preciso assinar documentos em PDF', 'Carlos Menezes', NULL, 4, 'Instalação de software', 'MEDIA', 'ABERTO', '2026-12-29 10:30:00', '2026-12-30 10:30:00', NULL, NULL),
(5, 'Trocar mouse com defeito', 'O botão esquerdo parou de funcionar', 'Fernanda Dias', NULL, 6, 'Troca de periférico', 'BAIXA', 'CANCELADO', '2026-12-22 14:00:00', '2026-12-25 14:00:00', '2026-12-22 16:15:00', NULL),
(6, 'VPN para trabalho remoto', 'Vou trabalhar de casa na próxima semana', 'Lucas Pereira', NULL, 5, NULL, NULL, 'AGUARDANDO_CLASSIFICACAO', '2026-12-29 15:20:00', NULL, NULL, NULL);

INSERT IGNORE INTO chamado_historico (id, chamado_id, status_anterior, status_novo, observacao, data_mudanca) VALUES
(1, 1, NULL, 'ABERTO', 'Chamado aberto', '2026-12-21 08:10:00'),
(2, 1, 'ABERTO', 'EM_ATENDIMENTO', 'Atribuído para Paulo Henrique', '2026-12-21 08:20:00'),
(3, 1, 'EM_ATENDIMENTO', 'ENCERRADO', 'Switch do setor reiniciado e cabo trocado', '2026-12-21 09:25:00'),
(4, 2, NULL, 'ABERTO', 'Chamado aberto', '2026-12-28 13:40:00'),
(5, 2, 'ABERTO', 'EM_ATENDIMENTO', 'Atribuído para Juliana Alves', '2026-12-28 14:00:00'),
(6, 3, NULL, 'ABERTO', 'Chamado aberto', '2026-12-29 09:05:00'),
(7, 4, NULL, 'ABERTO', 'Chamado aberto', '2026-12-29 10:30:00'),
(8, 5, NULL, 'ABERTO', 'Chamado aberto', '2026-12-22 14:00:00'),
(9, 5, 'ABERTO', 'CANCELADO', 'Chamado cancelado', '2026-12-22 16:15:00'),
(10, 6, NULL, 'AGUARDANDO_CLASSIFICACAO', 'Aberto sem prioridade e prazo: catálogo indisponível', '2026-12-29 15:20:00');
