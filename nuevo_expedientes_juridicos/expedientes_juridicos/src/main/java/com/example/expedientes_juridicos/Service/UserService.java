
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.UserModel;
import com.example.expedientes_juridicos.models.RoleModel;
import com.example.expedientes_juridicos.models.StatusModel;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IRoleRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IStatusRepository statusRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            IUserRepository userRepository,
            IRoleRepository roleRepository,
            IStatusRepository statusRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.statusRepository = statusRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Consultar todos los usuarios
    public List<UserModel> findAll() {
        return userRepository.findAll();
    }

    // Buscar usuario por ID
    public Optional<UserModel> findById(Long id) {
        return userRepository.findById(id);
    }

    // Registrar usuario
    public UserModel save(UserModel user) {

        if (userRepository.existsByUsernameIgnoreCase(user.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new RuntimeException("El correo electrónico ya está registrado");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userRepository.save(user);
    }

    // Actualizar usuario
    public UserModel update(Long id, UserModel userData) {

        UserModel user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!user.getUsername().equalsIgnoreCase(userData.getUsername())
                && userRepository.existsByUsernameIgnoreCase(userData.getUsername())) {
            throw new RuntimeException("El nombre de usuario ya existe");
        }

        if (!user.getEmail().equalsIgnoreCase(userData.getEmail())
                && userRepository.existsByEmailIgnoreCase(userData.getEmail())) {
            throw new RuntimeException("El correo electrónico ya está registrado");
        }

        user.setIdCompany(userData.getIdCompany());
        user.setIdRole(userData.getIdRole());
        user.setIdStatus(userData.getIdStatus());
        user.setUsername(userData.getUsername());
        user.setPhone(userData.getPhone());
        user.setEmail(userData.getEmail());

        if (userData.getPassword() != null
                && !userData.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userData.getPassword()));
        }

        return userRepository.save(user);
    }

    // Eliminar usuario
    public void deleteById(Long id) {

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }

        userRepository.deleteById(id);
    }

    // Autenticar usuario
    public UserModel login(String username, String password) {

        UserModel user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new RuntimeException("Usuario o contraseña incorrectos"));

        // Verificar contraseña
        if (password == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Usuario o contraseña incorrectos");
        }

        // Verificar que tenga un rol asignado
        if (user.getIdRole() == null) {
            throw new RuntimeException("El usuario no tiene un rol asignado");
        }

        RoleModel role = roleRepository.findById(user.getIdRole())
                .orElseThrow(() ->
                        new RuntimeException("El rol del usuario no existe"));

        // Permitir únicamente administrador y abogado
        String roleType = role.getRoleType();

        if (roleType == null ||
                !(roleType.equalsIgnoreCase("admin")
                        || roleType.equalsIgnoreCase("abogado"))) {
            throw new RuntimeException("No tienes permisos para ingresar al sistema");
        }

        // Verificar que tenga un estado asignado
        if (user.getIdStatus() == null) {
            throw new RuntimeException("La cuenta no tiene un estado asignado");
        }

        StatusModel status = statusRepository.findById(user.getIdStatus())
                .orElseThrow(() ->
                        new RuntimeException("El estado de la cuenta no existe"));

        // Permitir únicamente cuentas activas
        if (status.getStatus() == null ||
                !status.getStatus().equalsIgnoreCase("Usuario activo")) {
            throw new RuntimeException("Tu cuenta no está activa");
        }

        return user;
    }
}
