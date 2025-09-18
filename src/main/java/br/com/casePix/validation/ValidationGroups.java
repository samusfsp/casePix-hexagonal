package br.com.casePix.validation;

/**
 * Grupos de validação para serem usados com Bean Validation
 */
public class ValidationGroups {
    
    /**
     * Grupo para validação quando a chave PIX é criada sozinha
     */
    public interface ChavePixSozinha {}
    
    /**
     * Grupo para validação quando a chave PIX é criada junto com o cliente
     */
    public interface ChavePixComCliente {}
}
