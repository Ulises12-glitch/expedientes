
package com.example.expedientes_juridicos.Service;

import com.example.expedientes_juridicos.models.CasesHistoryModel;
import com.example.expedientes_juridicos.repositories.ICasesHistoryRepository;
import com.example.expedientes_juridicos.repositories.IFileRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CasesHistoryService {

    private final ICasesHistoryRepository casesHistoryRepository;
    private final IFileRepository fileRepository;

    public CasesHistoryService(
            ICasesHistoryRepository casesHistoryRepository,
            IFileRepository fileRepository) {
        this.casesHistoryRepository = casesHistoryRepository;
        this.fileRepository = fileRepository;
    }

    // Consultar todo el historial
    public List<CasesHistoryModel> findAll() {
        return casesHistoryRepository.findAll();
    }

    // Consultar movimiento por ID
    public Optional<CasesHistoryModel> findById(Long id) {
        return casesHistoryRepository.findById(id);
    }

    // Consultar historial por expediente
    public List<CasesHistoryModel> findByFileId(Long idFile) {

        if (idFile == null || !fileRepository.existsById(idFile)) {
            throw new RuntimeException(
                    "No se encontró el expediente indicado."
            );
        }

        return casesHistoryRepository.findByIdFile(idFile);
    }

    // Registrar un nuevo movimiento
    public CasesHistoryModel save(CasesHistoryModel history) {

        if (history == null) {
            throw new RuntimeException(
                    "Los datos del historial son obligatorios."
            );
        }

        if (history.getIdFile() == null) {
            throw new RuntimeException(
                    "El expediente es obligatorio."
            );
        }

        if (!fileRepository.existsById(history.getIdFile())) {
            throw new RuntimeException(
                    "No se encontró el expediente indicado."
            );
        }

        if (history.getAction() == null ||
                history.getAction().isBlank()) {
            throw new RuntimeException(
                    "La acción del historial es obligatoria."
            );
        }

        // La fecha se genera automáticamente
        history.setDateTime(LocalDateTime.now());

        // Siempre se registra un nuevo movimiento
        return casesHistoryRepository.save(history);
    }
}
