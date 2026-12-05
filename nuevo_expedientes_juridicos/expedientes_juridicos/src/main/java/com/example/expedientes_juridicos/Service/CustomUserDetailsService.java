package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.UserModel;
import com.example.expedientes_juridicos.models.RoleModel;
import com.example.expedientes_juridicos.models.StatusModel;

import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IRoleRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final IStatusRepository statusRepository;

    public CustomUserDetailsService(
            IUserRepository userRepository,
            IRoleRepository roleRepository,
            IStatusRepository statusRepository) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.statusRepository = statusRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        UserModel user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario o contraseña incorrectos"));

        if (user.getIdRole() == null || user.getIdStatus() == null) {
            throw new UsernameNotFoundException(
                    "La cuenta no tiene rol o estado asignado");
        }

        RoleModel role = roleRepository.findById(user.getIdRole())
                .orElseThrow(() ->
                        new UsernameNotFoundException("Rol no encontrado"));

        StatusModel status = statusRepository.findById(user.getIdStatus())
                .orElseThrow(() ->
                        new UsernameNotFoundException("Estado no encontrado"));

        String roleType = role.getRoleType();
        String statusName = status.getStatus();

        // Permitir únicamente administrador y abogado.
        boolean allowedRole = roleType != null &&
                (roleType.equalsIgnoreCase("administrador")
                        || roleType.equalsIgnoreCase("admin")
                        || roleType.equalsIgnoreCase("abogado"));

        // Permitir únicamente cuentas activas.
        boolean active = statusName != null &&
                (statusName.equalsIgnoreCase("activo")
                        || statusName.equalsIgnoreCase("Usuario activo"));

        if (!allowedRole || !active) {
            throw new UsernameNotFoundException(
                    "No tienes permisos para ingresar al sistema");
        }

        String securityRole = roleType.equalsIgnoreCase("abogado")
                ? "ABOGADO"
                : "ADMIN";

        return User.withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(securityRole)
                .build();
    }
}
