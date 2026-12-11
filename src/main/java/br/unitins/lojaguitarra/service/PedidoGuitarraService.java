package br.unitins.lojaguitarra.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import br.unitins.lojaguitarra.dto.CriarPedidoGuitarraDTO;
import br.unitins.lojaguitarra.dto.ItemPedidoGuitarraDTO;
import br.unitins.lojaguitarra.model.Cliente;
import br.unitins.lojaguitarra.model.Endereco;
import br.unitins.lojaguitarra.model.Guitarra;
import br.unitins.lojaguitarra.model.ItemPedidoGuitarra;
import br.unitins.lojaguitarra.model.PedidoGuitarra;
import br.unitins.lojaguitarra.model.Usuario;
import br.unitins.lojaguitarra.repository.GuitarraRepository;
import br.unitins.lojaguitarra.repository.PedidoGuitarraRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PedidoGuitarraService {

    @Inject
    PedidoGuitarraRepository repository;

    @Inject
    GuitarraRepository guitarraRepository;

    @Transactional
    public PedidoGuitarra criar(Usuario usuario, CriarPedidoGuitarraDTO dto) {
        if (!(usuario.getPessoa() instanceof Cliente cliente)) {
            throw new ForbiddenException("Somente clientes podem comprar guitarras.");
        }

        Endereco endereco = cliente.getEnderecos().stream()
                .filter(e -> e.getId().equals(dto.idEndereco()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Endereco nao encontrado."));

        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (ItemPedidoGuitarraDTO item : dto.itens()) {
            quantidades.merge(item.idGuitarra(), item.quantidade(), Integer::sum);
        }

        PedidoGuitarra pedido = new PedidoGuitarra();
        pedido.setUsuario(usuario);
        pedido.setEnderecoEntrega(endereco);

        double total = 0;
        for (Map.Entry<Long, Integer> entrada : quantidades.entrySet()) {
            Guitarra guitarra = guitarraRepository.findById(entrada.getKey());
            if (guitarra == null) {
                throw new NotFoundException("Guitarra nao encontrada: " + entrada.getKey());
            }
            ItemPedidoGuitarra item = new ItemPedidoGuitarra();
            item.setGuitarra(guitarra);
            item.setQuantidade(entrada.getValue());
            item.setPrecoUnitario(guitarra.getPreco());
            pedido.getItens().add(item);
            total += item.getSubtotal();
        }
        pedido.setTotal(Math.round(total * 100.0) / 100.0);

        repository.persist(pedido);
        return pedido;
    }

    public List<PedidoGuitarra> listarDoUsuario(Long usuarioId) {
        return repository.findByUsuario(usuarioId);
    }

    public PedidoGuitarra buscarDoUsuario(Long pedidoId, Long usuarioId) {
        PedidoGuitarra pedido = repository.findById(pedidoId);
        if (pedido == null || !pedido.getUsuario().getId().equals(usuarioId)) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }
}
