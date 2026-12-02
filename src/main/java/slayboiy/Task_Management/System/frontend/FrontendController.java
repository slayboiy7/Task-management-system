package slayboiy.Task_Management.System.frontend;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FrontendController {

    @GetMapping({"/", "/login", "/register", "/calendar", "/admin", "/category/{categoryKey}"})
    public String index() {
        return "forward:/index.html";
    }
}
