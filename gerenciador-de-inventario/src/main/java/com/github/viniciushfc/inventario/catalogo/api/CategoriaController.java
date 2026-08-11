package com.github.viniciushfc.inventario.catalogo.api;

import com.github.viniciushfc.inventario.catalogo.application.CategoriaResumo;
import com.github.viniciushfc.inventario.catalogo.application.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categorias")
public class CategoriaController {

    private final CategoriaService categorias;

    public CategoriaController(CategoriaService categorias) {
        this.categorias = categorias;
    }

    @GetMapping
    public ResponseEntity<Page<CategoriaResumo>> listar(@PageableDefault(sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(categorias.listar(pageable));
    }

    @PostMapping
    public ResponseEntity<CategoriaResumo> cadastrar(@RequestBody @Valid CategoriaRequest requisicao,
                                                     UriComponentsBuilder uri) {
        CategoriaResumo criada = categorias.cadastrar(requisicao.paraDados());

        return ResponseEntity
                .created(uri.path("/api/v1/categorias/{id}").buildAndExpand(criada.identificador()).toUri())
                .body(criada);
    }

    @PutMapping("/{identificador}")
    public ResponseEntity<CategoriaResumo> atualizar(@PathVariable UUID identificador,
                                                     @RequestBody @Valid CategoriaRequest requisicao) {
        return ResponseEntity.ok(categorias.atualizar(identificador, requisicao.paraDados()));
    }

    @DeleteMapping("/{identificador}")
    public ResponseEntity<Void> remover(@PathVariable UUID identificador) {
        categorias.remover(identificador);

        return ResponseEntity.noContent().build();
    }
}
