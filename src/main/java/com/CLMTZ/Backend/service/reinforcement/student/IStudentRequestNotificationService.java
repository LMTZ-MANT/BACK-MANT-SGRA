package com.CLMTZ.Backend.service.reinforcement.student;

import com.CLMTZ.Backend.dto.reinforcement.student.StudentRequestSummaryDTO;

import java.util.List;

public interface IStudentRequestNotificationService {

    void sendGroupSessionEmails(StudentRequestSummaryDTO summary, Integer subjectId,
            List<Integer> participantIds, Integer requestId);

    void sendNewRequestEmails(StudentRequestSummaryDTO summary);
}
