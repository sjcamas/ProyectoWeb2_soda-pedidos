package tecnicotec.santiagocamposa_proyecto.data;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
@Table("usuarios")
public class Usuario implements UserDetails {

    @Id
    private Long id;

    @Column("nombre_usuario")
    private String username;

    @Column("contrasena")
    private String password;

    private String nombreCompleto;   // columna nombre_completo

    private Rol rol;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }
}