
package com.example.expedientes_juridicos.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "client")
@Getter
@Setter
public class ClientModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_client", nullable = false)
    private Long idClient;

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

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;
}
