package com.github.viniciushfc.inventario.catalogo.domain;

import com.github.viniciushfc.inventario.shared.domain.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categoria")
public class Categoria extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nome;

    @Column(name = "nome_normalizado", nullable = false, unique = true, length = 60)
    private String nomeNormalizado;

    @Column(length = 255)
    private String descricao;

    protected Categoria() {
    }

    public Categoria(String nome, String descricao) {
        renomear(nome);
        this.descricao = descricao;
    }

    public void renomear(String nome) {
        this.nome = nome.trim();
        this.nomeNormalizado = Normalizador.normalizar(nome);
    }

    public void descrever(String descricao) {
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public String getNomeNormalizado() {
        return nomeNormalizado;
    }

    public String getDescricao() {
        return descricao;
    }
}
