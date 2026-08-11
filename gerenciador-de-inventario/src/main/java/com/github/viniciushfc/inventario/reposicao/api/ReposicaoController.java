package com.github.viniciushfc.inventario.reposicao.api;

import com.github.viniciushfc.inventario.reposicao.application.ListaDeCompras;
import com.github.viniciushfc.inventario.reposicao.application.ReposicaoService;
import com.github.viniciushfc.inventario.reposicao.application.ResumoDoInventario;
import com.github.viniciushfc.inventario.reposicao.domain.Urgencia;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reposicao")
public class ReposicaoController {

    private final ReposicaoService reposicao;

    public ReposicaoController(ReposicaoService reposicao) {
        this.reposicao = reposicao;
    }

    /**
     * Lista vazia e 200 com {@code totalDeElementos} zero (R-05).
     *
     * <p>Ordem fixa -- categoria, urgencia, nome -- por isso nao aceita {@code sort}:
     * reordenar quebraria a coerencia entre paginas e o sentido da lista.
     */
    @GetMapping
    public ResponseEntity<ListaDeCompras> listaDeCompras(@RequestParam(required = false) Urgencia urgencia,
                                                         @PageableDefault(size = 50) Pageable pageable) {
        return ResponseEntity.ok(reposicao.gerarListaDeCompras(urgencia, pageable));
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResumoDoInventario> resumo() {
        return ResponseEntity.ok(reposicao.resumir());
    }
}
