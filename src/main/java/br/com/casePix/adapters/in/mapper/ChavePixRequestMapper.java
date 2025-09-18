package br.com.casePix.adapters.in.mapper;

import br.com.casePix.adapters.in.request.ChavePixRequest;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.domain.enums.TipoChaveEnum;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
public class ChavePixRequestMapper {

    public static ChavePix toDomain(ChavePixRequest request) {
        if (request == null) {
            log.warn("Tentativa de converter ChavePixRequest nulo para domínio");
            return null;
        }
        
        log.debug("Convertendo ChavePixRequest para domínio - Tipo: {}, Valor: {}", 
                request.getTipoChave(), request.getValorChave());
        
        // Cria um objeto Cliente apenas com o ID
        Cliente cliente = null;
        if (request.getClienteId() != null) {
            log.debug("ID do cliente encontrado no request: {}", request.getClienteId());
            cliente = Cliente.builder()
                    .id(request.getClienteId())
                    .build();
        } else {
            log.warn("Nenhum ID de cliente fornecido na requisição");
        }
        
        // Define o status ativo como true por padrão se não for especificado
        boolean ativa = request.isAtiva();
        if (!request.isAtiva() && request.getDataInativacao() == null) {
            ativa = true;
            log.debug("Definindo chave como ativa por padrão");
        }
        
        ChavePix chavePix = ChavePix.builder()
                .id(request.getId() != null ? request.getId() : UUID.randomUUID())
                .tipoChave(TipoChaveEnum.valueOf(request.getTipoChave().toUpperCase()))
                .valorChave(request.getValorChave())
                .clienteid(cliente)
                .dataCriacao(request.getDataCriacao() != null ? request.getDataCriacao() : LocalDateTime.now())
                .dataAtualizacao(LocalDateTime.now())
                .dataInativacao(request.getDataInativacao())
                .ativa(ativa)
                .build();

        log.debug("ChavePix mapeada para domínio: {}", chavePix);
        log.debug("ChavePix criada com ID: {}, ClienteID: {}", 
                chavePix.getId(), 
                chavePix.getClienteid() != null ? chavePix.getClienteid().getId() : "null");
                
        return chavePix;
    }
    public static ChavePixRequest toRequest(ChavePix chavePix) {
        if (chavePix == null) {
            log.warn("Tentativa de converter ChavePix nulo para request");
            return null;
        }
        
        UUID clienteId = null;
        if (chavePix.getClienteid() != null) {
            clienteId = chavePix.getClienteid().getId();
        }
        
        return ChavePixRequest.builder()
                .id(chavePix.getId())
                .tipoChave(chavePix.getTipoChave().name())
                .valorChave(chavePix.getValorChave())
                .clienteId(clienteId)
                .dataCriacao(chavePix.getDataCriacao())
                .dataAtualizacao(chavePix.getDataAtualizacao())
                .dataInativacao(chavePix.getDataInativacao())
                .ativa(chavePix.isAtiva())
                .build();
    }
}
