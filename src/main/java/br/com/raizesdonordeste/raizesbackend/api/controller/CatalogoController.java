package br.com.raizesdonordeste.raizesbackend.api.controller;

import br.com.raizesdonordeste.raizesbackend.api.dto.ProdutoResponse;
import br.com.raizesdonordeste.raizesbackend.api.dto.UnidadeResponse;
import br.com.raizesdonordeste.raizesbackend.application.service.CatalogoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CatalogoController {
    private final CatalogoService catalogoService;
    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/unidades")
    public ResponseEntity<List<UnidadeResponse>> listarUnidades(){
        return ResponseEntity.ok(catalogoService.listarUnidades());
    }
    @GetMapping("/produtos")
    public ResponseEntity<List<ProdutoResponse>> listarProdutos(){
        return ResponseEntity.ok(catalogoService.listarProdutos());
    }
}
