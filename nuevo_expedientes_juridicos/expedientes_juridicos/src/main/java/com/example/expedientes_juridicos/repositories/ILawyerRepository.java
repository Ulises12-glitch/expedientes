
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.LawyerModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ILawyerRepository
        extends JpaRepository<LawyerModel, Long> {
}
