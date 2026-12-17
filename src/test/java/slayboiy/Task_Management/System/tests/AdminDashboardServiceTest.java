package slayboiy.Task_Management.System.tests;

import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

import org.junit.jupiter.api.Test;
import slayboiy.Task_Management.System.admin.AdminDashboardService;
import slayboiy.Task_Management.System.task.persistence.TaskRepository;
import slayboiy.Task_Management.System.task.persistence.UserTaskPerformanceProjection;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;
import slayboiy.Task_Management.System.user.UserRepository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdminDashboardServiceTest {

    private final TaskRepository taskRepository = Mockito.mock(TaskRepository.class);
    private final UserRepository userRepository = Mockito.mock(UserRepository.class);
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

        Mockito.when(taskRepository.countCreatedInPeriod(from, to))
                .thenReturn(12L);
        Mockito.when(taskRepository.findUserPerformanceForPeriod(from, to))
                .thenReturn(List.of(performance));
        Mockito.when(userRepository.findAll()).thenReturn(List.of(manager, employee));

        var result = service.getDashboard(month);

        Assertions.assertEquals(12L, result.totalCreated());
        Assertions.assertEquals(8L, result.totalCompleted());
        Assertions.assertEquals(6L, result.completedOnTime());
        Assertions.assertEquals(2L, result.completedLate());
        Assertions.assertEquals(75.0, result.onTimeRate());
        Assertions.assertEquals(1L, result.activeContributors());
        Assertions.assertEquals(2, result.leaderboard().size());
        Assertions.assertEquals(2L, result.leaderboard().getFirst().userId());
        Assertions.assertEquals(1, result.leaderboard().getFirst().rank());
        Assertions.assertEquals(0L, result.leaderboard().getLast().completed());

        Mockito.verify(taskRepository).findUserPerformanceForPeriod(from, to);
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
        UserTaskPerformanceProjection projection = Mockito.mock(UserTaskPerformanceProjection.class);
        Mockito.when(projection.getUserId()).thenReturn(userId);
        Mockito.when(projection.getCompleted()).thenReturn(completed);
        Mockito.when(projection.getCompletedOnTime()).thenReturn(completedOnTime);
        Mockito.when(projection.getCompletedLate()).thenReturn(completedLate);
        return projection;
    }
}
