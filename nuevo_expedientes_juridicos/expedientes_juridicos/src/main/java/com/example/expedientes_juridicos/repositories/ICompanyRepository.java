
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.CompanyModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ICompanyRepository
        extends JpaRepository<CompanyModel, Long> {

    Optional<CompanyModel> findByNameIgnoreCase(String name);

    Optional<CompanyModel> findByDomainIgnoreCase(String domain);
}
