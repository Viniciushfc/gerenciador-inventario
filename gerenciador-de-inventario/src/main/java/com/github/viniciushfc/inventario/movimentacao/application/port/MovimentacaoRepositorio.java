package com.github.viniciushfc.inventario.movimentacao.application.port;

import com.github.viniciushfc.inventario.movimentacao.application.FiltroDeMovimentacoes;
import com.github.viniciushfc.inventario.movimentacao.domain.Movimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovimentacaoRepositorio {

    Movimentacao salvar(Movimentacao movimentacao);

    Optional<Movimentacao> buscarPorIdentificador(UUID identificador);

    Page<Movimentacao> listar(FiltroDeMovimentacoes filtro, Pageable pageable);

    /** Historico completo do item, do mais antigo para o mais recente. */
    List<Movimentacao> historicoDoItem(UUID itemId);
}
