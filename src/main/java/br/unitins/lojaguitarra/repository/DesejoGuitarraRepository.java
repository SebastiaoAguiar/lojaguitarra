package br.unitins.lojaguitarra.repository;

import java.util.List;
import java.util.Optional;

import br.unitins.lojaguitarra.model.DesejoGuitarra;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DesejoGuitarraRepository implements PanacheRepository<DesejoGuitarra> {

    public List<DesejoGuitarra> findByUsuario(Long usuarioId) {
        return list("usuario.id = ?1 order by dataInclusao desc", usuarioId);
    }

    public Optional<DesejoGuitarra> findByUsuarioAndGuitarra(Long usuarioId, Long guitarraId) {
        return find("usuario.id = ?1 and guitarra.id = ?2", usuarioId, guitarraId).firstResultOptional();
    }
}
