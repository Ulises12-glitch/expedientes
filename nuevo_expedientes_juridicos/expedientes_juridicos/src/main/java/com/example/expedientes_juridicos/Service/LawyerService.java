
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.LawyerModel;
import com.example.expedientes_juridicos.repositories.ILawyerRepository;
import com.example.expedientes_juridicos.repositories.ICompanyRepository;
import com.example.expedientes_juridicos.repositories.IStatusRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LawyerService {

    private final ILawyerRepository lawyerRepository;
    private final ICompanyRepository companyRepository;
    private final IStatusRepository statusRepository;

    public LawyerService(
            ILawyerRepository lawyerRepository,
            ICompanyRepository companyRepository,
            IStatusRepository statusRepository) {

        this.lawyerRepository = lawyerRepository;
        this.companyRepository = companyRepository;
        this.statusRepository = statusRepository;
    }

    // Consultar todos los abogados
    public List<LawyerModel> findAll() {
        return lawyerRepository.findAll();
    }

    // Consultar abogado por ID
    public Optional<LawyerModel> findById(Long id) {
        return lawyerRepository.findById(id);
    }

    // Registrar abogado
    public LawyerModel save(LawyerModel lawyer) {

        validateLawyer(lawyer);

        return lawyerRepository.save(lawyer);
    }

    // Actualizar abogado
    public LawyerModel update(Long id, LawyerModel lawyerData) {

        LawyerModel lawyer = lawyerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el abogado con ID: " + id));

        validateLawyer(lawyerData);

        lawyer.setIdCompany(lawyerData.getIdCompany());
        lawyer.setNames(lawyerData.getNames());
        lawyer.setLastname1(lawyerData.getLastname1());
        lawyer.setLastname2(lawyerData.getLastname2());
        lawyer.setSpecialty(lawyerData.getSpecialty());
        lawyer.setPhone(lawyerData.getPhone());
        lawyer.setEmail(lawyerData.getEmail());

        return lawyerRepository.save(lawyer);
    }

    // Cambiar estado del abogado
    public LawyerModel changeStatus(Long id, Long statusId) {

        LawyerModel lawyer = lawyerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "No se encontró el abogado con ID: " + id));

        if (statusId == null) {
            throw new RuntimeException(
                    "El estado del abogado es obligatorio");
        }

        // Comprobar que el estado exista
        if (!statusRepository.existsById(statusId)) {
            throw new RuntimeException(
                    "El estado seleccionado no existe");
        }

        lawyer.setIdStatus(statusId);

        return lawyerRepository.save(lawyer);
    }

    // Validar información del abogado
    private void validateLawyer(LawyerModel lawyer) {

        if (lawyer == null) {
            throw new RuntimeException(
                    "Los datos del abogado son obligatorios");
        }

        if (lawyer.getIdCompany() == null) {
            throw new RuntimeException(
                    "Debe seleccionar una empresa");
        }

        // Comprobar que la empresa exista
        if (!companyRepository.existsById(lawyer.getIdCompany())) {
            throw new RuntimeException(
                    "La empresa seleccionada no existe");
        }

        // Comprobar estado solamente si se proporciona
        if (lawyer.getIdStatus() != null &&
                !statusRepository.existsById(lawyer.getIdStatus())) {
            throw new RuntimeException(
                    "El estado seleccionado no existe");
        }

        if (lawyer.getNames() == null ||
                lawyer.getNames().isBlank()) {
            throw new RuntimeException(
                    "El nombre del abogado es obligatorio");
        }

        if (lawyer.getLastname1() == null ||
                lawyer.getLastname1().isBlank()) {
            throw new RuntimeException(
                    "El primer apellido es obligatorio");
        }

        if (lawyer.getEmail() == null ||
                lawyer.getEmail().isBlank()) {
            throw new RuntimeException(
                    "El correo electrónico es obligatorio");
        }
    }
}
