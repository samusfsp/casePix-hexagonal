package br.com.casePix.adapters.in.mapper;

import br.com.casePix.adapters.in.request.ClienteRequest;
import br.com.casePix.domain.Cliente;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@Builder
public class ClienteRequestMapper {

    public static Cliente toDomain(ClienteRequest request) {
        return Cliente.builder()
                .id(request.getId() != null ? request.getId() : UUID.randomUUID())
                .nome(request.getNome())
                .sobrenome(request.getSobrenome())
                .documento(request.getDocumento())
                .tipoPessoa(request.getTipoPessoa())
                .tipoConta(request.getTipoConta())
                .agencia(request.getAgencia())
                .conta(request.getConta())
                .dataCriacao(request.getDataCriacao() != null ? request.getDataCriacao() : LocalDateTime.now())
                .build();
    }
    public static ClienteRequest toRequest(Cliente cliente) {
        return ClienteRequest.builder()
                .id(cliente.getId())
                .nome(cliente.getNome())
                .sobrenome(cliente.getSobrenome())
                .documento(cliente.getDocumento())
                .tipoPessoa(cliente.getTipoPessoa())
                .tipoConta(cliente.getTipoConta())
                .agencia(cliente.getAgencia())
                .conta(cliente.getConta())
                .dataCriacao(cliente.getDataCriacao())
                .build();
    }
}
