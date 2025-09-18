package br.com.casePix.validation;

import br.com.caelum.stella.validation.CNPJValidator;
import br.com.caelum.stella.validation.CPFValidator;
import br.com.casePix.domain.enums.TipoChaveEnum;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import lombok.extern.slf4j.Slf4j;

import java.lang.annotation.*;


@Documented
@Constraint(validatedBy = ValorChaveValida.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValorChaveValida {
    String message() default "Valor da chave inválido para o tipo informado";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
    

    String tipoChave();

    @Slf4j
    class Validator implements ConstraintValidator<ValorChaveValida, String> {
        private String tipoChave;
        
        @Override
        public void initialize(ValorChaveValida constraintAnnotation) {
            this.tipoChave = constraintAnnotation.tipoChave();
        }
        
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || tipoChave == null) {
                return false;
            }
            
            try {
                // Convertendo para maiúsculas para aceitar qualquer combinação de maiúsculas/minúsculas
                String tipoChaveUpper = tipoChave.toUpperCase();
                TipoChaveEnum tipo = TipoChaveEnum.valueOf(tipoChaveUpper);
                
                // Desabilita a mensagem padrão para usar mensagens personalizadas
                context.disableDefaultConstraintViolation();
                
                switch (tipo) {
                    case CELULAR:
                        return validarCelular(value, context);
                    case EMAIL:
                        return validarEmail(value, context);
                    case CPF:
                        return validarCPF(value, context);
                    case CNPJ:
                        return validarCNPJ(value, context);
                    case ALEATORIA:
                        return validarChaveAleatoria(value, context);
                    default:
                        return false;
                }
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        
        private boolean validarCelular(String valor, ConstraintValidatorContext context) {
            // +[código do país][DDD][9 dígitos]
            // Exemplo: +5511999999999
            if (!valor.matches("^\\+[1-9]\\d{1,2}[1-9]\\d{10}$")) {
                context.buildConstraintViolationWithTemplate(
                    "Número de celular inválido. Formato esperado: +[código do país][DDD][9 dígitos]"
                ).addConstraintViolation();
                return false;
            }
            return true;
        }
        
        private boolean validarEmail(String valor, ConstraintValidatorContext context) {
            if (valor.length() > 77) {
                context.buildConstraintViolationWithTemplate(
                    "O e-mail deve ter no máximo 77 caracteres"
                ).addConstraintViolation();
                return false;
            }
            
            if (!valor.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                context.buildConstraintViolationWithTemplate(
                    "Formato de e-mail inválido"
                ).addConstraintViolation();
                return false;
            }
            
            return true;
        }
        
        private final CPFValidator cpfValidator = new CPFValidator();
        private final CNPJValidator cnpjValidator = new CNPJValidator();
        
        private boolean validarCPF(String cpf, ConstraintValidatorContext context) {
            log.info("Validando CPF: {}", cpf);
            
            try {
                cpfValidator.assertValid(cpf);
                return true;
            } catch (Exception e) {
                context.buildConstraintViolationWithTemplate("CPF inválido")
                       .addConstraintViolation();
                return false;
            }
        }
        
        private boolean validarCNPJ(String cnpj, ConstraintValidatorContext context) {
            log.info("Validando CNPJ: {}", cnpj);
            
            try {
                cnpjValidator.assertValid(cnpj);
                return true;
            } catch (Exception e) {
                context.buildConstraintViolationWithTemplate("CNPJ inválido")
                       .addConstraintViolation();
                return false;
            }
        }
        
        private boolean validarChaveAleatoria(String valor, ConstraintValidatorContext context) {
            if (!valor.matches("^[a-zA-Z0-9]{36}$")) {
                context.buildConstraintViolationWithTemplate(
                    "A chave aleatória deve conter exatamente 36 caracteres alfanuméricos"
                ).addConstraintViolation();
                return false;
            }
            return true;
        }
    }
}
