package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.TasksModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ITasksRepository extends JpaRepository<TasksModel, Long> {

    List<TasksModel> findByIdFile(Long idFile);

    List<TasksModel> findByIdUser(Long idUser);

    List<TasksModel> findByIdStatus(Long idStatus);

    List<TasksModel> findByAssignedBy(Long assignedBy);
}
