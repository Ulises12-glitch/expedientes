
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.AppoinmentsModel;
import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.models.NotificationsModel;

import com.example.expedientes_juridicos.repositories.IAppoinmentsRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import com.example.expedientes_juridicos.repositories.ILawyerRepository;
import com.example.expedientes_juridicos.repositories.IUserRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppoinmentsService {

    private final IAppoinmentsRepository appoinmentsRepository;
    private final IFileRepository fileRepository;
    private final ILawyerRepository lawyerRepository;
    private final IUserRepository userRepository;
    private final IStatusRepository statusRepository;
    private final CasesHistoryService casesHistoryService;
    private final NotificationsService notificationsService;

    public AppoinmentsService(
            IAppoinmentsRepository appoinmentsRepository,
            IFileRepository fileRepository,
            ILawyerRepository lawyerRepository,
            IUserRepository userRepository,
            IStatusRepository statusRepository,
            CasesHistoryService casesHistoryService,
            NotificationsService notificationsService) {

        this.appoinmentsRepository = appoinmentsRepository;
        this.fileRepository = fileRepository;
        this.lawyerRepository = lawyerRepository;
        this.userRepository = userRepository;
        this.statusRepository = statusRepository;
        this.casesHistoryService = casesHistoryService;
        this.notificationsService = notificationsService;
    }

    // Consultar todas las citas
    public List<AppoinmentsModel> findAll() {
        return appoinmentsRepository.findAll();
    }

    // Consultar cita por ID
    public Optional<AppoinmentsModel> findById(Long id) {
        return appoinmentsRepository.findById(id);
    }

    // Consultar citas por expediente
    public List<AppoinmentsModel> findByFileId(Long idFile) {

        if (idFile == null || !fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente");
        }

        return appoinmentsRepository.findByIdFile(idFile);
    }

    // Consultar citas por abogado
    public List<AppoinmentsModel> findByLawyerId(Long idLawyer) {

        if (idLawyer == null || !lawyerRepository.existsById(idLawyer)) {
            throw new RuntimeException(
                    "No se encontró el abogado");
        }

        return appoinmentsRepository.findByIdLawyer(idLawyer);
    }

    // Consultar citas por usuario
    public List<AppoinmentsModel> findByUserId(Long idUser) {

        if (idUser == null || !userRepository.existsById(idUser)) {
            throw new RuntimeException(
                    "No se encontró el usuario");
        }

        return appoinmentsRepository.findByIdUser(idUser);
    }

    // Registrar una cita
    @Transactional
    public AppoinmentsModel save(AppoinmentsModel appointment) {

        validateAppointment(appointment);

        appointment.setCreatedAt(LocalDateTime.now());

        AppoinmentsModel savedAppointment =
                appoinmentsRepository.save(appointment);

        registerHistory(
                savedAppointment.getIdFile(),
                "Registro de cita",
                "Se programó la cita: " + savedAppointment.getTitle()
        );

        return savedAppointment;
    }

    // Actualizar una cita
    @Transactional
    public AppoinmentsModel update(
            Long id,
            AppoinmentsModel appointment) {

        AppoinmentsModel existingAppointment =
                appoinmentsRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la cita con ID: " + id));

        validateAppointment(appointment);

        Long previousFileId = existingAppointment.getIdFile();

        existingAppointment.setIdFile(appointment.getIdFile());
        existingAppointment.setIdLawyer(appointment.getIdLawyer());
        existingAppointment.setIdUser(appointment.getIdUser());
        existingAppointment.setIdStatus(appointment.getIdStatus());
        existingAppointment.setTitle(appointment.getTitle());
        existingAppointment.setEventType(appointment.getEventType());
        existingAppointment.setDescripcion(appointment.getDescripcion());
        existingAppointment.setStartDate(appointment.getStartDate());
        existingAppointment.setEndDate(appointment.getEndDate());
        existingAppointment.setLocation(appointment.getLocation());

        AppoinmentsModel updatedAppointment =
                appoinmentsRepository.save(existingAppointment);

        registerHistory(
                updatedAppointment.getIdFile(),
                "Actualización de cita",
                "Se actualizaron los datos de la cita: "
                        + updatedAppointment.getTitle()
        );

        // Registrar movimiento en el expediente anterior
        if (!previousFileId.equals(updatedAppointment.getIdFile())) {
            registerHistory(
                    previousFileId,
                    "Reasignación de cita",
                    "La cita " + updatedAppointment.getTitle()
                            + " fue trasladada a otro expediente."
            );
        }

        return updatedAppointment;
    }

    // Cambiar estado de una cita
    @Transactional
    public AppoinmentsModel changeStatus(Long id, Long statusId) {

        AppoinmentsModel appointment =
                appoinmentsRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la cita con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException(
                    "El estado es obligatorio");
        }

        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException(
                    "No se encontró el estado con ID: " + statusId);
        }

        Long previousStatus = appointment.getIdStatus();

        appointment.setIdStatus(statusId);

        AppoinmentsModel updatedAppointment =
                appoinmentsRepository.save(appointment);

        registerHistory(
                updatedAppointment.getIdFile(),
                "Cambio de estado de cita",
                "La cita " + updatedAppointment.getTitle()
                        + " cambió del estado ID "
                        + previousStatus + " al estado ID " + statusId
        );

        return updatedAppointment;
    }

    // Generar notificación manualmente para una cita
    @Transactional
    public NotificationsModel notifyAppointment(
            Long appointmentId,
            Long statusId) {

        AppoinmentsModel appointment =
                appoinmentsRepository.findById(appointmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "No se encontró la cita con ID: "
                                                + appointmentId));

        NotificationsModel notification = new NotificationsModel();

        notification.setIdUser(appointment.getIdUser());
        notification.setIdAppointment(appointmentId);
        notification.setIdFile(appointment.getIdFile());
        notification.setIdStatus(statusId);
        notification.setTitle("Notificación de cita");
        notification.setMessage(
                "Tienes una cita programada: "
                        + appointment.getTitle()
                        + ". Fecha: " + appointment.getStartDate()
        );
        notification.setNotificationType("Cita");

        return notificationsService.save(notification);
    }

    // Registrar movimiento en el historial
    private void registerHistory(
            Long idFile,
            String action,
            String description) {

        CasesHistoryModel history = new CasesHistoryModel();

        history.setIdFile(idFile);
        history.setAction(action);
        history.setDescripcion(description);
        history.setDateTime(LocalDateTime.now());

        casesHistoryService.save(history);
    }

    // Validar información de la cita
    private void validateAppointment(AppoinmentsModel appointment) {

        if (appointment == null) {
            throw new RuntimeException(
                    "Los datos de la cita son obligatorios");
        }

        if (appointment.getIdFile() == null ||
                !fileRepository.existsById(appointment.getIdFile())) {
            throw new RuntimeException(
                    "El expediente no existe o no fue seleccionado");
        }

        if (appointment.getIdLawyer() == null ||
                !lawyerRepository.existsById(appointment.getIdLawyer())) {
            throw new RuntimeException(
                    "El abogado no existe o no fue seleccionado");
        }

        if (appointment.getIdUser() == null ||
                !userRepository.existsById(appointment.getIdUser())) {
            throw new RuntimeException(
                    "El usuario no existe o no fue seleccionado");
        }

        if (appointment.getIdStatus() == null ||
                !statusRepository.existsById(appointment.getIdStatus())) {
            throw new RuntimeException(
                    "El estado no existe o no fue seleccionado");
        }

        if (appointment.getTitle() == null ||
                appointment.getTitle().isBlank()) {
            throw new RuntimeException(
                    "El título de la cita es obligatorio");
        }

        if (appointment.getEventType() == null ||
                appointment.getEventType().isBlank()) {
            throw new RuntimeException(
                    "El tipo de evento es obligatorio");
        }

        if (appointment.getStartDate() == null) {
            throw new RuntimeException(
                    "La fecha de inicio es obligatoria");
        }

        if (appointment.getEndDate() == null) {
            throw new RuntimeException(
                    "La fecha de finalización es obligatoria");
        }

        if (!appointment.getEndDate().isAfter(appointment.getStartDate())) {
            throw new RuntimeException(
                    "La fecha de finalización debe ser posterior a la fecha de inicio");
        }
    }
}
