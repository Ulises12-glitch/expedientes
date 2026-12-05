package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.ClientModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IClientRepository
        extends JpaRepository<ClientModel, Long> {
}
