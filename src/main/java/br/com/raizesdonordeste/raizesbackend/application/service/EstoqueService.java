package br.com.raizesdonordeste.raizesbackend.application.service;

import br.com.raizesdonordeste.raizesbackend.api.dto.AtualizarEstoqueRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.EstoqueResponse;
import br.com.raizesdonordeste.raizesbackend.domain.PerfilUsuario;
import br.com.raizesdonordeste.raizesbackend.domain.model.EstoqueUnidade;
import br.com.raizesdonordeste.raizesbackend.domain.model.Usuario;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.EstoqueUnidadeRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class EstoqueService {

    private final EstoqueUnidadeRepository estoqueRepository;
    private final UsuarioRepository usuarioRepository;

    public EstoqueService(EstoqueUnidadeRepository estoqueRepository,
                          UsuarioRepository usuarioRepository) {
        this.estoqueRepository = estoqueRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public Page<EstoqueResponse> listarPorUnidade(Long unidadeId, Pageable pageable) {
        return estoqueRepository.findByUnidadeId(unidadeId, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public EstoqueResponse atualizarEstoque(Long unidadeId, Long produtoId, AtualizarEstoqueRequest request) {
        validarPermissaoUnidade(unidadeId);

        EstoqueUnidade estoque = estoqueRepository.findByUnidadeIdAndProdutoId(unidadeId, produtoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Registro de estoque não encontrado para esta unidade e produto"
                ));

        estoque.setQuantidadeDisponivel(request.quantidadeDisponivel());
        estoque.setAtualizadoEm(LocalDateTime.now());

        return toResponse(estoqueRepository.save(estoque));
    }

    private void validarPermissaoUnidade(Long unidadeId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

        if (usuario.getPerfil() == PerfilUsuario.GERENTE_UNIDADE) {
            if (usuario.getUnidade() == null || !usuario.getUnidade().getId().equals(unidadeId)) {
                throw new AccessDeniedException("Gerente de unidade só pode alterar o estoque da própria unidade");
            }
        }
    }

    private EstoqueResponse toResponse(EstoqueUnidade estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getUnidade().getId(),
                estoque.getUnidade().getNome(),
                estoque.getProduto().getId(),
                estoque.getProduto().getSku(),
                estoque.getProduto().getNome(),
                estoque.getQuantidadeDisponivel(),
                estoque.getAtualizadoEm()
        );
    }
}