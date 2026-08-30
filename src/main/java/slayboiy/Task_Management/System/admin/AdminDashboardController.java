package slayboiy.Task_Management.System.admin;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import slayboiy.Task_Management.System.admin.dto.AdminDashboardResponse;

import java.time.YearMonth;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    public AdminDashboardController(AdminDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse getDashboard(
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth month
    ) {
        YearMonth selectedMonth = month == null
                ? YearMonth.now(ZoneOffset.UTC)
                : month;
        return dashboardService.getDashboard(selectedMonth);
    }
}
