package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;
import br.com.raizesdonordeste.raizesbackend.domain.model.EstoqueUnidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstoqueUnidadeRepository extends JpaRepository<EstoqueUnidade, Long>{
    Page<EstoqueUnidade> findByUnidadeId(Long unidadeId, Pageable pageable);
    Optional<EstoqueUnidade> findByUnidadeIdAndProdutoId(Long unidadeId, Long produtoId);
}
