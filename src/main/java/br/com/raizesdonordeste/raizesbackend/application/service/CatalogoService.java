package br.com.raizesdonordeste.raizesbackend.application.service;

import br.com.raizesdonordeste.raizesbackend.api.dto.ProdutoResponse;
import br.com.raizesdonordeste.raizesbackend.api.dto.UnidadeResponse;
import br.com.raizesdonordeste.raizesbackend.domain.model.Unidade;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.ProdutoRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UnidadeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoService {
    private final UnidadeRepository unidadeRepository;
    private final ProdutoRepository produtoRepository;

    public CatalogoService(UnidadeRepository unidadeRepository, ProdutoRepository produtoRepository) {
        this.unidadeRepository = unidadeRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<UnidadeResponse> listarUnidades() {
        return unidadeRepository.findAll().stream()
                .map(u -> new UnidadeResponse(
                        u.getId(),
                        u.getNome(),
                        u.getCidade(),
                        u.getEstado(),
                        u.getAtivo()
                ))
                .toList();
    }

    public List<ProdutoResponse> listarProdutos() {
        return produtoRepository.findAll().stream()
                .map(p -> new ProdutoResponse(
                        p.getId(),
                        p.getSku(),
                        p.getNome(),
                        p.getDescricao(),
                        p.getPrecoUnitario(),
                        p.getAtivo()
                ))
                .toList();
    }
}
