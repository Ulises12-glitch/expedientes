
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.NotificationsModel;
import com.example.expedientes_juridicos.repositories.INotificationsRepository;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.IAppoinmentsRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationsService {

    private final INotificationsRepository notificationsRepository;
    private final IUserRepository userRepository;
    private final IStatusRepository statusRepository;
    private final IFileRepository fileRepository;
    private final IAppoinmentsRepository appoinmentsRepository;

    public NotificationsService(
            INotificationsRepository notificationsRepository,
            IUserRepository userRepository,
            IStatusRepository statusRepository,
            IFileRepository fileRepository,
            IAppoinmentsRepository appoinmentsRepository) {

        this.notificationsRepository = notificationsRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.fileRepository = fileRepository;
        this.appoinmentsRepository = appoinmentsRepository;
    }

    // Consultar todas las notificaciones
    public List<NotificationsModel> findAll() {
        return notificationsRepository.findAll();
    }

    // Consultar notificación por ID
    public Optional<NotificationsModel> findById(Long id) {
        return notificationsRepository.findById(id);
    }

    // Consultar notificaciones por usuario
    public List<NotificationsModel> findByUserId(Long idUser) {

        if (idUser == null || !userRepository.existsById(idUser)) {
            throw new RuntimeException("No se encontró el usuario");
        }

        return notificationsRepository.findByIdUser(idUser);
    }

    // Consultar notificaciones por cita
    public List<NotificationsModel> findByAppointmentId(Long idAppointment) {

        if (idAppointment == null ||
                !appoinmentsRepository.existsById(idAppointment)) {
            throw new RuntimeException("No se encontró la cita");
        }

        return notificationsRepository.findByIdAppointment(idAppointment);
    }

    // Consultar notificaciones por expediente
    public List<NotificationsModel> findByFileId(Long idFile) {

        if (idFile == null || !fileRepository.existsById(idFile)) {
            throw new RuntimeException("No se encontró el expediente");
        }

        return notificationsRepository.findByIdFile(idFile);
    }

    // Consultar notificaciones por estado
    public List<NotificationsModel> findByStatusId(Long idStatus) {

        if (idStatus == null || !statusRepository.existsById(idStatus)) {
            throw new RuntimeException("No se encontró el estado");
        }

        return notificationsRepository.findByIdStatus(idStatus);
    }

    // Registrar notificación
    public NotificationsModel save(NotificationsModel notification) {

        validateNotification(notification);

        notification.setCreatedAt(LocalDateTime.now());

        return notificationsRepository.save(notification);
    }

    // Actualizar notificación
    public NotificationsModel update(
            Long id, NotificationsModel notification) {

        NotificationsModel existingNotification =
                notificationsRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la notificación con ID: " + id));

        validateNotification(notification);

        existingNotification.setIdUser(notification.getIdUser());
        existingNotification.setIdAppointment(
                notification.getIdAppointment());
        existingNotification.setIdFile(notification.getIdFile());
        existingNotification.setIdStatus(notification.getIdStatus());
        existingNotification.setTitle(notification.getTitle());
        existingNotification.setMessage(notification.getMessage());
        existingNotification.setNotificationType(
                notification.getNotificationType());

        return notificationsRepository.save(existingNotification);
    }

    // Cambiar estado de la notificación manualmente
    public NotificationsModel changeStatus(Long id, Long statusId) {

        NotificationsModel notification =
                notificationsRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la notificación con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException("El estado es obligatorio");
        }

        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException(
                    "No se encontró el estado con ID: " + statusId);
        }

        notification.setIdStatus(statusId);

        return notificationsRepository.save(notification);
    }

    // Validar información de la notificación
    private void validateNotification(NotificationsModel notification) {

        if (notification == null) {
            throw new RuntimeException(
                    "Los datos de la notificación son obligatorios");
        }

        if (notification.getIdUser() == null ||
                !userRepository.existsById(notification.getIdUser())) {
            throw new RuntimeException(
                    "El usuario no existe o no fue seleccionado");
        }

        if (notification.getIdStatus() == null ||
                !statusRepository.existsById(notification.getIdStatus())) {
            throw new RuntimeException(
                    "El estado no existe o no fue seleccionado");
        }

        if (notification.getIdAppointment() != null &&
                !appoinmentsRepository.existsById(
                        notification.getIdAppointment())) {
            throw new RuntimeException(
                    "No se encontró la cita relacionada");
        }

        if (notification.getIdFile() != null &&
                !fileRepository.existsById(notification.getIdFile())) {
            throw new RuntimeException(
                    "No se encontró el expediente relacionado");
        }

        if (notification.getTitle() == null ||
                notification.getTitle().isBlank()) {
            throw new RuntimeException("El título es obligatorio");
        }

        if (notification.getMessage() == null ||
                notification.getMessage().isBlank()) {
            throw new RuntimeException("El mensaje es obligatorio");
        }

        if (notification.getNotificationType() == null ||
                notification.getNotificationType().isBlank()) {
            throw new RuntimeException(
                    "El tipo de notificación es obligatorio");
        }
    }
}
