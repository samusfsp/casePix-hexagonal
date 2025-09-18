package br.com.casePix.ports.in;

import br.com.casePix.domain.Cliente;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.casePix.domain.ChavePix;

public interface ClienteService {
    Cliente save(Cliente cliente);
    Cliente saveWithChavePix(Cliente cliente, ChavePix chavePix);
    Optional<Cliente> findById(UUID id);
    Optional<Cliente> findByDocumento(String documento);
    List<Cliente> findAll();
    void deleteById(UUID id);
}
