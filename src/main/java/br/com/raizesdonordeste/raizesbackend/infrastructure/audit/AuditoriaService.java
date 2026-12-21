package br.com.raizesdonordeste.raizesbackend.infrastructure.audit;

import br.com.raizesdonordeste.raizesbackend.domain.model.LogAuditoria;
import br.com.raizesdonordeste.raizesbackend.domain.model.Usuario;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.LogAuditoriaRepository;
import org.springframework.stereotype.Service;

@Service
public class AuditoriaService {
    private final LogAuditoriaRepository logAuditoriaRepository;

    public AuditoriaService(LogAuditoriaRepository logAuditoriaRepository) {
        this.logAuditoriaRepository = logAuditoriaRepository;
    }

    public void registrar(Usuario usuario, String acao, String entidade, Long entidadeId, String detalhes) {
        LogAuditoria log = new LogAuditoria();
        log.setUsuario(usuario);
        log.setAcao(acao);
        log.setEntidade(entidade);
        log.setEntidadeId(entidadeId);
        log.setDetalhes(detalhes);
        logAuditoriaRepository.save(log);
    }
}
