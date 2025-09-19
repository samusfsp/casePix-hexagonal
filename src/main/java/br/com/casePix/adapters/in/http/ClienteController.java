package br.com.casePix.adapters.in.http;

import br.com.casePix.adapters.in.mapper.ChavePixRequestMapper;
import br.com.casePix.adapters.in.mapper.ClienteRequestMapper;
import br.com.casePix.adapters.in.mapper.ClienteResponseMapper;
import br.com.casePix.adapters.in.request.ChavePixRequest;
import br.com.casePix.adapters.in.request.ClienteRequest;
import br.com.casePix.adapters.in.response.ClienteResponse;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.ports.in.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteResponse> criarCliente(@Valid @RequestBody ClienteRequest request) {
        Cliente cliente = ClienteRequestMapper.toDomain(request);
        Cliente clienteSalvo;
        
        if (request.getChavePix() != null) {

            ChavePixRequest chavePixRequest = request.getChavePix();
            
            ChavePix chavePix = ChavePixRequestMapper.toDomain(chavePixRequest);
            chavePix.setClienteid(null);
            clienteSalvo = clienteService.saveWithChavePix(cliente, chavePix);
        } else {
            clienteSalvo = clienteService.save(cliente);
        }
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ClienteResponseMapper.toResponse(clienteSalvo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable UUID id) {
        return clienteService.findById(id)
                .map(cliente -> ResponseEntity.ok(ClienteResponseMapper.toResponse(cliente)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarTodos() {
        List<ClienteResponse> clientes = clienteService.findAll().stream()
                .map(ClienteResponseMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(clientes);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> atualizarCliente(
            @PathVariable UUID id,
            @Valid @RequestBody ClienteRequest request) {
        
        return clienteService.findById(id)
                .map(clienteExistente -> {
                    Cliente clienteAtualizado = ClienteRequestMapper.toDomain(request);
                    clienteAtualizado.setId(id);
                    Cliente clienteSalvo = clienteService.save(clienteAtualizado);
                    return ResponseEntity.ok(ClienteResponseMapper.toResponse(clienteSalvo));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluirCliente(@PathVariable UUID id) {
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
