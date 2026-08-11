package com.github.viniciushfc.inventario.shared.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Identidade e auditoria temporal comuns a todas as entidades.
 *
 * <p>A chave tecnica ({@code @Id}) fica na entidade concreta: a estrategia de
 * geracao e decisao dela. O que se herda aqui e o {@code identificador} UUID,
 * a unica chave que trafega na API.
 */
@MappedSuperclass
public abstract class AbstractEntity {

    @Column(name = "uuid_identificador", nullable = false, unique = true, updatable = false)
    private UUID identificador;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void aoPersistir() {
        if (identificador == null) {
            identificador = UUID.randomUUID();
        }
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void aoAtualizar() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getIdentificador() {
        return identificador;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
