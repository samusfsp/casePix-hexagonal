package br.com.casePix.ports.in;

import br.com.casePix.domain.ChavePix;

public interface CriarChavePixUseCase {
    
    /**
     * Cria uma nova chave PIX para um cliente existente.
     * @param chavePix Chave PIX a ser criada
     * @return Chave PIX criada
     */
    ChavePix criar(ChavePix chavePix);
}
