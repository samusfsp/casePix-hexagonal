package br.com.casePix.service;

import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.ports.in.ChavePixService;
import br.com.casePix.ports.in.ClienteService;
import br.com.casePix.ports.out.ClienteRepositoryPort;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteServiceImpli implements ClienteService {

    private final ClienteRepositoryPort clienteRepository;
    private final ChavePixService chavePixService;



    @Override
    @Transactional
    public Cliente save(Cliente cliente) {
        log.info("Salvando cliente: {} {}", cliente.getNome(), cliente.getSobrenome());
        
        // Se for um novo cliente, configura dados iniciais
        if (cliente.getId() == null) {
            cliente.setId(UUID.randomUUID());
            cliente.setDataCriacao(LocalDateTime.now());
        }
        
        return clienteRepository.save(cliente);
    }

    @Override
    public Optional<Cliente> findById(UUID id) {
        log.info("Buscando cliente por ID: {}", id);
        return clienteRepository.findById(id);
    }

    @Override
    public Optional<Cliente> findByDocumento(String documento) {
        log.info("Buscando cliente por documento: {}", documento);
        return clienteRepository.findByDocumento(documento);
    }

    @Override
    public List<Cliente> findAll() {
        log.info("Listando todos os clientes");
        return clienteRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteById(UUID id) {
        log.info("Removendo cliente: {}", id);
        
        // Verifica se o cliente existe
        if (!clienteRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException("Cliente não encontrado");
        }
        
        clienteRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public Cliente saveWithChavePix(Cliente cliente, ChavePix chavePix) {
        log.info("Salvando cliente com chave PIX: {} {}", cliente.getNome(), cliente.getSobrenome());
        
        // Salva o cliente primeiro se for novo
        Cliente clienteSalvo = save(cliente);
        
        // Associa o cliente à chave PIX
        chavePix.setClienteid(Cliente.builder()
                .id(clienteSalvo.getId())
                .tipoPessoa(clienteSalvo.getTipoPessoa())
                .build());
        
        // Salva a chave PIX
        chavePixService.save(chavePix);
        
        // Atualiza a lista de chaves PIX no cliente
        List<ChavePix> chavesPix = chavePixService.findByClienteId(clienteSalvo.getId());
        clienteSalvo.setChavesPix(chavesPix);
        
        return clienteSalvo;
    }
}
