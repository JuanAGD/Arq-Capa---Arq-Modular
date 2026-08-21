package co.usta.taller_monolito.repository;

import co.usta.taller_monolito.model.EstadoPedido;
import co.usta.taller_monolito.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByEstado(EstadoPedido estado);
}
