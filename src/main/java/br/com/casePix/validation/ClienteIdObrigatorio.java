package br.com.casePix.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ClienteIdObrigatorioValidator.class)
@Documented
public @interface ClienteIdObrigatorio {
    String message() default "ID do cliente é obrigatório";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    
    /**
     * Se true, o campo é obrigatório apenas quando a chave PIX é criada sozinha.
     * Se false, o campo é obrigatório apenas quando a chave PIX é criada com o cliente.
     */
    boolean apenasParaChaveSozinha() default true;
}
