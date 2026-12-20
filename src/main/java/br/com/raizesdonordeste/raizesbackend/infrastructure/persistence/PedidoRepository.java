package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;

import br.com.raizesdonordeste.raizesbackend.domain.model.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Page<Pedido> findByUnidadeId(Long unidadeId, Pageable pageable);
    Page<Pedido> findByClienteId(Long clienteId, Pageable pageable);
}