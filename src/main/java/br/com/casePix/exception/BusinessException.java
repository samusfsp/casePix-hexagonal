package br.com.casePix.exception;

import lombok.Getter;

import java.util.Collections;
import java.util.List;

@Getter
public class BusinessException extends RuntimeException {
    
    private final List<String> errors;
    
    public BusinessException(String message) {
        super(message);
        this.errors = Collections.singletonList(message);
    }
    
    public BusinessException(List<String> errors) {
        super(String.join(", ", errors));
        this.errors = errors;
    }
}
