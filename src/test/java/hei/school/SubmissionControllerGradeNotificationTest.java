package hei.school;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class SubmissionControllerGradeNotificationTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private SmsSender smsSender;

    @InjectMocks
    private SubmissionController controller;

    private Map<String, Object> row() {
        Map<String, Object> row = new java.util.HashMap<>();
        row.put("max_points", new BigDecimal("20"));
        row.put("deadline", Date.valueOf("2026-11-10"));
        row.put("submitted_at", Timestamp.valueOf("2026-11-13 10:00:00"));
        row.put("full_name", "Clara Dupont");
        row.put("email", "clara@example.com");
        row.put("title", "Tri à bulles");
        row.put("phone", "+261 34 00 000 03");
        return row;
    }

    @Test
    void gradeSuccessSendsSms() {
        org.mockito.Mockito.when(jdbcTemplate.queryForList(org.mockito.ArgumentMatchers.any(String.class), org.mockito.ArgumentMatchers.any(Object[].class))).thenReturn(List.of(row()));
        assertDoesNotThrow(() -> controller.grade(1L, Map.of("points", 15, "feedback", "ok")));
        verify(jdbcTemplate).update(anyString(), any(), any(), any());
        verify(mailSender).send(org.mockito.ArgumentMatchers.any(org.springframework.mail.SimpleMailMessage.class));
        verify(smsSender).send(anyString(), anyString());
    }

    @Test
    void gradeSmsFailureStillOk() {
        org.mockito.Mockito.when(jdbcTemplate.queryForList(org.mockito.ArgumentMatchers.any(String.class), org.mockito.ArgumentMatchers.any(Object[].class))).thenReturn(List.of(row()));
        doThrow(new RuntimeException("SMS down")).when(smsSender).send(anyString(), anyString());
        assertDoesNotThrow(() -> controller.grade(1L, Map.of("points", 15, "feedback", "ok")));
        verify(jdbcTemplate).update(anyString(), any(), any(), any());
        verify(smsSender).send(anyString(), anyString());
    }
}
