package slayboiy.Task_Management.System.tests;

import slayboiy.Task_Management.System.task.TaskStatus;

import org.junit.jupiter.api.Assertions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import slayboiy.Task_Management.System.security.JwtService;
import slayboiy.Task_Management.System.task.persistence.TaskEntity;
import slayboiy.Task_Management.System.task.persistence.TaskRepository;
import slayboiy.Task_Management.System.user.Role;
import slayboiy.Task_Management.System.user.UserEntity;
import slayboiy.Task_Management.System.user.UserRepository;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskApiTest {
    @Autowired private MockMvc mvc;
    @Autowired private TaskRepository tasks;
    @Autowired private UserRepository users;
    @Autowired private JwtService jwt;

    private UserEntity employee;
    private String auth;

    @BeforeEach
    void setUp() {
        employee = newEmployee();
        auth = "Bearer " + jwt.generateToken(employee);
    }

    @Test
    void createsTaskAndAssignsItToAuthenticatedEmployee() throws Exception {
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks").header("Authorization", auth)
                        .contentType("application/json").content(payload("New task")))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.jsonPath("$.creatorId").value(employee.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.assignedUserId").value(employee.getId()))
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("CREATED"));
    }

    @Test
    void updatesAndDeletesOwnTask() throws Exception {
        long id = task(TaskStatus.CREATED, LocalDate.now()).getId();
        mvc.perform(MockMvcRequestBuilders.put("/api/tasks/{id}", id).header("Authorization", auth)
                        .contentType("application/json").content(payload("Updated")))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Updated"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.creatorId").value(employee.getId()));
        mvc.perform(MockMvcRequestBuilders.delete("/api/tasks/{id}", id).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isOk());
        mvc.perform(MockMvcRequestBuilders.get("/api/tasks/{id}", id).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void completesAndReopensTask() throws Exception {
        TaskEntity task = task(TaskStatus.IN_PROGRESS, LocalDate.now());
        long id = task.getId();
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks/{id}/complete", id).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("DONE"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.doneDateTime").isNotEmpty());
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks/{id}/reopen", id).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.status").value("IN_PROGRESS"));
        Assertions.assertNull(tasks.findById(id).orElseThrow().getDoneDateTime());
    }

    @Test
    void rejectsInvalidReopenRequests() throws Exception {
        long ownId = task(TaskStatus.CREATED, LocalDate.now()).getId();
        long doneId = task(TaskStatus.DONE, LocalDate.now()).getId();
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks/{id}/reopen", ownId).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks/{id}/reopen", doneId)
                        .header("Authorization", "Bearer " + jwt.generateToken(newEmployee())))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
        mvc.perform(MockMvcRequestBuilders.post("/api/tasks/{id}/reopen", -1).header("Authorization", auth))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"day", "week", "month"})
    void filtersByInclusiveDeadlineRangeAndCompletion(String period) throws Exception {
        LocalDate today = LocalDate.now();
        LocalDate from = switch (period) {
            case "week" -> today.with(java.time.DayOfWeek.MONDAY);
            case "month" -> today.withDayOfMonth(1);
            default -> today;
        };
        LocalDate to = switch (period) {
            case "week" -> from.plusDays(6);
            case "month" -> from.plusMonths(1).minusDays(1);
            default -> from;
        };
        task(TaskStatus.CREATED, from);
        task(TaskStatus.IN_PROGRESS, to);
        task(TaskStatus.DONE, to);
        task(TaskStatus.DONE, from.minusDays(1));
        task(TaskStatus.CREATED, to.plusDays(1));

        assertFilter(from, to, "true", 1);
        assertFilter(from, to, "false", 2);
    }

    @Test
    void rejectsReversedDateRange() throws Exception {
        LocalDate today = LocalDate.now();
        mvc.perform(MockMvcRequestBuilders.get("/api/tasks").header("Authorization", auth)
                        .param("from", today.plusDays(1).toString()).param("to", today.toString()))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    private void assertFilter(LocalDate from, LocalDate to, String completed, int count) throws Exception {
        mvc.perform(MockMvcRequestBuilders.get("/api/tasks").header("Authorization", auth)
                        .param("from", from.toString()).param("to", to.toString())
                        .param("completed", completed))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.content.length()").value(count));
    }

    private UserEntity newEmployee() {
        String email = UUID.randomUUID().toString().substring(0, 18) + "@test.local";
        return users.save(new UserEntity(email, "unused", Role.EMPLOYEE, "Test", "Employee"));
    }

    private TaskEntity task(TaskStatus status, LocalDate deadline) {
        TaskEntity task = new TaskEntity();
        task.setTitle("Filter fixture");
        task.setCreatorId(employee.getId());
        task.setAssignedUserId(employee.getId());
        task.setStatus(status);
        task.setDeadlineDate(deadline.atTime(23, 59));
        return tasks.save(task);
    }

    private String payload(String title) {
        return """
                {"title":"%s","assignedUserId":%d,"deadlineDate":"%s","priority":"Medium"}
                """.formatted(title, employee.getId(), LocalDate.now().plusDays(2).atStartOfDay());
    }
}
