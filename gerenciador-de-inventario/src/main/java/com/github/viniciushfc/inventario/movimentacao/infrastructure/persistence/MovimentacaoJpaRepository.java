package com.github.viniciushfc.inventario.movimentacao.infrastructure.persistence;

import com.github.viniciushfc.inventario.movimentacao.domain.Movimentacao;
import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface MovimentacaoJpaRepository extends JpaRepository<Movimentacao, Long> {

    Optional<Movimentacao> findByIdentificador(UUID identificador);

    List<Movimentacao> findByItemIdOrderByDataHoraAsc(UUID itemId);

    @Query("""
            select m from Movimentacao m
            where (:itemId is null or m.itemId = :itemId)
              and (:tipo is null or m.tipo = :tipo)
              and (:de is null or m.dataHora >= :de)
              and (:ate is null or m.dataHora <= :ate)
            """)
    Page<Movimentacao> buscarComFiltro(@Param("itemId") UUID itemId,
                                       @Param("tipo") TipoMovimentacao tipo,
                                       @Param("de") LocalDateTime de,
                                       @Param("ate") LocalDateTime ate,
                                       Pageable pageable);
}
