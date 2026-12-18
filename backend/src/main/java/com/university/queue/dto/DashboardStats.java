package com.university.queue.dto;

import java.util.List;

public record DashboardStats(
        long totalStudents,
        long waiting,
        long inProgress,
        long completed,
        long cancelled,
        Integer currentQueueNumber,
        long ticketsToday,
        long completedToday,
        double averageServiceMinutes,
        List<DepartmentStat> studentsByDepartment
) {
}
