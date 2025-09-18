package br.com.casePix.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RequiredForUpdateValidator implements ConstraintValidator<RequiredForUpdate, Object> {

    private boolean onlyForUpdate;

    @Override
    public void initialize(RequiredForUpdate constraintAnnotation) {
        this.onlyForUpdate = constraintAnnotation.onlyForUpdate();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        // Se o valor não for nulo, a validação passa
        if (value != null) {
            return true;
        }
        
        // Se o valor for nulo e a validação for apenas para atualização, a validação falha
        // Se o valor for nulo e a validação NÃO for apenas para atualização, a validação passa
        return !onlyForUpdate;
    }
}
