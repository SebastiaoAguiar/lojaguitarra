package br.unitins.lojaguitarra.repository;

import java.util.List;

import br.unitins.lojaguitarra.model.PedidoGuitarra;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoGuitarraRepository implements PanacheRepository<PedidoGuitarra> {

    public List<PedidoGuitarra> findByUsuario(Long usuarioId) {
        return list("usuario.id = ?1 order by dataPedido desc", usuarioId);
    }
}
