package br.com.casePix.validation;

import br.com.caelum.stella.validation.CPFValidator;
import br.com.caelum.stella.validation.InvalidStateException;
import br.com.casePix.adapters.in.request.ChavePixRequest;
import br.com.casePix.domain.enums.TipoChaveEnum;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.constraints.br.CNPJ;
import org.springframework.util.StringUtils;

import java.util.regex.Pattern;

public class ValorChaveValidator implements ConstraintValidator<ValorChaveValido, ChavePixRequest> {
    
    @Override
    public void initialize(ValorChaveValido constraintAnnotation) {
        // Inicialização, se necessário
    }

    // Padrão para celular: +[código país (1-2 dígitos)][DDD (2-3 dígitos)][número (9 dígitos)]
    private static final Pattern CELULAR_PATTERN = Pattern.compile("^\\+\\d{1,2}\\d{2,3}\\d{9}$");
    // Padrão para e-mail (mais restritivo)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    // Padrão para chave aleatória (36 caracteres alfanuméricos)
    private static final Pattern CHAVE_ALEATORIA_PATTERN = Pattern.compile("^[a-zA-Z0-9]{36}$");
    // Padrão para CPF (apenas dígitos, 11 caracteres)
    private static final Pattern CPF_PATTERN = Pattern.compile("^\\d{11}$");
    // Padrão para CNPJ (com ou sem formatação)
    private static final Pattern CNPJ_PATTERN = Pattern.compile("^(\\d{2}\\.?\\d{3}\\.?\\d{3}/?\\d{4}-?\\d{2})$|^(\\d{14})$");
    
    private final CPFValidator cpfValidator = new CPFValidator();
    
    @Override
    public boolean isValid(ChavePixRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getTipoChave() == null || request.getValorChave() == null) {
            return true; // Deixar as outras validações (@NotNull, @NotBlank) tratarem isso
        }
        
