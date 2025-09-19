package br.com.casePix.adapters.out.repository;

import br.com.casePix.adapters.out.entity.ChavePixEntity;
import br.com.casePix.adapters.out.mapper.ChavePixEntityMapper;
import br.com.casePix.config.DynamoDBTablesConfig;
import br.com.casePix.domain.ChavePix;
import br.com.casePix.ports.out.ChavePixRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@Slf4j
@Repository
public class ChavePixRepository implements ChavePixRepositoryPort {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final ChavePixEntityMapper chavePixEntityMapper;
    private final String tableName;

    public ChavePixRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient,
                              ChavePixEntityMapper chavePixEntityMapper,
                              DynamoDBTablesConfig tablesConfig) {
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
        this.chavePixEntityMapper = chavePixEntityMapper;
        this.tableName = tablesConfig.getChavesPixTableName();
        log.debug("ChavePixRepository inicializado para a tabela: {}", tableName);
    }

    @Override
    public ChavePix save(ChavePix chavePix) {
        try {
            ChavePixEntity entity = chavePixEntityMapper.toEntity(chavePix);
            getTable().putItem(entity);
            log.debug("ChavePix salva com sucesso. ID: {}", chavePix.getId());
            return chavePixEntityMapper.toDomain(entity);
        } catch (Exception e) {
            log.error("Erro ao salvar ChavePix: {}", e.getMessage(), e);
            throw new RuntimeException("Falha ao salvar ChavePix", e);
        }
    }

    @Override
    public Optional<ChavePix> findById(UUID id) {
        try {
            Key key = Key.builder().partitionValue(id.toString()).build();
            ChavePixEntity entity = getTable().getItem(key);

            if (entity == null) {
                log.debug("ChavePix não encontrada para o ID: {}", id);
                return Optional.empty();
            }

            // Verifica se a chave está ativa
            if (!entity.isAtiva()) {
                log.debug("ChavePix encontrada mas está inativa. ID: {}", id);
                return Optional.empty();
            }

            log.debug("ChavePix ativa encontrada. ID: {}", id);
            return Optional.of(chavePixEntityMapper.toDomain(entity));
        } catch (Exception e) {
            log.error("Erro ao buscar ChavePix por ID: {}. Erro: {}", id, e.getMessage(), e);
            throw new RuntimeException("Falha ao buscar ChavePix", e);
        }
    }

    @Override
    public Optional<ChavePix> findByValorChave(String valorChave) {
        try {
            // TODO: Otimizar com GSI (Global Secondary Index) em produção
            return getTable().scan()
                    .items()
                    .stream()
                    .filter(entity -> valorChave.equals(entity.getValorChave()) && entity.isAtiva())
                    .findFirst()
                    .map(entity -> {
                        log.debug("ChavePix ativa encontrada para o valor: {}", valorChave);
                        return chavePixEntityMapper.toDomain(entity);
                    });
        } catch (Exception e) {
            log.error("Erro ao buscar ChavePix por valor: {}. Erro: {}", valorChave, e.getMessage(), e);
            throw new RuntimeException("Falha ao buscar ChavePix por valor", e);
        }
    }

    @Override
    public List<ChavePix> findByClienteId(UUID clienteId) {
        try {
            String clienteIdStr = clienteId.toString();
            log.debug("Buscando chaves PIX ativas para o cliente ID: {}", clienteIdStr);
            
            // TODO: Otimizar com GSI (Global Secondary Index) em produção
            List<ChavePix> chaves = getTable().scan()
                    .items()
                    .stream()
                    .peek(entity -> log.debug("Verificando entidade - ID: {}, ClienteID: {}, Ativa: {}", 
                            entity.getId(), entity.getClienteid(), entity.isAtiva()))
                    .filter(entity -> {
                        boolean match = clienteIdStr.equals(entity.getClienteid()) && entity.isAtiva();
                        if (match) {
                            log.debug("Match encontrado para cliente ID: {} na chave ID: {}", 
                                    clienteIdStr, entity.getId());
                        }
                        return match;
                    })
                    .map(chavePixEntityMapper::toDomain)
                    .collect(Collectors.toList());

            log.info("Encontradas {} chaves PIX ativas para o cliente ID: {}", chaves.size(), clienteIdStr);
            return chaves;
        } catch (Exception e) {
            log.error("Erro ao buscar chaves PIX para o cliente ID: {}. Erro: {}", 
                    clienteId, e.getMessage(), e);
            throw new RuntimeException("Falha ao buscar chaves PIX por cliente", e);
        }
    }

    @Override
    public List<ChavePix> findByClienteIdAndAtivaTrue(UUID clienteId) {
        try {
            String clienteIdStr = clienteId.toString();
            log.debug("Buscando chaves PIX ativas para o cliente ID: {}", clienteIdStr);
            
            // Filtra as chaves ativas do cliente
            List<ChavePix> chavesAtivas = getTable().scan()
                    .items()
                    .stream()
                    .peek(entity -> log.debug("Verificando entidade - ID: {}, ClienteID: {}, Ativa: {}", 
                            entity.getId(), entity.getClienteid(), entity.isAtiva()))
                    .filter(entity -> {
                        boolean match = clienteIdStr.equals(entity.getClienteid()) && entity.isAtiva();
                        if (match) {
                            log.debug("Chave ativa encontrada para o cliente ID: {} na chave ID: {}", 
                                    clienteIdStr, entity.getId());
                        }
                        return match;
                    })
                    .map(chavePixEntityMapper::toDomain)
                    .collect(Collectors.toList());

            log.info("Encontradas {} chaves PIX ativas para o cliente ID: {}", 
                    chavesAtivas.size(), clienteIdStr);
            return chavesAtivas;
        } catch (Exception e) {
            log.error("Erro ao buscar chaves PIX ativas para o cliente ID: {}. Erro: {}", 
                    clienteId, e.getMessage(), e);
            throw new RuntimeException("Falha ao buscar chaves PIX ativas por cliente", e);
        }
    }
    
    @Override
    public long countByClienteIdAndAtivaTrue(UUID clienteId) {
        return findByClienteIdAndAtivaTrue(clienteId).size();
    }

    @Override
    public boolean existsByValorChave(String valorChave) {
        try {
            boolean exists = getTable().scan()
                    .items()
                    .stream()
                    .anyMatch(entity -> valorChave.equals(entity.getValorChave()) && entity.isAtiva());

            log.debug("Verificação de existência para valorChave ativa '{}': {}", valorChave, exists);
            return exists;
        } catch (Exception e) {
            log.error("Erro ao verificar existência da chave ativa: {}. Erro: {}", 
                    valorChave, e.getMessage(), e);
            throw new RuntimeException("Falha ao verificar existência da chave ativa", e);
        }
    }

    @Override
    public void deleteById(UUID id) {
        try {
            Key key = Key.builder().partitionValue(id.toString()).build();
            getTable().deleteItem(key);
            log.debug("ChavePix removida com sucesso. ID: {}", id);
        } catch (Exception e) {
            log.error("Erro ao remover ChavePix com ID: {}. Erro: {}", id, e.getMessage(), e);
            throw new RuntimeException("Falha ao remover ChavePix", e);
        }
    }


    private DynamoDbTable<ChavePixEntity> getTable() {
        try {
            return dynamoDbEnhancedClient.table(tableName, TableSchema.fromBean(ChavePixEntity.class));
        } catch (Exception e) {
            log.error("Falha ao acessar a tabela {}. Erro: {}", tableName, e.getMessage(), e);
            throw new RuntimeException("Falha ao acessar a tabela do banco de dados", e);
        }
    }
}