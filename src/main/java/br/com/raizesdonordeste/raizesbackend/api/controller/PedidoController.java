package br.com.raizesdonordeste.raizesbackend.api.controller;

import br.com.raizesdonordeste.raizesbackend.api.dto.AtualizarStatusPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.CriarPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.PedidoResponse;
import br.com.raizesdonordeste.raizesbackend.application.service.PedidoService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> criarPedido(@Valid @RequestBody CriarPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criarPedido(request));
    }

    @GetMapping
    public ResponseEntity<Page<PedidoResponse>> listarPedidos(
            @RequestParam(required = false) Long unidadeId,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(pedidoService.listarPedidos(unidadeId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE_MATRIZ', 'GERENTE_UNIDADE', 'ATENDENTE', 'COZINHA')")
    public ResponseEntity<PedidoResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.atualizarStatus(id, request));
    }
}