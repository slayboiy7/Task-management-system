package slayboiy.Task_Management.System.tests;

import slayboiy.Task_Management.System.task.TaskStatus;

import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.springframework.security.access.AccessDeniedException;
import slayboiy.Task_Management.System.task.persistence.TaskEntity;
import slayboiy.Task_Management.System.task.service.TaskMapper;
import slayboiy.Task_Management.System.task.persistence.TaskRepository;
import slayboiy.Task_Management.System.task.api.dto.UpdateTaskRequest;
import slayboiy.Task_Management.System.task.service.TaskService;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class TaskServicePermissionsTest {
    private final TaskRepository repository = Mockito.mock(TaskRepository.class);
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
            Mockito.when(repository.save(entity)).thenReturn(entity);
            Assertions.assertEquals("Changed title", service.updateTask(10L, update, user).title());
            Mockito.verify(repository).save(entity);
        } else {
            Assertions.assertThrows(AccessDeniedException.class, () -> service.updateTask(10L, update, user));
            Assertions.assertEquals("Original title", entity.getTitle());
            Assertions.assertEquals(assignedUserId, entity.getAssignedUserId());
        }
        Mockito.verify(repository).findById(10L);
        Mockito.verifyNoMoreInteractions(repository);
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
            Mockito.verify(repository).deleteById(10L);
        } else {
            Assertions.assertThrows(AccessDeniedException.class, () -> service.deleteTask(10L, user));
        }
        Mockito.verify(repository).findById(10L);
        Mockito.verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @EnumSource(TaskStatus.class)
    void reassignedCreatorIsDeniedBeforeUpdateStatusValidation(TaskStatus status) {
        TaskEntity entity = task(5L, 9L);
        entity.setStatus(status);
        Assertions.assertThrows(AccessDeniedException.class,
                () -> service.updateTask(10L, updateRequest(entity, 9L, "Changed title"), user(Role.EMPLOYEE)));
        Mockito.verify(repository).findById(10L);
        Mockito.verifyNoMoreInteractions(repository);
    }

    @ParameterizedTest
    @CsvSource(value = {"9", "NULL"}, nullValues = "NULL")
    void reassignedCreatorStillCannotViewTask(Long assignee) {
        task(5L, assignee);
        Assertions.assertThrows(AccessDeniedException.class,
                () -> service.getTaskById(user(Role.EMPLOYEE), 10L));
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"MANAGER", "ADMIN"})
    void managerAndAdminCanReassignTask(Role role) {
        TaskEntity entity = task(5L, 5L);
        Mockito.when(repository.save(entity)).thenReturn(entity);

        service.updateTask(10L, updateRequest(entity, 9L, "Changed title"), user(role));

        Assertions.assertEquals(9L, entity.getAssignedUserId());
        Mockito.verify(repository).save(entity);
    }

    @ParameterizedTest
    @CsvSource(value = {"9", "NULL"}, nullValues = "NULL")
    void employeeCannotReassignOrUnassignOwnTask(Long newAssigneeId) {
        TaskEntity entity = task(5L, 5L);

        Assertions.assertThrows(AccessDeniedException.class,
                () -> service.updateTask(
                        10L,
                        updateRequest(entity, newAssigneeId, "Changed title"),
                        user(Role.EMPLOYEE)
                ));

        Assertions.assertEquals(5L, entity.getAssignedUserId());
        Mockito.verify(repository).findById(10L);
        Mockito.verifyNoMoreInteractions(repository);
    }

    private TaskEntity task(Long creatorId, Long assignedUserId) {
        TaskEntity entity = new TaskEntity();
        entity.setId(10L);
        entity.setTitle("Original title");
        entity.setCreatorId(creatorId);
        entity.setAssignedUserId(assignedUserId);
        entity.setStatus(TaskStatus.CREATED);
        Mockito.when(repository.findById(10L)).thenReturn(Optional.of(entity));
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
