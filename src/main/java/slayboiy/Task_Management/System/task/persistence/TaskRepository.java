package slayboiy.Task_Management.System.task.persistence;

import slayboiy.Task_Management.System.task.TaskStatus;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import slayboiy.Task_Management.System.task.TaskPriority;

public interface TaskRepository extends JpaRepository<TaskEntity,Long> {

    @Query("""
        SELECT r.id from TaskEntity r
        WHERE r.assignedUserId = :assignedUserId AND r.status = :status
        """)
    List<Long> getActiveUserTasks(
            @Param("assignedUserId") Long  assignedUserId,
            @Param("status") TaskStatus status);

    @Query("""
        SELECT r from TaskEntity r
        WHERE (cast(:title as string) IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', cast(:title as string), '%'))) AND 
        (:assignedUserId IS NULL OR r.assignedUserId = :assignedUserId) AND 
        (:creatorId IS NULL OR r.creatorId = :creatorId) AND
        (:status IS NULL OR r.status = :status) AND 
        (:priority IS NULL OR r.priority = :priority) 
          AND (cast(:from as LocalDateTime) IS NULL OR r.deadlineDate >= :from)
          AND (cast(:to as LocalDateTime) IS NULL OR r.deadlineDate < :to)
          AND (:completed IS NULL
               OR (:completed = true AND r.status = 'DONE')
               OR (:completed = false AND r.status IN ('CREATED', 'IN_PROGRESS')))
        """)
    Page<TaskEntity> searchAllByFilter(
            @Param("title") String title,
            @Param("assignedUserId") Long assignedUserId,
            @Param("creatorId") Long creatorId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("completed") Boolean completed,
            Pageable pageable
    );

    @Query("""
        SELECT task
        FROM TaskEntity task
        WHERE task.assignedUserId = :userId
          AND task.deadlineDate >= :from
          AND task.deadlineDate < :to
        ORDER BY task.deadlineDate ASC
        """)
    List<TaskEntity> findUserDeadlines(
            @Param("userId") Long userId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
    SELECT COUNT(task)
    FROM TaskEntity task
    WHERE task.createDateTime >= :from
      AND task.createDateTime < :to
    """)
    long countCreatedInPeriod(
            LocalDateTime from,
            LocalDateTime to

    );

    @Query("""
        SELECT task.assignedUserId AS userId,
               COUNT(task.id) AS completed,
               SUM(CASE
                       WHEN task.deadlineDate IS NOT NULL
                            AND task.doneDateTime <= task.deadlineDate THEN 1
                       ELSE 0
                   END) AS completedOnTime,
               SUM(CASE
                       WHEN task.deadlineDate IS NOT NULL
                            AND task.doneDateTime > task.deadlineDate THEN 1
                       ELSE 0
                   END) AS completedLate
        FROM TaskEntity task
        WHERE task.assignedUserId IS NOT NULL
          AND task.doneDateTime >= :from
          AND task.doneDateTime < :to
        GROUP BY task.assignedUserId
        """)
    List<UserTaskPerformanceProjection> findUserPerformanceForPeriod(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

}
