package com.github.viniciushfc.inventario.catalogo.application.port;

import com.github.viniciushfc.inventario.catalogo.domain.Categoria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CategoriaRepositorio {

    Categoria salvar(Categoria categoria);

    Optional<Categoria> buscarPorIdentificador(UUID identificador);

    Page<Categoria> listar(Pageable pageable);

    boolean existeComNome(String nomeNormalizado);

    void remover(Categoria categoria);
}
