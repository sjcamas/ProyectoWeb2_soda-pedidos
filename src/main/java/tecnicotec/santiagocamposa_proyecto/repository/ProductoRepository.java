package tecnicotec.santiagocamposa_proyecto.repository;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tecnicotec.santiagocamposa_proyecto.data.Producto;

import java.util.List;

@Repository
public interface ProductoRepository extends CrudRepository<Producto, Long> {

    @Query("SELECT * FROM productos ORDER BY nombre_producto")
    List<Producto> buscarTodosOrdenados();

    @Query("SELECT * FROM productos WHERE disponible = TRUE ORDER BY nombre_producto")
    List<Producto> buscarDisponibles();

    @Query("SELECT COUNT(*) FROM productos WHERE LOWER(nombre_producto) = LOWER(:nombre)")
    int contarPorNombre(@Param("nombre") String nombre);

    @Query("SELECT COUNT(*) FROM detalles_pedido WHERE producto_id = :productoId")
    int contarUsosEnPedidos(@Param("productoId") Long productoId);
}