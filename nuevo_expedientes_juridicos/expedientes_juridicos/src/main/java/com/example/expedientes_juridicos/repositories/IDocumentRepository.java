
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.DocumentModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IDocumentRepository
        extends JpaRepository<DocumentModel, Long> {

    List<DocumentModel> findByIdFile(Long idFile);

}
