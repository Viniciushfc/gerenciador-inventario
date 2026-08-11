package com.github.viniciushfc.inventario.catalogo.infrastructure.persistence;

import com.github.viniciushfc.inventario.catalogo.application.FiltroDeItens;
import com.github.viniciushfc.inventario.catalogo.application.port.ItemRepositorio;
import com.github.viniciushfc.inventario.catalogo.domain.Item;
import com.github.viniciushfc.inventario.catalogo.domain.Normalizador;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class ItemRepositorioJpa implements ItemRepositorio {

    private final ItemJpaRepository jpa;

    ItemRepositorioJpa(ItemJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Item salvar(Item item) {
        return jpa.save(item);
    }

    @Override
    public Optional<Item> buscarPorIdentificador(UUID identificador) {
        return jpa.findByIdentificador(identificador);
    }

    @Override
    public List<Item> buscarPorIdentificadores(Collection<UUID> identificadores) {
        return jpa.findByIdentificadorIn(identificadores);
    }

    @Override
    public Page<Item> listar(FiltroDeItens filtro, Pageable pageable) {
        String nome = filtro.nome() == null || filtro.nome().isBlank()
                ? null
                : Normalizador.normalizar(filtro.nome());

        return jpa.buscarComFiltro(filtro.categoriaId(), filtro.ativoOuPadrao(), nome, pageable);
    }

    @Override
    public List<Item> listarAbaixoDoMinimo() {
        return jpa.buscarAbaixoDoMinimo();
    }

    @Override
    public boolean existeComNome(String nomeNormalizado) {
        return jpa.existsByNomeNormalizado(nomeNormalizado);
    }

    @Override
    public long contarPorCategoria(UUID categoriaIdentificador) {
        return jpa.countByCategoriaIdentificador(categoriaIdentificador);
    }
}
