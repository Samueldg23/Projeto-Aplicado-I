package br.edu.pos.helpdesk.chamados_service.model;

public enum StatusChamado {
    AGUARDANDO_CLASSIFICACAO,
    ABERTO,
    EM_ATENDIMENTO,
    ENCERRADO,
    CANCELADO;

    public boolean podeMudarPara(StatusChamado novo) {
        return switch (this) {
            case AGUARDANDO_CLASSIFICACAO -> novo == ABERTO || novo == CANCELADO;
            case ABERTO -> novo == EM_ATENDIMENTO || novo == CANCELADO;
            case EM_ATENDIMENTO -> novo == ENCERRADO || novo == CANCELADO;
            case ENCERRADO, CANCELADO -> false;
        };
    }

}
