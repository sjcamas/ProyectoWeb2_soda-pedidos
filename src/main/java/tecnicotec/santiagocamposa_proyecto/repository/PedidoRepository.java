package tecnicotec.santiagocamposa_proyecto.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import tecnicotec.santiagocamposa_proyecto.data.Estado;
import tecnicotec.santiagocamposa_proyecto.data.Pedido;

import java.util.List;

@Repository
public interface PedidoRepository extends CrudRepository<Pedido, Long> {

    List<Pedido> findByIdUsuario(Long idUsuario);

    List<Pedido> findByEstado(Estado estado);

    List<Pedido> findByIdUsuarioAndEstado(Long idUsuario, Estado estado);
}