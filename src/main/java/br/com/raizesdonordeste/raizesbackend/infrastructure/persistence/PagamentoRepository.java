package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;

import br.com.raizesdonordeste.raizesbackend.domain.model.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    List<Pagamento> findByPedidoId(Long pedidoId);
}