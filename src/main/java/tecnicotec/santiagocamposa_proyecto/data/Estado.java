package tecnicotec.santiagocamposa_proyecto.data;

import lombok.Getter;

@Getter
public enum Estado {
    NUEVO("Nuevo"),
    EN_PREPARACION("En preparacion"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public boolean esFinal() {
        return this == ENTREGADO;
    }

    public Estado siguiente() {
        return switch (this) {
            case NUEVO -> EN_PREPARACION;
            case EN_PREPARACION -> ENTREGADO;
            case ENTREGADO -> null;
        };
    }
}
