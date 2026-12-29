package com.CLMTZ.Backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.CLMTZ.Backend.repository.admin.IBackupScheduleEntryRepository;
import com.CLMTZ.Backend.service.general.impl.ReminderSchedulerService;

@SpringBootTest
@ActiveProfiles("test")
class BackendApplicationTests {

    // El arranque no debe enviar recordatorios ni consultar tablas operativas.
    @MockitoBean
    private ReminderSchedulerService reminders;

    @MockitoBean
    private IBackupScheduleEntryRepository backupSchedules;

    @Test
    void contextLoads(@Autowired Environment environment) {
        assertFalse(environment.getRequiredProperty("spring.cloud.azure.keyvault.secret.property-source-enabled", Boolean.class));
    }

    @Test
    void usesInMemoryDatabase(@Autowired DataSource dataSource) throws Exception {
        try (var connection = dataSource.getConnection()) {
            assertEquals("jdbc:h2:mem:sgra", connection.getMetaData().getURL());
        }
    }
}
