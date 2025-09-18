package br.com.casePix.adapters.in.http;

import br.com.casePix.adapters.in.mapper.ChavePixRequestMapper;
import br.com.casePix.adapters.in.mapper.ChavePixResponseMapper;
import br.com.casePix.adapters.in.request.ChavePixRequest;
import br.com.casePix.adapters.in.response.ChavePixResponse;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.ports.in.CriarChavePixUseCase;
import br.com.casePix.ports.in.ChavePixService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chaves-pix")
@RequiredArgsConstructor
public class ChavePixController {

    private final ChavePixService chavePixService;
    private final CriarChavePixUseCase criarChavePixUseCase;

    @PostMapping
    public ResponseEntity<ChavePixResponse> criarChavePix(
            @Valid @RequestBody ChavePixRequest request) {
        
        // Converte o DTO para o domínio usando o mapper existente
        ChavePix chavePix = ChavePixRequestMapper.toDomain(request);
        
        // Chama o caso de uso com o objeto de domínio
        ChavePix chaveCriada = criarChavePixUseCase.criar(chavePix);
        
        // Converte o domínio para DTO de resposta usando o mapper existente
        ChavePixResponse response = ChavePixResponseMapper.toResponse(chaveCriada);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    

    @GetMapping("/{id}")
    public ResponseEntity<ChavePixResponse> buscarPorId(@PathVariable UUID id) {
        return chavePixService.findById(id)
                .map(ChavePixResponseMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/valor/{valorChave}")
    public ResponseEntity<ChavePixResponse> buscarPorValorChave(@PathVariable String valorChave) {
        return chavePixService.findByValorChave(valorChave)
                .map(ChavePixResponseMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<ChavePixResponse>> listarPorCliente(@PathVariable UUID clienteId) {
        List<ChavePixResponse> chaves = chavePixService.findByClienteId(clienteId).stream()
                .map(ChavePixResponseMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(chaves);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativarChavePix(@PathVariable UUID id) {
        chavePixService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChavePixResponse> atualizarChavePix(
            @PathVariable UUID id,
            @Valid @RequestBody ChavePixRequest request) {
        
        return chavePixService.findById(id)
                .map(existente -> {
                    // Atualiza os campos necessários da chave existente
                    ChavePix chaveAtualizada = ChavePixRequestMapper.toDomain(request);
                    chaveAtualizada.setId(id);
                    chaveAtualizada.setDataCriacao(existente.getDataCriacao());
                    chaveAtualizada.setDataAtualizacao(LocalDateTime.now());
                    chaveAtualizada.setDataInativacao(existente.getDataInativacao());
                    
                    // Chama o caso de uso com o objeto de domínio atualizado
                    ChavePix chaveSalva = criarChavePixUseCase.criar(chaveAtualizada);
                    
                    // Converte para DTO de resposta
                    return ResponseEntity.ok(ChavePixResponseMapper.toResponse(chaveSalva));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
