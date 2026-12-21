package br.com.raizesdonordeste.raizesbackend.infrastructure.gateway;

import br.com.raizesdonordeste.raizesbackend.domain.StatusPagamento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class GatewayPagamentoMock {
    private final String mockMode;
    public GatewayPagamentoMock(@Value("${app.payment.mock-mode:AUTO}") String mockMode) {
        this.mockMode = mockMode;
    }

    public ResultadoPagamento processar(String formaPagamento, BigDecimal valor) {
        String referencia = "MOCK-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();

        if ("RECUSADO".equalsIgnoreCase(mockMode) || "CARTAO_RECUSADO".equalsIgnoreCase(formaPagamento)) {
            return new ResultadoPagamento(StatusPagamento.RECUSADO, referencia);
        }
        if ("FALHA_INTEGRACAO".equalsIgnoreCase(mockMode)) {
            return new ResultadoPagamento(StatusPagamento.FALHA_INTEGRACAO, referencia);
        }
        return new ResultadoPagamento(StatusPagamento.APROVADO, referencia);
    }
    public record ResultadoPagamento(StatusPagamento status, String referenciaExterna) {}
}
