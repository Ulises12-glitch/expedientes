package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "lawyer")
@Getter
@Setter
public class LawyerModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lawyer", nullable = false)
    private Long idLawyer;

    @Column(name = "id_company", nullable = false)
    private Long idCompany;

    @Column(name = "id_status")
    private Long idStatus;

    @Column(name = "names", length = 100, nullable = false)
    private String names;

    @Column(name = "lastname1", length = 100, nullable = false)
    private String lastname1;

    @Column(name = "lastname2", length = 100)
    private String lastname2;

    @Column(name = "specialty", length = 150)
    private String specialty;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "email", length = 150)
    private String email;
}
