package com.github.viniciushfc.inventario.movimentacao.api;

import com.github.viniciushfc.inventario.movimentacao.application.RegistroDeMovimentacao;
import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovimentacaoRequest(
        @NotNull(message = "e obrigatorio")
        UUID itemId,

        @NotNull(message = "e obrigatorio")
        TipoMovimentacao tipo,

        @NotNull(message = "e obrigatoria")
        @DecimalMin(value = "0", inclusive = false, message = "deve ser maior que zero")
        BigDecimal quantidade,

        @PastOrPresent(message = "nao pode estar no futuro")
        LocalDateTime dataHora,

        @Size(max = 255, message = "deve ter no maximo 255 caracteres")
        String observacao) {

    RegistroDeMovimentacao paraRegistro() {
        return new RegistroDeMovimentacao(itemId, tipo, quantidade, dataHora, observacao);
    }
}
