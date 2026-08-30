package slayboiy.Task_Management.System.admin.dto;

import java.time.YearMonth;
import java.util.List;

public record AdminDashboardResponse(
        YearMonth month,
        long totalCreated,
        long totalCompleted,
        long completedOnTime,
        long completedLate,
        double onTimeRate,
        long activeContributors,
        List<UserPerformanceDto> leaderboard
) {
}
