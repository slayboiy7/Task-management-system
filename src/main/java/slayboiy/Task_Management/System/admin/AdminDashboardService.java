package slayboiy.Task_Management.System.admin;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import slayboiy.Task_Management.System.admin.dto.AdminDashboardResponse;
import slayboiy.Task_Management.System.admin.dto.UserPerformanceDto;
import slayboiy.Task_Management.System.task.persistence.TaskRepository;
import slayboiy.Task_Management.System.task.persistence.UserTaskPerformanceProjection;
import slayboiy.Task_Management.System.user.UserEntity;
import slayboiy.Task_Management.System.user.UserRepository;
import slayboiy.Task_Management.System.user.dto.UserDto;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class AdminDashboardService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public AdminDashboardService(
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard(YearMonth month) {
        LocalDateTime monthStart = month.atDay(1).atStartOfDay();
        LocalDateTime nextMonthStart = month.plusMonths(1).atDay(1).atStartOfDay();

        long totalCreated = taskRepository
                .countCreatedInPeriod(
                        monthStart,
                        nextMonthStart
                );

        Map<Long, UserTaskPerformanceProjection> performanceByUser = taskRepository
                .findUserPerformanceForPeriod(monthStart, nextMonthStart)
                .stream()
                .collect(Collectors.toMap(
                        UserTaskPerformanceProjection::getUserId,
                        Function.identity()
                ));

        var rankedUsers = userRepository.findAll()
                .stream()
                .map(user -> toDraft(user, performanceByUser.get(user.getId())))
                .sorted(
                        Comparator.comparingLong(UserPerformanceDraft::completed).reversed()
                                .thenComparing(
                                        Comparator.comparingDouble(UserPerformanceDraft::onTimeRate).reversed()
                                )
                                .thenComparing(UserPerformanceDraft::lastName)
                                .thenComparing(UserPerformanceDraft::firstName)
                )
                .toList();

        var leaderboard = IntStream.range(0, rankedUsers.size())
                .mapToObj(index -> rankedUsers.get(index).withRank(index + 1))
                .toList();

        long totalCompleted = leaderboard.stream()
                .mapToLong(UserPerformanceDto::completed)
                .sum();
        long completedOnTime = leaderboard.stream()
                .mapToLong(UserPerformanceDto::completedOnTime)
                .sum();
        long completedLate = leaderboard.stream()
                .mapToLong(UserPerformanceDto::completedLate)
                .sum();
        long activeContributors = leaderboard.stream()
                .filter(user -> user.completed() > 0)
                .count();

        return new AdminDashboardResponse(
                month,
                totalCreated,
                totalCompleted,
                completedOnTime,
                completedLate,
                percentage(completedOnTime, totalCompleted),
                activeContributors,
                leaderboard
        );
    }

    private UserPerformanceDraft toDraft(
            UserEntity user,
            UserTaskPerformanceProjection performance
    ) {
        long completed = performance == null ? 0 : performance.getCompleted();
        long completedOnTime = performance == null ? 0 : performance.getCompletedOnTime();
        long completedLate = performance == null ? 0 : performance.getCompletedLate();

        return new UserPerformanceDraft(
                user,
                completed,
                completedOnTime,
                completedLate,
                percentage(completedOnTime, completed)
        );
    }

    private double percentage(long value, long total) {
        if (total == 0) {
            return 0;
        }
        return Math.round(value * 10_000.0 / total) / 100.0;
    }

    private record UserPerformanceDraft(
            UserEntity user,
            long completed,
            long completedOnTime,
            long completedLate,
            double onTimeRate
    ) {
        private String firstName() {
            return user.getFirstName();
        }

        private String lastName() {
            return user.getLastName();
        }

        private UserPerformanceDto withRank(int rank) {
            return new UserPerformanceDto(
                    rank,
                    user.getId(),
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getRole(),
                    UserDto.from(user).avatarUrl(),
                    completed,
                    completedOnTime,
                    completedLate,
                    onTimeRate
            );
        }
    }
}
