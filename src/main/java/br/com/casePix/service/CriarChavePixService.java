package br.com.casePix.service;

import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.ports.in.ChavePixService;
import br.com.casePix.ports.in.ClienteService;
import br.com.casePix.ports.in.CriarChavePixUseCase;
import br.com.casePix.service.validation.ChavePixValidationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CriarChavePixService implements CriarChavePixUseCase {

    private final ChavePixService chavePixService;
    private final ClienteService clienteService;
    private final ChavePixValidationService validationService;

    @Override
    @Transactional
    public ChavePix criar(ChavePix chavePix) {
        log.info("Iniciando criação de chave PIX");

        if (chavePix == null) {
            throw new IllegalArgumentException("Chave PIX não pode ser nula");
        }

        // Busca o cliente existente
        Cliente cliente = clienteService.findById(chavePix.getClienteid().getId())
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

        // Valida o limite de chaves PIX para o cliente
        validationService.validarLimiteChavesPix(cliente);

        // Associa o cliente à chave PIX
        chavePix.setClienteid(cliente);

        // Salva a chave PIX
        ChavePix chaveSalva = chavePixService.save(chavePix);

        log.info("Chave PIX criada com sucesso: {}", chaveSalva.getId());

        return chaveSalva;
    }
}
