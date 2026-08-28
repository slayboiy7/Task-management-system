package slayboiy.Task_Management.System.task;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;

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
""")
    Page<TaskEntity> searchAllByFilter(
            @Param("title") String title,
            @Param("assignedUserId") Long assignedUserId,
            @Param("creatorId") Long creatorId,
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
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

}
