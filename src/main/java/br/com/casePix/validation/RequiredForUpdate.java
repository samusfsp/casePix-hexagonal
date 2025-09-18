package br.com.casePix.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = RequiredForUpdateValidator.class)
@Documented
public @interface RequiredForUpdate {
    String message() default "Campo obrigatório para atualização";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Se true, o campo é obrigatório apenas quando o ID existe (atualização).
     * Se false, o campo é obrigatório apenas quando o ID não existe (criação).
     */
    boolean onlyForUpdate() default true;
}
