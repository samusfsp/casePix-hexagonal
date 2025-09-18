package br.com.casePix.adapters.out.mapper;

import br.com.casePix.adapters.out.entity.ChavePixEntity;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.domain.Cliente;
import br.com.casePix.domain.enums.TipoChaveEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ChavePixEntityMapper {

    public ChavePixEntity toEntity(ChavePix chavePix) {
        if (chavePix == null) {
            log.warn("Tentativa de converter ChavePix nulo para entidade");
            return null;
        }

        String clienteIdStr = null;
        if (chavePix.getClienteid() != null) {
            clienteIdStr = chavePix.getClienteid().getId().toString();
            log.debug("Mapeando ChavePix para entidade - ID: {}, ClienteID: {}", chavePix.getId(), clienteIdStr);
        } else {
            log.warn("ChavePix sem clienteId - ID: {}", chavePix.getId());
        }

        return ChavePixEntity.builder()
                .id(chavePix.getId() != null ? chavePix.getId().toString() : null)
                .tipoChave(chavePix.getTipoChave() != null ? chavePix.getTipoChave().name() : null)
                .valorChave(chavePix.getValorChave())
                .clienteid(clienteIdStr)
                .dataCriacao(chavePix.getDataCriacao())
                .dataAtualizacao(chavePix.getDataAtualizacao())
                .dataInativacao(chavePix.getDataInativacao())
                .ativa(chavePix.isAtiva())
                .build();
    }

    public ChavePix toDomain(ChavePixEntity entity) {
        if (entity == null) {
            return null;
        }

        return ChavePix.builder()
                .id(entity.getId() != null ? UUID.fromString(entity.getId()) : null)
                .tipoChave(entity.getTipoChave() != null ? TipoChaveEnum.valueOf(entity.getTipoChave()) : null)
                .valorChave(entity.getValorChave())
                .clienteid(entity.getClienteid() != null ?
                        Cliente.builder().id(UUID.fromString(entity.getClienteid())).build() :
                        null)
                .dataCriacao(entity.getDataCriacao())
                .dataAtualizacao(entity.getDataAtualizacao())
                .dataInativacao(entity.getDataInativacao())
                .ativa(entity.isAtiva())
                .build();

    }

}