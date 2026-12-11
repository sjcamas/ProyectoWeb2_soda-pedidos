package tecnicotec.santiagocamposa_proyecto.data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@Table("detalles_pedido")
public class DetallePedido {

    @NotNull(message = "Debe seleccionar un producto")
    private Long productoId; // columna producto_id

    private String nombreProducto; // columna nombre_producto
    private BigDecimal precioUnitario; // columna precio_unitario

    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private int cantidad;

    private BigDecimal subtotal;
}
