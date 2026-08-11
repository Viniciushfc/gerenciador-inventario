package com.github.viniciushfc.inventario.shared.api;

import java.time.LocalDateTime;

/**
 * Formato unico de erro da API.
 *
 * <p>{@code detalhe} carrega o que a pessoa precisa para corrigir -- inclusive
 * o valor atual, nao apenas a negativa.
 */
public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String detalhe,
        String caminho) {

    public static ErroResponse de(int status, String erro, String detalhe, String caminho) {
        return new ErroResponse(LocalDateTime.now(), status, erro, detalhe, caminho);
    }
}
