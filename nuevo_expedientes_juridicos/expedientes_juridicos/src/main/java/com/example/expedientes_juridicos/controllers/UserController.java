package com.example.expedientes_juridicos.controllers;

import com.example.expedientes_juridicos.Service.UserService;
import com.example.expedientes_juridicos.models.UserModel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Consultar todos los usuarios
    @GetMapping
    public ResponseEntity<List<UserModel>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    // Consultar usuario por ID
    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable Long id) {

        return userService.findById(id)
                .map(user -> ResponseEntity.ok(user))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Registrar usuario
    @PostMapping
    public ResponseEntity<?> save(@RequestBody UserModel user) {

        try {
            UserModel savedUser = userService.save(user);

            // No devolver la contraseña
            savedUser.setPassword(null);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(savedUser);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Actualizar usuario
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody UserModel user) {

        try {
            UserModel updatedUser = userService.update(id, user);

            // No devolver la contraseña
            updatedUser.setPassword(null);

            return ResponseEntity.ok(updatedUser);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Eliminar usuario
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {

        try {
            userService.deleteById(id);

            return ResponseEntity.ok(
                    Map.of("message", "Usuario eliminado correctamente")
            );

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
