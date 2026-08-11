package com.github.viniciushfc.inventario.movimentacao.infrastructure.persistence;

import com.github.viniciushfc.inventario.movimentacao.application.FiltroDeMovimentacoes;
import com.github.viniciushfc.inventario.movimentacao.application.port.MovimentacaoRepositorio;
import com.github.viniciushfc.inventario.movimentacao.domain.Movimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
class MovimentacaoRepositorioJpa implements MovimentacaoRepositorio {

    private final MovimentacaoJpaRepository jpa;

    MovimentacaoRepositorioJpa(MovimentacaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Movimentacao salvar(Movimentacao movimentacao) {
        return jpa.save(movimentacao);
    }

    @Override
    public Optional<Movimentacao> buscarPorIdentificador(UUID identificador) {
        return jpa.findByIdentificador(identificador);
    }

    @Override
    public Page<Movimentacao> listar(FiltroDeMovimentacoes filtro, Pageable pageable) {
        return jpa.buscarComFiltro(filtro.itemId(), filtro.tipo(), filtro.de(), filtro.ate(), pageable);
    }

    @Override
    public List<Movimentacao> historicoDoItem(UUID itemId) {
        return jpa.findByItemIdOrderByDataHoraAsc(itemId);
    }
}
