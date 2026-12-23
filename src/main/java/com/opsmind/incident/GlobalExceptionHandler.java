package com.opsmind.incident;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = IncidentController.class)
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Invalid incident request");
        List<Map<String, String>> errors = exception.getBindingResult()
                .getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(),
                        "message", "Invalid or missing value"))
                .toList();
        problem.setProperty("errors", errors);
        return problem;
    }
}
