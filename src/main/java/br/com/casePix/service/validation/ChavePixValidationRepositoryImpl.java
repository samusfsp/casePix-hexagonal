package br.com.casePix.service.validation;

import br.com.casePix.domain.ChavePix;
import br.com.casePix.ports.out.ChavePixRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ChavePixValidationRepositoryImpl implements ChavePixValidationRepository {

    private final ChavePixRepositoryPort chavePixRepository;

    @Override
    public List<ChavePix> findAtivasByClienteId(UUID clienteId) {
        log.debug("Buscando chaves PIX ativas para o cliente: {}", clienteId);
        return chavePixRepository.findByClienteIdAndAtivaTrue(clienteId);
    }
}
