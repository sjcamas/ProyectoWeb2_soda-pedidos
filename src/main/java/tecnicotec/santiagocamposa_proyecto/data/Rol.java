package tecnicotec.santiagocamposa_proyecto.data;

import lombok.Getter;

@Getter
public enum Rol {
    ADMIN("Administrador"),
    CAJERO("Cajero");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

}