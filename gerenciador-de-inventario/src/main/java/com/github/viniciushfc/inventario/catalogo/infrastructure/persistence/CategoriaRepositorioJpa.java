package com.github.viniciushfc.inventario.catalogo.infrastructure.persistence;

import com.github.viniciushfc.inventario.catalogo.application.port.CategoriaRepositorio;
import com.github.viniciushfc.inventario.catalogo.domain.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
class CategoriaRepositorioJpa implements CategoriaRepositorio {

    private final CategoriaJpaRepository jpa;

    CategoriaRepositorioJpa(CategoriaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Categoria salvar(Categoria categoria) {
        return jpa.save(categoria);
    }

    @Override
    public Optional<Categoria> buscarPorIdentificador(UUID identificador) {
        return jpa.findByIdentificador(identificador);
    }

    @Override
    public Page<Categoria> listar(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public boolean existeComNome(String nomeNormalizado) {
        return jpa.existsByNomeNormalizado(nomeNormalizado);
    }

    @Override
    public void remover(Categoria categoria) {
        jpa.delete(categoria);
    }
}
