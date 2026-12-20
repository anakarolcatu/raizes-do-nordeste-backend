package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;

import br.com.raizesdonordeste.raizesbackend.domain.model.ItemPedido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Long> {
}