package br.com.casePix.adapters.out.mapper;

import br.com.casePix.adapters.out.entity.ClienteEntity;
import br.com.casePix.domain.Cliente;

import java.util.UUID;

/**
 * Mapper para converter entre a entidade ClienteEntity e o domínio Cliente.
 * Esta classe não deve ser instanciada, pois contém apenas métodos estáticos.
 */
public final class ClienteEntityMapper {

    public static ClienteEntity toEntity(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        return ClienteEntity.builder()
                .id(String.valueOf(cliente.getId()))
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
    public static Cliente toDomain(ClienteEntity entity) {
        if (entity == null) {
            return null;
        }
        return Cliente.builder()
                .id(UUID.fromString(entity.getId()))
                .nome(entity.getNome())
                .sobrenome(entity.getSobrenome())
                .documento(entity.getDocumento())
                .tipoPessoa(entity.getTipoPessoa())
                .tipoConta(entity.getTipoConta())
                .agencia(entity.getAgencia())
                .conta(entity.getConta())
                .dataCriacao(entity.getDataCriacao())
                .build();
    }
}
