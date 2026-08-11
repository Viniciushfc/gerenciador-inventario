package com.github.viniciushfc.inventario.catalogo.api;

import com.github.viniciushfc.inventario.catalogo.application.FiltroDeItens;
import com.github.viniciushfc.inventario.catalogo.application.ItemResumo;
import com.github.viniciushfc.inventario.catalogo.application.ItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/itens")
public class ItemController {

    private final ItemService itens;

    public ItemController(ItemService itens) {
        this.itens = itens;
    }

    @GetMapping
    public ResponseEntity<Page<ItemResumo>> listar(
            @RequestParam(required = false) UUID categoria,
            @RequestParam(required = false) Boolean ativo,
            @RequestParam(required = false) String nome,
            @PageableDefault(sort = "nome") Pageable pageable) {

        return ResponseEntity.ok(itens.listar(new FiltroDeItens(categoria, ativo, nome), pageable));
    }

    @GetMapping("/{identificador}")
    public ResponseEntity<ItemResumo> buscar(@PathVariable UUID identificador) {
        return ResponseEntity.ok(itens.buscarPorIdentificador(identificador));
    }

    @PostMapping
    public ResponseEntity<ItemResumo> cadastrar(@RequestBody @Valid ItemRequest requisicao,
                                                UriComponentsBuilder uri) {
        ItemResumo criado = itens.cadastrar(requisicao.paraDados());

        return ResponseEntity
                .created(uri.path("/api/v1/itens/{id}").buildAndExpand(criado.identificador()).toUri())
                .body(criado);
    }

    @PutMapping("/{identificador}")
    public ResponseEntity<ItemResumo> atualizar(@PathVariable UUID identificador,
                                                @RequestBody @Valid ItemRequest requisicao) {
        return ResponseEntity.ok(itens.atualizar(identificador, requisicao.paraDados()));
    }

    /** Inativacao logica: o historico de movimentacoes referencia o item (RN-05). */
    @DeleteMapping("/{identificador}")
    public ResponseEntity<Void> inativar(@PathVariable UUID identificador) {
        itens.inativar(identificador);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{identificador}/reativar")
    public ResponseEntity<ItemResumo> reativar(@PathVariable UUID identificador) {
        return ResponseEntity.ok(itens.reativar(identificador));
    }
}
