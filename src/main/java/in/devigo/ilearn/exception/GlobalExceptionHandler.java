package in.devigo.ilearn.exception;

import in.devigo.ilearn.dto.FieldViolation;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFound.class)
    public ProblemDetail handleResourceNotFound(
            ResourceNotFound ex
    ){
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );

        problem.setTitle("Resource not found!");
        problem.setProperty("errorCode", "RESOURCE_NOT_FOUND");

        return problem;
    }

    @ExceptionHandler(DuplicateResourceFound.class)
    public ProblemDetail handleDuplicateResource(
            DuplicateResourceFound ex
    ){
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );

        problem.setTitle("Resource conflict");
        problem.setProperty(
                "errorCode",
                "DUPLICATE_RESOURCE"
        );
        return problem;
    }

    @ExceptionHandler(InvalidRequest.class)
    public ProblemDetail handleInvalidRequest(
            InvalidRequest ex
    ){
        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );

        problem.setTitle("Invalid Request");
        problem.setProperty(
                "errorCode",
                "INVALID_REQUEST"
        );
        return problem;
    }

    //to validate the requests
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        var errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldViolation(
                        error.getField(),
                        error.getDefaultMessage()
                ))
                .toList();

        var problem = ProblemDetail.forStatusAndDetail(
                status,
                "One or more field failed validation"
        );

        problem.setTitle("Validation Failed");
        problem.setProperty(
                "errorCode", "VALIDATION_FAILED"
        );
        problem.setProperty("errors", errors);

        return handleExceptionInternal(ex, problem, headers, status, request);

    }

    //to handle unexpected errors
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(
            Exception ex
    ){
        log.error("Unexpected application error", ex);

        var problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occured"
        );

        problem.setTitle("Internal Server Error");
        problem.setProperty(
                "errorCode",
                "INTERNAL_SERVER_ERROR"
        );

        return problem;
    }
}
