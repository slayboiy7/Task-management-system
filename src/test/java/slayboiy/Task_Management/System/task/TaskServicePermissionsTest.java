package slayboiy.Task_Management.System.task;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.springframework.security.access.AccessDeniedException;
import slayboiy.Task_Management.System.task.dto.UpdateTaskRequest;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class TaskServicePermissionsTest {
    private final TaskRepository repository = mock(TaskRepository.class);
    private final TaskMapper mapper = new TaskMapper();
    private final TaskService service = new TaskService(repository, mapper);

    static Stream<Arguments> permissions() {
        return Stream.of(
                Arguments.of(Role.EMPLOYEE, 5L, 5L, true),
                Arguments.of(Role.EMPLOYEE, 5L, 9L, false),
                Arguments.of(Role.EMPLOYEE, 5L, null, false),
                Arguments.of(Role.EMPLOYEE, 9L, 5L, false),
                Arguments.of(Role.EMPLOYEE, 9L, 9L, false),
                Arguments.of(Role.EMPLOYEE, null, 5L, false),
                Arguments.of(Role.MANAGER, 9L, 9L, true),
                Arguments.of(Role.ADMIN, 9L, 9L, true),
                Arguments.of(Role.MANAGER, 9L, null, true),
                Arguments.of(Role.ADMIN, 9L, null, true)
        );
    }

    @ParameterizedTest
    @MethodSource("permissions")
    void updateRequiresEmployeeToBeCreatorAndCurrentAssignee(
            Role role, Long creatorId, Long assignedUserId, boolean allowed
    ) {
        TaskEntity entity = task(creatorId, assignedUserId);
        UserEntity user = user(role);
        UpdateTaskRequest update = updateRequest(entity, assignedUserId, "Changed title");

        if (allowed) {
            when(repository.save(entity)).thenReturn(entity);
            assertEquals("Changed title", service.updateTask(10L, update, user).title());
            verify(repository).save(entity);
        } else {
            assertThrows(AccessDeniedException.class, () -> service.updateTask(10L, update, user));
            assertEquals("Original title", entity.getTitle());
            assertEquals(assignedUserId, entity.getAssignedUserId());
        }
        verify(repository).findById(10L);
        verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @MethodSource("permissions")
    void deleteRequiresEmployeeToBeCreatorAndCurrentAssignee(
            Role role, Long creatorId, Long assignedUserId, boolean allowed
    ) {
        task(creatorId, assignedUserId);
        UserEntity user = user(role);

        if (allowed) {
            service.deleteTask(10L, user);
            verify(repository).deleteById(10L);
        } else {
            assertThrows(AccessDeniedException.class, () -> service.deleteTask(10L, user));
        }
        verify(repository).findById(10L);
        verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @EnumSource(TaskStatus.class)
    void reassignedCreatorIsDeniedBeforeUpdateStatusValidation(TaskStatus status) {
        TaskEntity entity = task(5L, 9L);
        entity.setStatus(status);
        assertThrows(AccessDeniedException.class,
                () -> service.updateTask(10L, updateRequest(entity, 9L, "Changed title"), user(Role.EMPLOYEE)));
        verify(repository).findById(10L);
        verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @CsvSource(value = {"9", "NULL"}, nullValues = "NULL")
    void reassignedCreatorStillCannotViewTask(Long assignee) {
        task(5L, assignee);
        assertThrows(AccessDeniedException.class,
                () -> service.getTaskById(user(Role.EMPLOYEE), 10L));
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"MANAGER", "ADMIN"})
    void managerAndAdminCanReassignTask(Role role) {
        TaskEntity entity = task(5L, 5L);
        when(repository.save(entity)).thenReturn(entity);

        service.updateTask(10L, updateRequest(entity, 9L, "Changed title"), user(role));

        assertEquals(9L, entity.getAssignedUserId());
        verify(repository).save(entity);
    }

    @ParameterizedTest
    @CsvSource(value = {"9", "NULL"}, nullValues = "NULL")
    void employeeCannotReassignOrUnassignOwnTask(Long newAssigneeId) {
        TaskEntity entity = task(5L, 5L);

        assertThrows(AccessDeniedException.class,
                () -> service.updateTask(
                        10L,
                        updateRequest(entity, newAssigneeId, "Changed title"),
                        user(Role.EMPLOYEE)
                ));

        assertEquals(5L, entity.getAssignedUserId());
        verify(repository).findById(10L);
        verifyNoMoreInteractions(repository);
    }

    private TaskEntity task(Long creatorId, Long assignedUserId) {
        TaskEntity entity = new TaskEntity();
        entity.setId(10L);
        entity.setTitle("Original title");
        entity.setCreatorId(creatorId);
        entity.setAssignedUserId(assignedUserId);
        entity.setStatus(TaskStatus.CREATED);
        when(repository.findById(10L)).thenReturn(Optional.of(entity));
        return entity;
    }

    private UserEntity user(Role role) {
        UserEntity user = new UserEntity();
        user.setId(5L);
        user.setRole(role);
        return user;
    }

    private UpdateTaskRequest updateRequest(
            TaskEntity task,
            Long assignedUserId,
            String title
    ) {
        return new UpdateTaskRequest(
                title,
                task.getDescription(),
                assignedUserId,
                task.getDeadlineDate(),
                task.getPriority()
        );
    }
}
