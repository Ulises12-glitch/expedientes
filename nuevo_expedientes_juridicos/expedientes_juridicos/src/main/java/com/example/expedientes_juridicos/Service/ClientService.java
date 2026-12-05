package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.ClientModel;
import com.example.expedientes_juridicos.models.StatusModel;
import com.example.expedientes_juridicos.repositories.IClientRepository;
import com.example.expedientes_juridicos.repositories.ICompanyRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClientService {

    private final IClientRepository clientRepository;
    private final ICompanyRepository companyRepository;
    private final IStatusRepository statusRepository;

    public ClientService(
            IClientRepository clientRepository,
            ICompanyRepository companyRepository,
            IStatusRepository statusRepository) {

        this.clientRepository = clientRepository;
        this.companyRepository = companyRepository;
        this.statusRepository = statusRepository;
    }

    // =====================================================
    // CONSULTAR TODOS LOS CLIENTES
    // =====================================================

    public List<ClientModel> findAll() {
        return clientRepository.findAll();
    }

    // =====================================================
    // CONSULTAR CLIENTE POR ID
    // =====================================================

    public Optional<ClientModel> findById(Long id) {
        return clientRepository.findById(id);
    }

    // =====================================================
    // REGISTRAR CLIENTE
    // =====================================================

    public ClientModel save(ClientModel client) {

        validateClient(client);

        // Asignar automáticamente el estado Cliente activo
        // si no se recibió un estado en el registro.
        if (client.getIdStatus() == null) {

            StatusModel statusActivo = statusRepository
                    .findByStatusIgnoreCase("Cliente activo")
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "No se encontró el estado Cliente activo"));

            client.setIdStatus(statusActivo.getIdStatus());
        }

        return clientRepository.save(client);
    }

    // =====================================================
    // ACTUALIZAR CLIENTE
    // =====================================================

    public ClientModel update(Long id, ClientModel clientData) {

        ClientModel client = clientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el cliente con ID: " + id));

        // Conservar la empresa original del cliente
        clientData.setIdCompany(client.getIdCompany());

        // Conservar el estado original del cliente
        clientData.setIdStatus(client.getIdStatus());

        // Validar los datos recibidos
        validateClient(clientData);

        // Actualizar los datos personales
        client.setNames(clientData.getNames());
        client.setLastname1(clientData.getLastname1());
        client.setLastname2(clientData.getLastname2());
        client.setAddress(clientData.getAddress());
        client.setEmail(clientData.getEmail());
        client.setPhone(clientData.getPhone());

        return clientRepository.save(client);
    }

    // =====================================================
    // CAMBIAR ESTADO DEL CLIENTE
    // =====================================================

    public ClientModel changeStatus(Long id, Long statusId) {

        ClientModel client = clientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el cliente con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException(
                    "El estado del cliente es obligatorio");
        }

        // Comprobar que el estado exista
        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException(
                    "El estado seleccionado no existe");
        }

        client.setIdStatus(statusId);

        return clientRepository.save(client);
    }

    // =====================================================
    // VALIDAR INFORMACIÓN DEL CLIENTE
    // =====================================================

    private void validateClient(ClientModel client) {

        if (client == null) {
            throw new RuntimeException(
                    "Los datos del cliente son obligatorios");
        }

        if (client.getIdCompany() == null) {
            throw new RuntimeException(
                    "Debe seleccionar una empresa");
        }

        if (!companyRepository.existsById(client.getIdCompany())) {
            throw new RuntimeException(
                    "La empresa seleccionada no existe");
        }

        if (client.getIdStatus() != null &&
                !statusRepository.existsById(client.getIdStatus())) {
            throw new RuntimeException(
                    "El estado seleccionado no existe");
        }

        if (client.getNames() == null ||
                client.getNames().isBlank()) {
            throw new RuntimeException(
                    "El nombre del cliente es obligatorio");
        }

        if (client.getLastname1() == null ||
                client.getLastname1().isBlank()) {
            throw new RuntimeException(
                    "El primer apellido es obligatorio");
        }

        if (client.getEmail() == null ||
                client.getEmail().isBlank()) {
            throw new RuntimeException(
                    "El correo electrónico es obligatorio");
        }
    }
}
