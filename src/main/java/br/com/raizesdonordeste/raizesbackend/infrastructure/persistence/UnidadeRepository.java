package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;
import br.com.raizesdonordeste.raizesbackend.domain.model.Unidade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnidadeRepository extends JpaRepository<Unidade, Long> {
}
