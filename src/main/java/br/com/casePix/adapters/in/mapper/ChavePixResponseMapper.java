package br.com.casePix.adapters.in.mapper;

import br.com.casePix.adapters.in.response.ChavePixResponse;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;

@Slf4j
public class ChavePixResponseMapper {
    public static ChavePix toDomain(ChavePix chavePix) {
        if (chavePix == null) {
            return null;
        }
        
        // Cria um objeto Cliente com o ID, se existir
        Cliente cliente = null;
        if (chavePix.getClienteid() != null) {
            cliente = Cliente.builder()
                    .id(chavePix.getClienteid().getId())
                    .build();
        }
        
        return ChavePix.builder()
                .id(chavePix.getId())
                .tipoChave(chavePix.getTipoChave())
                .valorChave(chavePix.getValorChave())
                .clienteid(cliente)  // Usa o objeto Cliente criado
                .dataCriacao(chavePix.getDataCriacao())
                .dataAtualizacao(chavePix.getDataAtualizacao())
                .dataInativacao(chavePix.getDataInativacao())
                .ativa(chavePix.isAtiva())
                .build();
    }
    public static ChavePixResponse toResponse(ChavePix chavePix) {
        if (chavePix == null) {
            return null;
        }
        
        // Obtém o ID do cliente, se existir
        UUID clienteId = null;
        if (chavePix.getClienteid() != null) {
            clienteId = chavePix.getClienteid().getId();
            log.debug("Mapeando ChavePix para resposta - ID: {}, ClienteID: {}", chavePix.getId(), clienteId);
        } else {
            log.warn("ChavePix sem clienteId - ID: {}", chavePix.getId());
        }
        
        return ChavePixResponse.builder()
                .id(chavePix.getId())
                .tipoChave(chavePix.getTipoChave())
                .valorChave(chavePix.getValorChave())
                .clienteid(clienteId)  // Usa apenas o ID do cliente
                .dataCriacao(chavePix.getDataCriacao())
                .dataAtualizacao(chavePix.getDataAtualizacao())
                .dataInativacao(chavePix.getDataInativacao())
                .ativa(chavePix.isAtiva())
                .build();
    }

}
