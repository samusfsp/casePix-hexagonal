package br.com.casePix.service;

import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.ports.in.ChavePixService;
import br.com.casePix.ports.out.ChavePixRepositoryPort;
import br.com.casePix.ports.out.ClienteRepositoryPort;
import br.com.casePix.service.validation.ChavePixValidationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class ChavePixServiceImpli implements ChavePixService {

    private final ChavePixRepositoryPort chavePixRepository;
    private final ClienteRepositoryPort clienteRepository;

    private final ChavePixValidationService validationService;

    @Override
    @Transactional
    public ChavePix save(ChavePix chavePix) {
        log.info("Salvando chave PIX: {}", chavePix.getValorChave());

        // Configura dados padrão para nova chave
        if (chavePix.getId() == null) {
            chavePix.setId(UUID.randomUUID());
            chavePix.setDataCriacao(LocalDateTime.now());
            chavePix.setAtiva(true);
        }

        chavePix.setDataAtualizacao(LocalDateTime.now());

        return chavePixRepository.save(chavePix);
    }


    @Override
    public Optional<ChavePix> findById(UUID id) {
        log.info("Buscando chave PIX por ID: {}", id);
        return chavePixRepository.findById(id);
    }

    @Override
    public Optional<ChavePix> findByValorChave(String valorChave) {
        log.info("Buscando chave PIX por valor: {}", valorChave);
        return chavePixRepository.findByValorChave(valorChave);
    }

    @Override
    public List<ChavePix> findByClienteId(UUID clienteId) {
        log.info("Buscando chaves PIX do cliente: {}", clienteId);
        return chavePixRepository.findByClienteId(clienteId);
    }

    @Override
    public List<ChavePix> findByClienteIdAndAtivaTrue(UUID clienteId) {
        log.info("Buscando chaves PIX ativas do cliente: {}", clienteId);
        return chavePixRepository.findByClienteIdAndAtivaTrue(clienteId);
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Inativando chave PIX: {}", id);
        chavePixRepository.findById(id).ifPresent(chavePix -> {
            chavePix.setAtiva(false);
            chavePix.setDataInativacao(LocalDateTime.now());
            chavePix.setDataAtualizacao(LocalDateTime.now());
            chavePixRepository.save(chavePix);
            log.info("Chave PIX inativada com sucesso: {}", id);
        });
    }

    @Override
    public boolean existsByValorChave(String valorChave) {
        log.debug("Verificando existência de chave PIX com valor: {}", valorChave);
        return chavePixRepository.existsByValorChave(valorChave);
    }

    @Override
    public ChavePix criar(ChavePix chavePix) {
        return null;
    }


}
