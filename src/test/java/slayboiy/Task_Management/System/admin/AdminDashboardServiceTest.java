package slayboiy.Task_Management.System.admin;

import org.junit.jupiter.api.Test;
import slayboiy.Task_Management.System.task.TaskRepository;
import slayboiy.Task_Management.System.task.UserTaskPerformanceProjection;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;
import slayboiy.Task_Management.System.user.UserRepository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminDashboardServiceTest {

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final AdminDashboardService service = new AdminDashboardService(
            taskRepository,
            userRepository
    );

    @Test
    void buildsMonthlyLeaderboardAndIncludesUsersWithoutCompletedTasks() {
        YearMonth month = YearMonth.of(2026, 8);
        LocalDateTime from = LocalDateTime.of(2026, 8, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 9, 1, 0, 0);

        UserEntity employee = user(2L, "Artem", "Shuchalin", Role.EMPLOYEE);
        UserEntity manager = user(1L, "Dmitriy", "Piankov", Role.MANAGER);
        UserTaskPerformanceProjection performance = performance(2L, 8L, 6L, 2L);

        when(taskRepository.countByCreateDateTimeGreaterThanEqualAndCreateDateTimeLessThan(from, to))
                .thenReturn(12L);
        when(taskRepository.findUserPerformanceForPeriod(from, to))
                .thenReturn(List.of(performance));
        when(userRepository.findAll()).thenReturn(List.of(manager, employee));

        var result = service.getDashboard(month);

        assertEquals(12L, result.totalCreated());
        assertEquals(8L, result.totalCompleted());
        assertEquals(6L, result.completedOnTime());
        assertEquals(2L, result.completedLate());
        assertEquals(75.0, result.onTimeRate());
        assertEquals(1L, result.activeContributors());
        assertEquals(2, result.leaderboard().size());
        assertEquals(2L, result.leaderboard().getFirst().userId());
        assertEquals(1, result.leaderboard().getFirst().rank());
        assertEquals(0L, result.leaderboard().getLast().completed());

        verify(taskRepository).findUserPerformanceForPeriod(from, to);
    }

    private UserEntity user(Long id, String firstName, String lastName, Role role) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setEmail(firstName.toLowerCase() + "@test.com");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        return user;
    }

    private UserTaskPerformanceProjection performance(
            Long userId,
            Long completed,
            Long completedOnTime,
            Long completedLate
    ) {
        UserTaskPerformanceProjection projection = mock(UserTaskPerformanceProjection.class);
        when(projection.getUserId()).thenReturn(userId);
        when(projection.getCompleted()).thenReturn(completed);
        when(projection.getCompletedOnTime()).thenReturn(completedOnTime);
        when(projection.getCompletedLate()).thenReturn(completedLate);
        return projection;
    }
}
