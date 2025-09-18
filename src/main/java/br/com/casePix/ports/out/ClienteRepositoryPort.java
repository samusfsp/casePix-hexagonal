package br.com.casePix.ports.out;

import br.com.casePix.domain.Cliente;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClienteRepositoryPort {

    Cliente save(Cliente cliente);

    Optional<Cliente> findById(UUID id);

    Optional<Cliente> findByDocumento(String documento);
    
    List<Cliente> findAll();

    void deleteById(UUID id);
}
