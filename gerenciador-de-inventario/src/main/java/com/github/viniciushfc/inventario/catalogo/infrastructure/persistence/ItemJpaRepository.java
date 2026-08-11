package com.github.viniciushfc.inventario.catalogo.infrastructure.persistence;

import com.github.viniciushfc.inventario.catalogo.domain.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface ItemJpaRepository extends JpaRepository<Item, Long> {

    Optional<Item> findByIdentificador(UUID identificador);

    List<Item> findByIdentificadorIn(Collection<UUID> identificadores);

    boolean existsByNomeNormalizado(String nomeNormalizado);

    long countByCategoriaIdentificador(UUID categoriaIdentificador);

    @Query("""
            select i from Item i
            where i.ativo = :ativo
              and (:categoriaId is null or i.categoria.identificador = :categoriaId)
              and (:nome is null or i.nomeNormalizado like concat('%', :nome, '%'))
            """)
    Page<Item> buscarComFiltro(@Param("categoriaId") UUID categoriaId,
                               @Param("ativo") boolean ativo,
                               @Param("nome") String nomeNormalizado,
                               Pageable pageable);

    @Query("""
            select i from Item i
            where i.ativo = true
              and i.estoqueMinimo > 0
              and i.saldo < i.estoqueMinimo
            """)
    List<Item> buscarAbaixoDoMinimo();
}
