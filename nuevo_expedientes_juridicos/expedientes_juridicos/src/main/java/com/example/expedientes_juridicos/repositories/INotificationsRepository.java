
package com.example.expedientes_juridicos.repositories;

import com.example.expedientes_juridicos.models.NotificationsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface INotificationsRepository
        extends JpaRepository<NotificationsModel, Long> {

    List<NotificationsModel> findByIdUser(Long idUser);

    List<NotificationsModel> findByIdAppointment(Long idAppointment);

    List<NotificationsModel> findByIdFile(Long idFile);

    List<NotificationsModel> findByIdStatus(Long idStatus);
}
