package tecnicotec.santiagocamposa_proyecto.data;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Data
@Table("Productos")
public class Producto {
    @Id
    private Long id;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
    private String nombreProducto;

    @Size(max = 500, message = "La descripcion es muy larga")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "1.00", message = "El precio debe ser mayor que cero")
    private BigDecimal precio;

    private boolean disponible = true;
}
