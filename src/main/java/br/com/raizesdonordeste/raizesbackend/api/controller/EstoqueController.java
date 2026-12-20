package br.com.raizesdonordeste.raizesbackend.api.controller;

import br.com.raizesdonordeste.raizesbackend.api.dto.AtualizarEstoqueRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.EstoqueResponse;
import br.com.raizesdonordeste.raizesbackend.application.service.EstoqueService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/unidades/{unidadeId}/estoque")
public class EstoqueController {
    private final EstoqueService estoqueService;
    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public ResponseEntity<Page<EstoqueResponse>> listarPorUnidade(
            @PathVariable Long unidadeId,
            @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(estoqueService.listarPorUnidade(unidadeId, pageable));
    }
    @PutMapping("/{produtoId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE_MATRIZ', 'GERENTE_UNIDADE')")
    public ResponseEntity<EstoqueResponse> atualizarEstoque(
            @PathVariable Long unidadeId,
            @PathVariable Long produtoId,
            @Valid @RequestBody AtualizarEstoqueRequest request) {
        return ResponseEntity.ok(estoqueService.atualizarEstoque(unidadeId, produtoId, request));
    }
}
