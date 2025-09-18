package br.com.casePix.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ClienteIdObrigatorioValidator implements ConstraintValidator<ClienteIdObrigatorio, Object> {

    private boolean apenasParaChaveSozinha;

    @Override
    public void initialize(ClienteIdObrigatorio constraintAnnotation) {
        this.apenasParaChaveSozinha = constraintAnnotation.apenasParaChaveSozinha();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        // Se o valor não for nulo, a validação passa
        if (value != null) {
            return true;
        }
        
        // Se o valor for nulo e a validação for apenas para chave sozinha, a validação falha
        // Se o valor for nulo e a validação NÃO for apenas para chave sozinha, a validação passa
        return !apenasParaChaveSozinha;
    }
}
