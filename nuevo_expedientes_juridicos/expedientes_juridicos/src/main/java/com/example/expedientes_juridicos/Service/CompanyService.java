package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.CompanyModel;
import com.example.expedientes_juridicos.repositories.ICompanyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final ICompanyRepository companyRepository;

    public CompanyService(ICompanyRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    // Consultar todas las empresas
    public List<CompanyModel> findAll() {
        return companyRepository.findAll();
    }

    // Consultar empresa por ID
    public Optional<CompanyModel> findById(Long id) {
        return companyRepository.findById(id);
    }

    // Buscar empresa por nombre
    public Optional<CompanyModel> findByName(String name) {
        return companyRepository.findByNameIgnoreCase(name);
    }

    // Buscar empresa por dominio
    public Optional<CompanyModel> findByDomain(String domain) {
        return companyRepository.findByDomainIgnoreCase(domain);
    }

    // Registrar empresa
    public CompanyModel save(CompanyModel company) {

        validateCompany(company);

        return companyRepository.save(company);
    }

    // Actualizar empresa
    public CompanyModel update(Long id, CompanyModel company) {

        CompanyModel existingCompany = companyRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("La empresa no existe."));

        validateCompany(company);

        existingCompany.setName(company.getName());
        existingCompany.setDescripcion(company.getDescripcion());
        existingCompany.setEmail(company.getEmail());
        existingCompany.setDomain(company.getDomain());
        existingCompany.setType(company.getType());

        return companyRepository.save(existingCompany);
    }

    // Validar información de la empresa
    private void validateCompany(CompanyModel company) {

        if (company == null) {
            throw new RuntimeException(
                    "Los datos de la empresa son obligatorios.");
        }

        if (company.getName() == null
                || company.getName().isBlank()) {
            throw new RuntimeException(
                    "El nombre de la empresa es obligatorio.");
        }
    }
}
