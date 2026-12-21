package br.com.raizesdonordeste.raizesbackend.application.service;

import br.com.raizesdonordeste.raizesbackend.api.dto.AtualizarStatusPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.CriarPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.ItemPedidoRequest;
import br.com.raizesdonordeste.raizesbackend.api.dto.ItemPedidoResponse;
import br.com.raizesdonordeste.raizesbackend.api.dto.PedidoResponse;
import br.com.raizesdonordeste.raizesbackend.domain.PerfilUsuario;
import br.com.raizesdonordeste.raizesbackend.domain.StatusPagamento;
import br.com.raizesdonordeste.raizesbackend.domain.StatusPedido;
import br.com.raizesdonordeste.raizesbackend.domain.model.EstoqueUnidade;
import br.com.raizesdonordeste.raizesbackend.domain.model.ItemPedido;
import br.com.raizesdonordeste.raizesbackend.domain.model.Pagamento;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final UnidadeRepository unidadeRepository;
    private final ProdutoRepository produtoRepository;
    private final EstoqueUnidadeRepository estoqueRepository;
    private final PagamentoRepository pagamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final GatewayPagamentoMock gatewayPagamentoMock;
    private final AuditoriaService auditoriaService;

    public PedidoService(PedidoRepository pedidoRepository,
                         UnidadeRepository unidadeRepository,
                         ProdutoRepository produtoRepository,
                         EstoqueUnidadeRepository estoqueRepository,
                         PagamentoRepository pagamentoRepository,
                         UsuarioRepository usuarioRepository,
                         GatewayPagamentoMock gatewayPagamentoMock,
                         AuditoriaService auditoriaService) {
        this.pedidoRepository = pedidoRepository;
        this.unidadeRepository = unidadeRepository;
        this.produtoRepository = produtoRepository;
        this.estoqueRepository = estoqueRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.gatewayPagamentoMock = gatewayPagamentoMock;
        this.auditoriaService = auditoriaService;
    }

    @Transactional
    public PedidoResponse criarPedido(CriarPedidoRequest request) {
        Usuario usuario = getUsuarioAutenticado();

        Unidade unidade = unidadeRepository.findById(request.unidadeId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada"));

        Pedido pedido = new Pedido();
        pedido.setUnidade(unidade);
        pedido.setCliente(usuario);
        pedido.setCanalPedido(request.canalPedido());

        BigDecimal valorTotal = BigDecimal.ZERO;
        List<EstoqueUnidade> estoquesParaAtualizar = new ArrayList<>();

        for (ItemPedidoRequest itemReq : request.itens()) {
            Produto produto = produtoRepository.findById(itemReq.produtoId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Produto não encontrado: ID " + itemReq.produtoId()));

            EstoqueUnidade estoque = estoqueRepository.findByUnidadeIdAndProdutoId(unidade.getId(), produto.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Estoque não cadastrado para o produto: " + produto.getNome()));

            if (estoque.getQuantidadeDisponivel() < itemReq.quantidade()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Estoque insuficiente para " + produto.getNome() +
                                " (disponível: " + estoque.getQuantidadeDisponivel() + ")"
                );
            }

            BigDecimal subtotal = produto.getPrecoUnitario().multiply(BigDecimal.valueOf(itemReq.quantidade()));
            valorTotal = valorTotal.add(subtotal);

            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemReq.quantidade());
            item.setPrecoUnitario(produto.getPrecoUnitario());
            item.setSubtotal(subtotal);
            pedido.getItens().add(item);

            estoque.setQuantidadeDisponivel(estoque.getQuantidadeDisponivel() - itemReq.quantidade());
            estoque.setAtualizadoEm(LocalDateTime.now());
            estoquesParaAtualizar.add(estoque);
        }

        pedido.setValorTotal(valorTotal);

        var resultadoPagamento = gatewayPagamentoMock.processar(request.formaPagamento(), valorTotal);

        if (resultadoPagamento.status() == StatusPagamento.APROVADO) {
            pedido.setStatus(StatusPedido.EM_PREPARO);
            estoqueRepository.saveAll(estoquesParaAtualizar);
        } else if (resultadoPagamento.status() == StatusPagamento.RECUSADO) {
            pedido.setStatus(StatusPedido.PAGAMENTO_RECUSADO);
        } else {
            pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        }

        Pedido pedidoSalvo = pedidoRepository.save(pedido);

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedidoSalvo);
        pagamento.setFormaPagamento(request.formaPagamento());
        pagamento.setStatus(resultadoPagamento.status());
        pagamento.setValor(valorTotal);
        pagamento.setReferenciaExterna(resultadoPagamento.referenciaExterna());
        pagamentoRepository.save(pagamento);

        auditoriaService.registrar(
                usuario,
                "CRIAR_PEDIDO",
                "PEDIDO",
                pedidoSalvo.getId(),
                "Canal: " + pedidoSalvo.getCanalPedido() +
                        " | Pagamento: " + resultadoPagamento.status() +
                        " | Ref: " + resultadoPagamento.referenciaExterna()
        );

        return toResponse(pedidoSalvo, resultadoPagamento.status().name());
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponse> listarPedidos(Long unidadeId, Pageable pageable) {
        Usuario usuario = getUsuarioAutenticado();

        Page<Pedido> pedidos;
        if (usuario.getPerfil() == PerfilUsuario.CLIENTE) {
            pedidos = pedidoRepository.findByClienteId(usuario.getId(), pageable);
        } else if (unidadeId != null) {
            pedidos = pedidoRepository.findByUnidadeId(unidadeId, pageable);
        } else {
            pedidos = pedidoRepository.findAll(pageable);
        }

        return pedidos.map(p -> toResponse(p, buscarUltimoStatusPagamento(p.getId())));
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        Usuario usuario = getUsuarioAutenticado();
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));

        if (usuario.getPerfil() == PerfilUsuario.CLIENTE &&
                (pedido.getCliente() == null || !pedido.getCliente().getId().equals(usuario.getId()))) {
            throw new AccessDeniedException("Você não tem permissão para visualizar este pedido");
        }

        return toResponse(pedido, buscarUltimoStatusPagamento(pedido.getId()));
    }

    @Transactional
    public PedidoResponse atualizarStatus(Long id, AtualizarStatusPedidoRequest request) {
        Usuario usuario = getUsuarioAutenticado();
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado"));

        if (usuario.getPerfil() == PerfilUsuario.GERENTE_UNIDADE) {
            if (usuario.getUnidade() == null || !usuario.getUnidade().getId().equals(pedido.getUnidade().getId())) {
                throw new AccessDeniedException("Gerente de unidade só pode alterar pedidos da própria unidade");
            }
        }

        StatusPedido statusAnterior = pedido.getStatus();
        pedido.setStatus(request.status());
        pedido.setAtualizadoEm(LocalDateTime.now());
        Pedido pedidoAtualizado = pedidoRepository.save(pedido);

        auditoriaService.registrar(
                usuario,
                "ATUALIZAR_STATUS_PEDIDO",
                "PEDIDO",
                pedidoAtualizado.getId(),
                "Status alterado de " + statusAnterior + " para " + request.status()
        );

        return toResponse(pedidoAtualizado, buscarUltimoStatusPagamento(pedidoAtualizado.getId()));
    }

    private Usuario getUsuarioAutenticado() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não autenticado");
        }
        return usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));
    }

    private String buscarUltimoStatusPagamento(Long pedidoId) {
        return pagamentoRepository.findByPedidoId(pedidoId).stream()
                .reduce((primeiro, segundo) -> segundo)
                .map(p -> p.getStatus().name())
                .orElse("NAO_INFORMADO");
    }

    private PedidoResponse toResponse(Pedido pedido, String statusPagamento) {
        List<ItemPedidoResponse> itens = pedido.getItens().stream()
                .map(item -> new ItemPedidoResponse(
                        item.getProduto().getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.getSubtotal()
                ))
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getUnidade().getId(),
                pedido.getUnidade().getNome(),
                pedido.getCliente() != null ? pedido.getCliente().getEmail() : null,
                pedido.getCanalPedido().name(),
                pedido.getStatus().name(),
                pedido.getValorTotal(),
                statusPagamento,
                pedido.getCriadoEm(),
                itens
        );
    }
}