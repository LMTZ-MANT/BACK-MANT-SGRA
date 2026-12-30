package com.CLMTZ.Backend.service.reinforcement.student.impl;

import com.CLMTZ.Backend.dto.reinforcement.student.*;
import com.CLMTZ.Backend.repository.reinforcement.student.StudentRequestRepository;
import com.CLMTZ.Backend.service.external.IEmailService;
import com.CLMTZ.Backend.service.external.IStorageService;
import com.CLMTZ.Backend.service.reinforcement.student.StudentCatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class StudentRequestServiceImplTest {

    private static final String REASON = "Repasar la asignatura";
    private final StudentRequestRepository repository = mock(StudentRequestRepository.class);
    private final StudentCatalogService catalog = mock(StudentCatalogService.class);
    private final IStorageService storage = mock(IStorageService.class);
    private final IEmailService email = mock(IEmailService.class);
    private final StudentRequestServiceImpl service = new StudentRequestServiceImpl(
            repository, catalog, storage, new StudentRequestNotificationServiceImpl(catalog, email));

    @BeforeEach
    void configureCatalog() {
        when(catalog.getTeacherForSubject(4))
                .thenReturn(new StudentSubjectTeacherDTO(20, "Docente", "docente@example.test"));
        when(catalog.getActivePeriod()).thenReturn(new ActivePeriodDTO(30, "Periodo de prueba"));
    }

    @Test
    void createsIndividualRequestWithAttachmentAndNotifiesStudentAndTeacher() {
        configureRequest(1);
        var file = new MockMultipartFile("files", "apoyo.txt", "text/plain", new byte[]{1});
        String resourceUrl = "https://example.test/apoyo.txt";
        when(storage.uploadFiles(file)).thenReturn(resourceUrl);

        var request = new StudentRequestCreateRequestDTO(4, 1, REASON, List.of());
        var result = service.create(request, 10, new MultipartFile[]{file});

        assertEquals(42, result.getRequestId());
        verify(repository).createRequest(10, 4, 20, 1, REASON, 30);
        verify(catalog).addResourceUrl(42, resourceUrl);
        verifyStandardNotifications();
        verifyNoMoreInteractions(email);
    }

    @Test
    void createsGroupRequestAndInvitesOnlySelectedParticipant() {
        configureRequest(2);
        when(catalog.getClassmatesBySubject(4)).thenReturn(List.of(
                new ClassmateItemDTO(50, "Participante elegido", "elegido@example.test"),
                new ClassmateItemDTO(51, "Participante no elegido", "otro@example.test")));

        var request = new StudentRequestCreateRequestDTO(4, 2, REASON, List.of(50));
        var result = service.create(request, 10, null);

        assertEquals(42, result.getRequestId());
        verify(repository).createRequest(10, 4, 20, 2, REASON, 30);
        verify(repository).addParticipants(42, List.of(50));
        verify(email).sendEmailAsync(eq("elegido@example.test"),
                eq("SGRA - Has sido invitado a una tutoría grupal"), contains("Solicitud #42"));
        verifyStandardNotifications();
        verifyNoMoreInteractions(email);
    }

    @Test
    void rejectsGroupRequestWithoutParticipantsBeforeSavingOrNotifying() {
        var request = new StudentRequestCreateRequestDTO(4, 2, REASON, List.of());
        var exception = assertThrows(IllegalArgumentException.class, () -> service.create(request, 10, null));

        assertEquals("Para una sesión grupal debes seleccionar al menos 1 compañero.", exception.getMessage());
        verifyNoInteractions(repository, storage, email);
    }

    private void configureRequest(int sessionType) {
        when(repository.createRequest(10, 4, 20, sessionType, REASON, 30)).thenReturn(42);
        when(repository.getRequestSummary(42)).thenReturn(new StudentRequestSummaryDTO(
                42, "Estudiante", "estudiante@example.test", "Docente", "docente@example.test",
                "Bases de Datos", "Quinto semestre", "A", REASON));
    }

    private void verifyStandardNotifications() {
        verify(email).sendEmailAsync(eq("estudiante@example.test"),
                eq("SGRA - Solicitud registrada (#42)"), contains(REASON));
        verify(email).sendEmailAsync(eq("docente@example.test"),
                eq("SGRA - Nueva solicitud recibida (#42)"), contains(REASON));
    }
}
