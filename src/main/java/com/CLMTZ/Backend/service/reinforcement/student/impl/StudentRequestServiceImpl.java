package com.CLMTZ.Backend.service.reinforcement.student.impl;

import com.CLMTZ.Backend.dto.reinforcement.student.*;
import com.CLMTZ.Backend.repository.reinforcement.student.StudentRequestRepository;
import com.CLMTZ.Backend.service.external.IStorageService;
import com.CLMTZ.Backend.service.reinforcement.student.IStudentRequestNotificationService;
import com.CLMTZ.Backend.service.reinforcement.student.StudentCatalogService;
import com.CLMTZ.Backend.service.reinforcement.student.StudentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class StudentRequestServiceImpl implements StudentRequestService {

    private final StudentRequestRepository studentRequestRepository;
    private final StudentCatalogService studentCatalogService;
    private final IStorageService storageService;
    private final IStudentRequestNotificationService notificationService;

    @Override
    public StudentRequestCreateResponseDTO create(StudentRequestCreateRequestDTO req, Integer userId,
            MultipartFile[] files) {
        // 1. Resolver el docente automáticamente por el paralelo del estudiante
        StudentSubjectTeacherDTO teacher = studentCatalogService.getTeacherForSubject(req.getSubjectId());
        if (teacher == null) {
            throw new IllegalStateException(
                    "No se encontró un docente asignado para esta asignatura en tu paralelo. " +
                            "Contacta a coordinación.");
        }

        // 2. Resolver el periodo activo
        ActivePeriodDTO activePeriod = studentCatalogService.getActivePeriod();
        if (activePeriod == null) {
            throw new IllegalStateException(
                    "No hay un periodo académico activo en este momento. Contacta a coordinación.");
        }

        // 3. Validar que sesiones grupales tengan al menos 1 participante
        boolean isGroupSession = req.getSessionTypeId() != null && req.getSessionTypeId() == 2;
        if (isGroupSession) {
            if (req.getParticipantIds() == null || req.getParticipantIds().isEmpty()) {
                throw new IllegalArgumentException(
                        "Para una sesión grupal debes seleccionar al menos 1 compañero.");
            }
        }

        // 4. Crear la solicitud en la base de datos
        Integer requestId = studentRequestRepository.createRequest(
                userId,
                req.getSubjectId(),
                teacher.getTeacherId(),
                req.getSessionTypeId(),
                req.getReason(),
                activePeriod.getPeriodId());

        // 4.1 Obtener resumen para notificaciones
        StudentRequestSummaryDTO summary = studentRequestRepository.getRequestSummary(requestId);

        // 5. Subir archivos a Azure Blob Storage y registrar URLs
        if (files != null) {
            for (MultipartFile file : files) {
                if (file != null && !file.isEmpty()) {
                    String fileUrl = storageService.uploadFiles(file);
                    studentCatalogService.addResourceUrl(requestId, fileUrl);
                }
            }
        }

        // 6. Si es sesión grupal, insertar participantes y notificar por correo
        if (isGroupSession && req.getParticipantIds() != null && !req.getParticipantIds().isEmpty()) {
            studentRequestRepository.addParticipants(requestId, req.getParticipantIds());

            notificationService.sendGroupSessionEmails(summary, req.getSubjectId(), req.getParticipantIds(), requestId);
        }

        // 7. Notificar creación (estudiante y docente)
        notificationService.sendNewRequestEmails(summary);

        return new StudentRequestCreateResponseDTO(requestId);
    }
}
