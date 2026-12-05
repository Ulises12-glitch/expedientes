
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "company")
@Getter
@Setter
public class CompanyModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_company", nullable = false)
    private Long idCompany;

    @Column(name = "id_status", nullable = true)
    private Long idStatus;

    @Column(name = "name", length = 150, nullable = true)
    private String name;

    @Column(name = "descripcion", columnDefinition = "TEXT", nullable = true)
    private String descripcion;

    @Column(name = "email", length = 150, nullable = true)
    private String email;

    @Column(name = "domain", length = 150, nullable = true)
    private String domain;

    @Column(name = "type", length = 80, nullable = true)
    private String type;
}
