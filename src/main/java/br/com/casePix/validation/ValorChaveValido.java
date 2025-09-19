package br.com.casePix.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Valida se o valor da chave PIX é válido de acordo com o tipo informado.
 */
@Documented
@Constraint(validatedBy = ValorChaveValidator.class)
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValorChaveValido {
    String message() default "Valor da chave inválido para o tipo informado";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
