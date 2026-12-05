
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.CommunicationsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ICommunicationsRepository
        extends JpaRepository<CommunicationsModel, Long> {

    List<CommunicationsModel> findByIdFile(Long idFile);

    List<CommunicationsModel> findByIdUser(Long idUser);

    List<CommunicationsModel> findByIdClient(Long idClient);
}
