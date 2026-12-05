package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.LegalEventModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ILegalEventRepository
        extends JpaRepository<LegalEventModel, Long> {

    // Consultar actuaciones de un expediente
    List<LegalEventModel> findByIdFile(Long idFile);
}
