package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.StatusModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IStatusRepository
        extends JpaRepository<StatusModel, Long> {

    Optional<StatusModel> findByStatusIgnoreCase(String status);
}