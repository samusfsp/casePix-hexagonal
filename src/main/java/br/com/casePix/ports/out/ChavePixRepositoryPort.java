// Arquivo: src/main/java/br/com/casePix/ports/out/ChavePixRepositoryPort.java
package br.com.casePix.ports.out;

import br.com.casePix.domain.ChavePix;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChavePixRepositoryPort {
    ChavePix save(ChavePix chavePix);
    Optional<ChavePix> findById(UUID id);
    Optional<ChavePix> findByValorChave(String valorChave);
    List<ChavePix> findByClienteId(UUID clienteId);
    List<ChavePix> findByClienteIdAndAtivaTrue(UUID clienteId);
    long countByClienteIdAndAtivaTrue(UUID clienteId);
    void deleteById(UUID id);
    boolean existsByValorChave(String valorChave);
}