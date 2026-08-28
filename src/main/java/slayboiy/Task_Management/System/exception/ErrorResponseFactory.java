package slayboiy.Task_Management.System.exception;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ErrorResponseFactory {

    public ErrorResponseDto unauthorized() {
        return new ErrorResponseDto(
                "Unauthorized",
                "Authentication is required",
                LocalDateTime.now()
        );
    }

    public ErrorResponseDto forbidden() {
        return new ErrorResponseDto(
                "Forbidden",
                "You do not have permission to perform this action",
                LocalDateTime.now()
        );
    }
}
