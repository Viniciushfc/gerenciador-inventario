package com.github.viniciushfc.inventario.catalogo.infrastructure.persistence;

import com.github.viniciushfc.inventario.catalogo.domain.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface CategoriaJpaRepository extends JpaRepository<Categoria, Long> {

    Optional<Categoria> findByIdentificador(UUID identificador);

    boolean existsByNomeNormalizado(String nomeNormalizado);
}
