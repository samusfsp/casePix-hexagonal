package br.com.casePix.validation;

import br.com.casePix.domain.enums.TipoChaveEnum;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = TipoChaveValida.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface TipoChaveValida {
    String message() default "Tipo de chave inválido. Os tipos aceitos são: CELULAR, EMAIL, CPF, CNPJ, ALEATORIA";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<TipoChaveValida, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null) {
                return false;
            }
            return TipoChaveEnum.contains(value);
        }
    }
}
