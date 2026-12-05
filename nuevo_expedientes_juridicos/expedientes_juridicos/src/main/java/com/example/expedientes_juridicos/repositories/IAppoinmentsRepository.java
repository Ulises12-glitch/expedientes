package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.AppoinmentsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IAppoinmentsRepository extends JpaRepository<AppoinmentsModel, Long> {

    List<AppoinmentsModel> findByIdFile(Long idFile);

    List<AppoinmentsModel> findByIdLawyer(Long idLawyer);

    List<AppoinmentsModel> findByIdUser(Long idUser);
}
