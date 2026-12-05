
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.FileModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IFileRepository extends JpaRepository<FileModel, Long> {

    Optional<FileModel> findByNumFile(String numFile);

    boolean existsByNumFile(String numFile);

    List<FileModel> findByIdClient(Long idClient);

    List<FileModel> findByIdLawyer(Long idLawyer);

    List<FileModel> findByIdStatus(Long idStatus);
}
