package com.github.viniciushfc.inventario.catalogo.api;

import com.github.viniciushfc.inventario.catalogo.application.DadosDoItem;
import com.github.viniciushfc.inventario.shared.domain.UnidadeMedida;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record ItemRequest(
        @NotBlank(message = "e obrigatorio")
        @Size(min = 2, max = 120, message = "deve ter entre 2 e 120 caracteres")
        String nome,

        @NotNull(message = "e obrigatoria")
        UUID categoriaId,

        @NotNull(message = "e obrigatoria")
        UnidadeMedida unidadeMedida,

        @NotNull(message = "e obrigatorio")
        @DecimalMin(value = "0", message = "nao pode ser negativo")
        BigDecimal estoqueMinimo) {

    DadosDoItem paraDados() {
        return new DadosDoItem(nome, categoriaId, unidadeMedida, estoqueMinimo);
    }
}
