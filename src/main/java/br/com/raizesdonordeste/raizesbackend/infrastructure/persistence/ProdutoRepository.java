package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;
import br.com.raizesdonordeste.raizesbackend.domain.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {
}
