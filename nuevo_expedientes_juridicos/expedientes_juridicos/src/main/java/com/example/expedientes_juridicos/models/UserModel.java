package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "id_company", nullable = false)
    private Long idCompany;

    @Column(name = "id_role", nullable = false)
    private Long idRole;

    @Column(name = "id_status")
    private Long idStatus;

    @Column(name = "username", length = 100, nullable = false)
    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 150, nullable = false)
    private String email;
}
