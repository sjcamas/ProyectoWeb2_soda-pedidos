package tecnicotec.santiagocamposa_proyecto.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tecnicotec.santiagocamposa_proyecto.data.Rol;
import tecnicotec.santiagocamposa_proyecto.data.Usuario;
import tecnicotec.santiagocamposa_proyecto.repository.UsuarioRepository;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** buscar al que intenta entrar. */
    public Optional<Usuario> authenticate(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return usuarioRepository.findByUsername(username.trim());
    }

    public Usuario registrar(Usuario usuario, String confirmacion) {
        if (!usuario.getPassword().equals(confirmacion)) {
            throw new ReglaNegocioException("Las contrasenas no coinciden");
        }
        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()) {
            throw new ReglaNegocioException(
                    "El nombre de usuario ya esta registrado");
        }

        usuario.setId(null);
        usuario.setRol(Rol.CAJERO);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }
}