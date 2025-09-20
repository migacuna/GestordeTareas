package com.example.gestorTareas.servicio;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.gestorTareas.modelo.ERole;
import com.example.gestorTareas.modelo.Rol;
import com.example.gestorTareas.modelo.Usuario;
import com.example.gestorTareas.repositorio.RolRepositorio;
import com.example.gestorTareas.repositorio.TareaRepositorio;
import com.example.gestorTareas.repositorio.UsuarioRepositorio;


@Service
public class UsuarioServicioImpl implements UserDetailsService{

	private final UsuarioRepositorio usuarioRepositorio;
	private final PasswordEncoder passwordEncoder;
	private final RolRepositorio rolRepositorio;
		
	public UsuarioServicioImpl(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder, RolRepositorio rolRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder; 
        this.rolRepositorio = rolRepositorio;
    }
	
	@Autowired
	private TareaRepositorio tareaRepositorio;

	@Override
    @Transactional(readOnly = true) // Solo lectura, no modifica datos
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		 // 1. Busca el usuario en tu base de datos
        Usuario usuario = usuarioRepositorio.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        // 2. Transforma los roles de tu entidad Usuario en GrantedAuthority de Spring Security
        Set<org.springframework.security.core.GrantedAuthority> authorities = new HashSet<>();
        if (usuario.getRoles() != null) {
            usuario.getRoles().forEach(role -> {
            	
            	// Convierte tu ERole (ej. ROLE_ADMIN) a un String y luego a SimpleGrantedAuthority
                authorities.add(new org.springframework.security.core.authority.SimpleGrantedAuthority(role.getName().name()));
            });
        }

        // 3. Devuelve un objeto Usuario (en este caso, la clase User de Spring Security)
        // Contiene el username, la contraseña encriptada y las autoridades.
        return new User(usuario.getUsername(), usuario.getPassword(), authorities);
    }

    @Transactional
    public Usuario registerNewUser(String username, String rawPassword, String roleName) { // Este método espera un String para roleName
        if (usuarioRepositorio.findByUsername(username).isPresent()) {
            throw new RuntimeException("El nombre de usuario ya existe.");
        }

        Usuario newUser = new Usuario();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(rawPassword)); // Codifica la contraseña

        Set<Rol> roles = new HashSet<>();
        // Busca el rol por su nombre (ej. "ROLE_USER")
        Optional<Rol> roleOptional = rolRepositorio.findByName(ERole.valueOf(roleName));
        
        Rol role;
        if (roleOptional.isPresent()) {
            role = roleOptional.get();
        } else {
            // Si el rol no existe en la base de datos, lo crea y lo guarda
            role = new Rol();
            role.setName(ERole.valueOf(roleName));
            rolRepositorio.save(role);
        }
        roles.add(role);
        newUser.setRoles(roles); // Asigna el rol al nuevo usuario

        return usuarioRepositorio.save(newUser);
    }

    
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return usuarioRepositorio.findByUsername(username).isPresent();
    }
    
    public Optional<Usuario> findByUsername(String username) {
        return usuarioRepositorio.findByUsername(username);
    }
    
    @Transactional(readOnly = true)
    public List<Usuario> findAllUsers() {
        return usuarioRepositorio.findAllUsersWithRolesAndTasks();
    }
    
    @Transactional
	public Usuario updateUser(Long id, Usuario updatedUser) {
	        return usuarioRepositorio.findById(id)
	                .map(existingUser -> {
	                    // Actualiza solo los campos que se permiten modificar
	                    if (updatedUser.getUsername() != null && !updatedUser.getUsername().isEmpty()) {
	                        existingUser.setUsername(updatedUser.getUsername());
	                    }
	                    if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
	                        // Siempre codifica la contraseña si se actualiza
	                        existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
	                    }
	                    // Puedes añadir lógica para actualizar roles si lo necesitas, pero es más complejo
	                    return usuarioRepositorio.save(existingUser);
	                })
	                .orElseThrow(() -> new ResponseStatusException(
	                        HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id
	                ));
	}
    
    @Transactional
	public void deleteUser(Long id) {
	        if (!usuarioRepositorio.existsById(id)) {
	            throw new ResponseStatusException(
	                    HttpStatus.NOT_FOUND, "Usuario no encontrado con ID: " + id
	            );
	        }
	        usuarioRepositorio.deleteById(id);
	}
    
    @Transactional
    public Usuario addRoleToExistingUser(String username, ERole roleToAdd) {
        Usuario user = usuarioRepositorio.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        Rol role = rolRepositorio.findByName(roleToAdd)
                .orElseGet(() -> {
                    Rol newRole = new Rol();
                    newRole.setName(roleToAdd);
                    return rolRepositorio.save(newRole);
                });

        user.getRoles().add(role);
        return usuarioRepositorio.save(user);
    }
    

    // Metodo para contar las tareas pendientes
    @Transactional(readOnly = true)
    public long getPendingTasksCount(Usuario usuario) {
        return tareaRepositorio.countByUsuarioAndCompletadaFalse(usuario);
    }
    
    @Transactional
    public void deleteUserById(Long id) {
        usuarioRepositorio.deleteById(id);
    }

}
