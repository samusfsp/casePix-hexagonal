package br.com.casePix.adapters.in.mapper;

import br.com.casePix.adapters.in.response.ChavePixResponse;
import br.com.casePix.adapters.in.response.ClienteResponse;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;

import java.util.List;
import java.util.stream.Collectors;

public class ClienteResponseMapper {

    public static ClienteResponse toResponse(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        
        // Mapeia a lista de ChavePix para ChavePixResponse
        List<ChavePixResponse> chavesPixResponse = null;
        if (cliente.getChavesPix() != null && !cliente.getChavesPix().isEmpty()) {
            chavesPixResponse = cliente.getChavesPix().stream()
                    .map(ChavePixResponseMapper::toResponse)
                    .collect(Collectors.toList());
        }
        
        return ClienteResponse.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .sobrenome(cliente.getSobrenome())
                .documento(cliente.getDocumento())
                .tipoPessoa(cliente.getTipoPessoa())
                .tipoConta(cliente.getTipoConta())
                .agencia(cliente.getAgencia())
                .conta(cliente.getConta())
                .dataCriacao(cliente.getDataCriacao())
                .chavesPix(chavesPixResponse)
                .build();
    }
    public static Cliente toDomain(ClienteResponse response) {
        if (response == null) {
            return null;
        }
        
        // Mapeia a lista de ChavePixResponse para ChavePix
        List<ChavePix> chavesPix = null;
        if (response.getChavesPix() != null && !response.getChavesPix().isEmpty()) {
            chavesPix = response.getChavesPix().stream()
                    .map(chavePixResponse -> {
                        ChavePix chavePix = new ChavePix();
                        chavePix.setId(chavePixResponse.getId());
                        chavePix.setTipoChave(chavePixResponse.getTipoChave());
                        chavePix.setValorChave(chavePixResponse.getValorChave());
                        
                        // Cria um cliente apenas com o ID
                        if (chavePixResponse.getClienteid() != null) {
                            Cliente cliente = new Cliente();
                            cliente.setId(chavePixResponse.getClienteid());
                            chavePix.setClienteid(cliente);
                        }
                        
                        chavePix.setDataCriacao(chavePixResponse.getDataCriacao());
                        chavePix.setDataAtualizacao(chavePixResponse.getDataAtualizacao());
                        chavePix.setDataInativacao(chavePixResponse.getDataInativacao());
                        chavePix.setAtiva(chavePixResponse.isAtiva());
                        
                        return chavePix;
                    })
                    .collect(Collectors.toList());
        }
        
        return Cliente.builder()
                .id(response.getId())
                .nome(response.getNome())
                .sobrenome(response.getSobrenome())
                .documento(response.getDocumento())
                .tipoPessoa(response.getTipoPessoa())
                .tipoConta(response.getTipoConta())
                .agencia(response.getAgencia())
                .conta(response.getConta())
                .dataCriacao(response.getDataCriacao())
                .chavesPix(chavesPix)
                .build();
    }

}
