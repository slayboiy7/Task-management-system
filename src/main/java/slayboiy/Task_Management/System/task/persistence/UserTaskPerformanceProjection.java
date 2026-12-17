package slayboiy.Task_Management.System.task.persistence;

public interface UserTaskPerformanceProjection {

    Long getUserId();

    Long getCompleted();

    Long getCompletedOnTime();

    Long getCompletedLate();
}
