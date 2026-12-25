package br.com.raizesdonordeste.raizesbackend.application.service;

import br.com.raizesdonordeste.raizesbackend.api.dto.CriarPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.ItemPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.PedidoResponse;
import br.com.raizesdonordeste.raizesbackend.domain.CanalPedido;
import br.com.raizesdonordeste.raizesbackend.domain.PerfilUsuario;
import br.com.raizesdonordeste.raizesbackend.domain.StatusPagamento;
import br.com.raizesdonordeste.raizesbackend.domain.StatusPedido;
import br.com.raizesdonordeste.raizesbackend.domain.model.EstoqueUnidade;
import br.com.raizesdonordeste.raizesbackend.domain.model.Pedido;
import br.com.raizesdonordeste.raizesbackend.domain.model.Produto;
import br.com.raizesdonordeste.raizesbackend.domain.model.Unidade;
import br.com.raizesdonordeste.raizesbackend.domain.model.Usuario;
import br.com.raizesdonordeste.raizesbackend.infrastructure.audit.AuditoriaService;
import br.com.raizesdonordeste.raizesbackend.infrastructure.gateway.GatewayPagamentoMock;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.EstoqueUnidadeRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.PagamentoRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.PedidoRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.ProdutoRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UnidadeRepository;
import br.com.raizesdonordeste.raizesbackend.infrastructure.persistence.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private UnidadeRepository unidadeRepository;
    @Mock private ProdutoRepository produtoRepository;
    @Mock private EstoqueUnidadeRepository estoqueRepository;
    @Mock private PagamentoRepository pagamentoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private GatewayPagamentoMock gatewayPagamentoMock;
    @Mock private AuditoriaService auditoriaService;

    @InjectMocks
    private PedidoService pedidoService;

    private Usuario usuario;
    private Unidade unidade;
    private Produto produto;
    private EstoqueUnidade estoque;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("cliente@raizes.com", null, List.of())
        );

        usuario = new Usuario();
        usuario.setEmail("cliente@raizes.com");
        usuario.setPerfil(PerfilUsuario.CLIENTE);

        unidade = new Unidade();
        unidade.setNome("Unidade Centro");

        produto = new Produto();
        produto.setNome("Tapioca de Carne de Sol");
        produto.setPrecoUnitario(new BigDecimal("25.00"));

        estoque = new EstoqueUnidade();
        estoque.setUnidade(unidade);
        estoque.setProduto(produto);
        estoque.setQuantidadeDisponivel(10);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveCriarPedidoAprovadoEBaixarEstoque() {
        CriarPedidoRequest request = new CriarPedidoRequest(
                1L, CanalPedido.APP, "PIX", List.of(new ItemPedidoRequest(1L, 2))
        );

        when(usuarioRepository.findByEmail("cliente@raizes.com")).thenReturn(Optional.of(usuario));
        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByUnidadeIdAndProdutoId(any(), any())).thenReturn(Optional.of(estoque));
        when(gatewayPagamentoMock.processar("PIX", new BigDecimal("50.00")))
                .thenReturn(new GatewayPagamentoMock.ResultadoPagamento(StatusPagamento.APROVADO, "MOCK-12345678"));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse response = pedidoService.criarPedido(request);

        assertEquals(StatusPedido.EM_PREPARO.name(), response.status());
        assertEquals(StatusPagamento.APROVADO.name(), response.statusPagamento());
        assertEquals(new BigDecimal("50.00"), response.valorTotal());
        assertEquals(8, estoque.getQuantidadeDisponivel());

        verify(estoqueRepository).saveAll(any());
        verify(pagamentoRepository).save(any());
        verify(auditoriaService).registrar(eq(usuario), eq("CRIAR_PEDIDO"), eq("PEDIDO"), any(), anyString());
    }

    @Test
    void deveCriarPedidoComPagamentoRecusadoSemBaixarEstoque() {
        CriarPedidoRequest request = new CriarPedidoRequest(
                1L, CanalPedido.APP, "CARTAO_RECUSADO", List.of(new ItemPedidoRequest(1L, 2))
        );

        when(usuarioRepository.findByEmail("cliente@raizes.com")).thenReturn(Optional.of(usuario));
        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByUnidadeIdAndProdutoId(any(), any())).thenReturn(Optional.of(estoque));
        when(gatewayPagamentoMock.processar("CARTAO_RECUSADO", new BigDecimal("50.00")))
                .thenReturn(new GatewayPagamentoMock.ResultadoPagamento(StatusPagamento.RECUSADO, "MOCK-87654321"));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        PedidoResponse response = pedidoService.criarPedido(request);

        assertEquals(StatusPedido.PAGAMENTO_RECUSADO.name(), response.status());
        assertEquals(StatusPagamento.RECUSADO.name(), response.statusPagamento());

        verify(estoqueRepository, never()).saveAll(any());
        verify(pagamentoRepository).save(any());
        verify(auditoriaService).registrar(eq(usuario), eq("CRIAR_PEDIDO"), eq("PEDIDO"), any(), anyString());
    }

    @Test
    void deveLancarConflictQuandoEstoqueInsuficiente() {
        CriarPedidoRequest request = new CriarPedidoRequest(
                1L, CanalPedido.APP, "PIX", List.of(new ItemPedidoRequest(1L, 99))
        );

        when(usuarioRepository.findByEmail("cliente@raizes.com")).thenReturn(Optional.of(usuario));
        when(unidadeRepository.findById(1L)).thenReturn(Optional.of(unidade));
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(produto));
        when(estoqueRepository.findByUnidadeIdAndProdutoId(any(), any())).thenReturn(Optional.of(estoque));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> pedidoService.criarPedido(request)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(pedidoRepository, never()).save(any());
        verify(gatewayPagamentoMock, never()).processar(any(), any());
    }
}