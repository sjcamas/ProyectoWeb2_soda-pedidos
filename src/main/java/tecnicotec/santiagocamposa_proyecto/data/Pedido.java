package tecnicotec.santiagocamposa_proyecto.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Table("pedidos")
public class Pedido {

    @Id
    private Long id;

    @NotBlank(message = "El nombre del cliente es obligatorio")
    @Size(max = 60, message = "El nombre del cliente no puede superar los 60 caracteres")
    private String nombreCliente;          // columna nombre_cliente

    private LocalDateTime fechaCreacion;   // columna fecha_creacion

    private Estado estado = Estado.NUEVO;

    private Long idUsuario;                // columna id_usuario

    private BigDecimal total = BigDecimal.ZERO;

    @MappedCollection(idColumn = "pedido_id", keyColumn = "posicion")
    private List<DetallePedido> detalles = new ArrayList<>();

}