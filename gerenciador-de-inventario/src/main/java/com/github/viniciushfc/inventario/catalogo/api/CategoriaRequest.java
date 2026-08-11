package com.github.viniciushfc.inventario.catalogo.api;

import com.github.viniciushfc.inventario.catalogo.application.DadosDaCategoria;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @NotBlank(message = "e obrigatorio")
        @Size(min = 2, max = 60, message = "deve ter entre 2 e 60 caracteres")
        String nome,

        @Size(max = 255, message = "deve ter no maximo 255 caracteres")
        String descricao) {

    DadosDaCategoria paraDados() {
        return new DadosDaCategoria(nome, descricao);
    }
}
