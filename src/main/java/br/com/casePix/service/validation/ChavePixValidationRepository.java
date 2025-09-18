package br.com.casePix.service.validation;

import java.util.List;
import java.util.UUID;

/**
 * Interface para o repositório de validação de chaves PIX.
 * Criada para evitar dependência circular entre serviços.
 */
public interface ChavePixValidationRepository {
    
    /**
     * Busca todas as chaves PIX ativas de um cliente.
     * @param clienteId ID do cliente
     * @return Lista de chaves PIX ativas do cliente
     */
    List<?> findAtivasByClienteId(UUID clienteId);
}
