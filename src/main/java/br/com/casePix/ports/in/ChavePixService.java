package br.com.casePix.ports.in;

import br.com.casePix.domain.ChavePix;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChavePixService {
    ChavePix save(ChavePix chavePix);
    Optional<ChavePix> findById(UUID id);
    Optional<ChavePix> findByValorChave(String valorChave);
    List<ChavePix> findByClienteId(UUID clienteId);
    List<ChavePix> findByClienteIdAndAtivaTrue(UUID clienteId);
    void deleteById(UUID id);
    boolean existsByValorChave(String valorChave);
    ChavePix criar(ChavePix chavePix);
}
