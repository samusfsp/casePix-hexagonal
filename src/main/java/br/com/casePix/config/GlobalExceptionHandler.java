package br.com.casePix.config;

import br.com.casePix.exception.ApiError;
import br.com.casePix.exception.BusinessException;
import br.com.casePix.exception.LimiteChavesExcedidoException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.toList());
        
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Erro de validação",
            "Um ou mais campos estão inválidos. Faça o preenchimento correto e tente novamente.",
            request.getRequestURI(),
            errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Violação de restrição",
            ex.getMessage(),
            request.getRequestURI(),
            List.of(ex.getMessage())
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(BusinessException ex, HttpServletRequest request) {
        return buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            "Erro de negócio",
            ex.getMessage(),
            request.getRequestURI(),
            ex.getErrors()
        );
    }
    
    @ExceptionHandler(LimiteChavesExcedidoException.class)
    public ResponseEntity<ApiError> handleLimiteChavesExcedidoException(LimiteChavesExcedidoException ex, HttpServletRequest request) {
        return buildErrorResponse(
            HttpStatus.UNPROCESSABLE_ENTITY,
            "Limite de chaves excedido",
            ex.getMessage(),
            request.getRequestURI(),
            List.of(ex.getMessage())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAllExceptions(Exception ex, WebRequest request) {
        log.error("Erro não tratado: ", ex);
        
        return buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Erro interno do servidor",
            "Ocorreu um erro inesperado. Por favor, tente novamente mais tarde.",
            request.getContextPath(),
            List.of(ex.getMessage())
        );
    }

    private ResponseEntity<ApiError> buildErrorResponse(
            HttpStatus status,
            String error,
            String message,
            String path,
            List<String> errors) {
        
        ApiError apiError = ApiError.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(error)
                .message(message)
                .path(path)
                .errors(errors)
                .build();
        
        return new ResponseEntity<>(apiError, status);
    }
}
