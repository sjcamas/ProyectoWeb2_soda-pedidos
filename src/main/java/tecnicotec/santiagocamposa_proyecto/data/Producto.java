package tecnicotec.santiagocamposa_proyecto.data;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@Table("Productos")
public class Producto {
    @Id
    private Long id;
    private String nombreProducto;
    private String descripcion;
    private BigDecimal precio;
    private boolean disponible = true;
}
