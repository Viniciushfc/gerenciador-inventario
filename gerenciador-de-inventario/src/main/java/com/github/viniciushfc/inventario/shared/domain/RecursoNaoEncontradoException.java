package com.github.viniciushfc.inventario.shared.domain;

import java.util.UUID;

public class RecursoNaoEncontradoException extends DomainException {

    public RecursoNaoEncontradoException(String recurso, UUID identificador) {
        super("%s nao encontrado: %s".formatted(recurso, identificador));
    }
}
