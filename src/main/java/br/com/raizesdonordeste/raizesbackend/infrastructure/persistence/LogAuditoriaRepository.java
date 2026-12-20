package br.com.raizesdonordeste.raizesbackend.infrastructure.persistence;

import br.com.raizesdonordeste.raizesbackend.domain.model.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogAuditoriaRepository extends JpaRepository<LogAuditoria, Long> {
}