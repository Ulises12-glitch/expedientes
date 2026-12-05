
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.CasesHistoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICasesHistoryRepository
        extends JpaRepository<CasesHistoryModel, Long> {

    List<CasesHistoryModel> findByIdFile(Long idFile);
}