        // Se for uma chave criada junto com o cliente, não precisa validar o clienteId
        if (request.isCriadaComCliente()) {
            // Remove a validação do clienteId para o contexto atual
            context.disableDefaultConstraintViolation();
            
            // Valida apenas os outros campos
            if (request.getTipoChave() == null || request.getValorChave() == null) {
                return false;
            }
        } else {
            // Se não for uma chave criada junto com o cliente, o clienteId é obrigatório
            if (request.getClienteId() == null) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("ID do cliente é obrigatório")
                       .addPropertyNode("clienteId")
                       .addConstraintViolation();
                return false;
            }
        }
        
        try {
            // Normalizando o tipo de chave para o formato do enum
            String tipoChaveStr = request.getTipoChave().toUpperCase();
            TipoChaveEnum tipoChave;
            try {
                tipoChave = TipoChaveEnum.valueOf(tipoChaveStr);
            } catch (IllegalArgumentException e) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("Tipo de chave inválido. Valores aceitos: " + 
                        String.join(", ", java.util.Arrays.stream(TipoChaveEnum.values())
                                .map(Enum::name)
                                .map(String::toLowerCase)
                                .toArray(String[]::new)))
                       .addPropertyNode("tipoChave")
                       .addConstraintViolation();
                return false;
            }
            
            String valor = request.getValorChave();
            context.disableDefaultConstraintViolation();
            
            switch (tipoChave) {
                case CPF:
                    if (!validarCPF(valor)) {
                        context.buildConstraintViolationWithTemplate("CPF inválido")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    return true;
                    
                case CNPJ:
                    // Primeiro verifica se o formato está correto (com ou sem formatação)
                    if (!CNPJ_PATTERN.matcher(valor).matches()) {
                        context.disableDefaultConstraintViolation();
                        context.buildConstraintViolationWithTemplate("CNPJ inválido. Use o formato 00.000.000/0000-00 ou 00000000000000")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    
                    // Remove formatação para validar os dígitos
                    String cnpjApenasDigitos = valor.replaceAll("\\D", "");
                    
                    if (!validarCnpj(cnpjApenasDigitos)) {
                        context.disableDefaultConstraintViolation();
                        context.buildConstraintViolationWithTemplate("CNPJ inválido.")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    return true;
                    
                case EMAIL:
                    if (!validarEmail(valor)) {
                        context.buildConstraintViolationWithTemplate("E-mail inválido")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    return true;
                    
                case CELULAR:
                    if (!validarCelular(valor)) {
                        context.buildConstraintViolationWithTemplate("Número de celular inválido. Use o formato: +5511999999999")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    return true;
                    
                case ALEATORIA:
                    if (!validarChaveAleatoria(valor)) {
                        context.buildConstraintViolationWithTemplate("Chave aleatória inválida. Deve ter 36 caracteres alfanuméricos")
                               .addPropertyNode("valorChave")
                               .addConstraintViolation();
                        return false;
                    }
                    return true;
                    
                default:
                    context.buildConstraintViolationWithTemplate("Tipo de chave inválido")
                           .addPropertyNode("tipoChave")
                           .addConstraintViolation();
                    return false;
            }
        } catch (IllegalArgumentException e) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Tipo de chave inválido")
                   .addPropertyNode("tipoChave")
                   .addConstraintViolation();
            return false;
        }
    }
    
    private boolean validarCPF(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return false;
        }
        
        // Remove caracteres não numéricos
        cpf = cpf.replaceAll("\\D", "");
        
        // Verifica se tem 11 dígitos
        if (cpf.length() != 11) {
            return false;
        }
        
        // Verifica se todos os dígitos são iguais (inválido)
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        try {
            // Tenta validar usando a biblioteca Stella
            cpfValidator.assertValid(cpf);
            return true;
        } catch (InvalidStateException e) {
            // Se a validação da biblioteca falhar, tenta o algoritmo manual
            return validarCPFManual(cpf);
        }
    }
    
    private boolean validarCPFManual(String cpf) {
        // Verifica se tem 11 dígitos
        if (cpf.length() != 11) {
            return false;
        }
        
        // Verifica se todos os dígitos são iguais (inválido)
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        // Cálculo do primeiro dígito verificador
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            int num = cpf.charAt(i) - '0';
            soma += num * (10 - i);
        }
        int digito1 = 11 - (soma % 11);
        if (digito1 > 9) digito1 = 0;
        
        // Cálculo do segundo dígito verificador
        soma = 0;
        for (int i = 0; i < 10; i++) {
            int num = cpf.charAt(i) - '0';
            soma += num * (11 - i);
        }
        int digito2 = 11 - (soma % 11);
        if (digito2 > 9) digito2 = 0;
        
        // Verifica se os dígitos calculados conferem com os informados
        return (cpf.charAt(9) - '0' == digito1) && 
               (cpf.charAt(10) - '0' == digito2);
    }
    
    private boolean validarCnpj(String cnpj) {
        // Remove formatação (pontos, barra e traço)
        String cnpjApenasDigitos = cnpj.replaceAll("\\D", "");
        
        // Verifica se tem 14 dígitos
        if (cnpjApenasDigitos == null || cnpjApenasDigitos.length() != 14) {
            return false;
        }
        
        // Verifica se todos os dígitos são iguais (inválido)
        if (cnpjApenasDigitos.matches("(\\d)\\1{13}")) {
            return false;
        }
        
        // Cálculo do primeiro dígito verificador
        int soma = 0;
        int peso = 2;
        for (int i = 11; i >= 0; i--) {
            int num = cnpjApenasDigitos.charAt(i) - '0';
            soma += num * peso;
            peso = (peso == 9) ? 2 : peso + 1;
        }
        int digito1 = 11 - (soma % 11);
        if (digito1 > 9) digito1 = 0;
        
        // Cálculo do segundo dígito verificador
        soma = 0;
        peso = 2;
        for (int i = 12; i >= 0; i--) {
            int num = cnpjApenasDigitos.charAt(i) - '0';
            soma += num * peso;
            peso = (peso == 9) ? 2 : peso + 1;
        }
        int digito2 = 11 - (soma % 11);
        if (digito2 > 9) digito2 = 0;
        
        // Verifica se os dígitos calculados conferem com os informados
        return (cnpjApenasDigitos.charAt(12) - '0' == digito1) && 
               (cnpjApenasDigitos.charAt(13) - '0' == digito2);
    }
    
    private boolean validarEmail(String email) {
        if (email == null || email.length() > 77) {
            return false;
        }
        
        // Verifica se tem exatamente um @
        int atIndex = email.indexOf('@');
        if (atIndex == -1 || atIndex != email.lastIndexOf('@')) {
            return false;
        }
        
        // Verifica se há texto antes e depois do @
        if (atIndex == 0 || atIndex == email.length() - 1) {
            return false;
        }
        
        // Verifica o formato geral do e-mail
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    private boolean validarCelular(String celular) {
        if (celular == null || !celular.startsWith("+")) {
            return false;
        }
        
        // Remove o + para validar apenas os números
        String numeros = celular.substring(1);
        
        // Verifica se todos os caracteres são dígitos
        if (!numeros.matches("^\\d+$")) {
            return false;
        }
        
        // Verifica o formato: +[código país (1-2 dígitos)][DDD (2-3 dígitos)][número (9 dígitos)]
        return CELULAR_PATTERN.matcher(celular).matches();
    }
    
    private boolean validarChaveAleatoria(String chave) {
        return chave != null && CHAVE_ALEATORIA_PATTERN.matcher(chave).matches();
    }
}
