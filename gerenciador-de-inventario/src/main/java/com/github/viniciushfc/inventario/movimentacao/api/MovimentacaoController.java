package com.github.viniciushfc.inventario.movimentacao.api;

import com.github.viniciushfc.inventario.movimentacao.application.Extrato;
import com.github.viniciushfc.inventario.movimentacao.application.FiltroDeMovimentacoes;
import com.github.viniciushfc.inventario.movimentacao.application.MovimentacaoResumo;
import com.github.viniciushfc.inventario.movimentacao.application.MovimentacaoService;
import com.github.viniciushfc.inventario.movimentacao.domain.TipoMovimentacao;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class MovimentacaoController {

    private final MovimentacaoService movimentacoes;

    public MovimentacaoController(MovimentacaoService movimentacoes) {
        this.movimentacoes = movimentacoes;
    }

    @GetMapping("/movimentacoes")
    public ResponseEntity<Page<MovimentacaoResumo>> listar(
            @RequestParam(required = false) UUID itemId,
            @RequestParam(required = false) TipoMovimentacao tipo,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime ate,
            @PageableDefault(sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(
                movimentacoes.listar(new FiltroDeMovimentacoes(itemId, tipo, de, ate), pageable));
    }

    @GetMapping("/movimentacoes/{identificador}")
    public ResponseEntity<MovimentacaoResumo> buscar(@PathVariable UUID identificador) {
        return ResponseEntity.ok(movimentacoes.buscarPorIdentificador(identificador));
    }

    /** Ordem fixa, do mais antigo para o mais recente: e o que da sentido ao saldo acumulado. */
    @GetMapping("/itens/{itemId}/extrato")
    public ResponseEntity<Extrato> extrato(@PathVariable UUID itemId,
                                           @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(movimentacoes.consultarExtrato(itemId, pageable));
    }

    /** Sem PUT e sem DELETE: movimentacao e imutavel (RN-01). Corrige-se com o inverso. */
    @PostMapping("/movimentacoes")
    public ResponseEntity<MovimentacaoResumo> registrar(@RequestBody @Valid MovimentacaoRequest requisicao,
                                                        UriComponentsBuilder uri) {
        MovimentacaoResumo registrada = movimentacoes.registrar(requisicao.paraRegistro());

        return ResponseEntity
                .created(uri.path("/api/v1/movimentacoes/{id}")
                        .buildAndExpand(registrada.identificador()).toUri())
                .body(registrada);
    }
}
