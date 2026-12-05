package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.FileAssignmentsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IFileAssignmentsRepository
        extends JpaRepository<FileAssignmentsModel, Long> {

    // Consultar asignaciones de un expediente
    List<FileAssignmentsModel> findByIdFile(Long idFile);

    // Verificar si el usuario ya tiene una asignación activa
    boolean existsByIdFileAndIdUserAndIsActiveTrue(
            Long idFile, Long idUser);
}
