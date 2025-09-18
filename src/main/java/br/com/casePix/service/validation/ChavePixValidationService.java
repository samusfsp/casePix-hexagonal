package br.com.casePix.service.validation;

import br.com.casePix.domain.Cliente;
import br.com.casePix.exception.LimiteChavesExcedidoException;

/**
 * Serviço responsável por validar regras de negócio relacionadas a chaves PIX.
 * Criado para evitar dependência circular entre serviços.
 */
public interface ChavePixValidationService {
    
    /**
     * Valida se o cliente pode criar uma nova chave PIX de acordo com seu tipo (PF/PJ).
     * @param cliente O cliente para o qual se deseja validar o limite de chaves
     * @throws LimiteChavesExcedidoException se o limite de chaves para o tipo de cliente for excedido
     * @throws IllegalArgumentException se o cliente for nulo ou inválido
     */
    void validarLimiteChavesPix(Cliente cliente) throws LimiteChavesExcedidoException, IllegalArgumentException;
}
