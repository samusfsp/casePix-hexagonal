package br.com.casePix.adapters.out.repository;

import br.com.casePix.adapters.out.entity.ClienteEntity;
import static br.com.casePix.adapters.out.mapper.ClienteEntityMapper.*;

import br.com.casePix.adapters.out.mapper.ClienteEntityMapper;
import br.com.casePix.config.DynamoDBTablesConfig;
import br.com.casePix.domain.Cliente;
import br.com.casePix.ports.out.ClienteRepositoryPort;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class ClienteRepository implements ClienteRepositoryPort {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final String tableName;

    public ClienteRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient,
                             DynamoDBTablesConfig tablesConfig) {
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
        this.tableName = tablesConfig.getClientesTableName();
    }

    @Override
    public Cliente save(Cliente cliente) {
        ClienteEntity clienteEntity = toEntity(cliente);
        getTable().putItem(clienteEntity);
        return toDomain(clienteEntity);
    }

    @Override
    public Optional<Cliente> findById(UUID id) {
        Key key = Key.builder().partitionValue(id.toString()).build();
        ClienteEntity entity = getTable().getItem(key);
        return entity != null ? 
            Optional.of(toDomain(entity)) : 
            Optional.empty();
    }

    @Override
    public Optional<Cliente> findByDocumento(String documento) {
        // Esta é uma implementação básica. Em um cenário real, você precisaria de um GSI para consultar por documento
        // já que o documento não é a chave de partição
        return getTable().scan()
            .items()
            .stream()
            .filter(entity -> documento.equals(entity.getDocumento()))
            .findFirst()
            .map(ClienteEntityMapper::toDomain);
    }

    @Override
    public List<Cliente> findAll() {
        return getTable().scan()
                .items()
                .stream()
                .map(ClienteEntityMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        Key key = Key.builder().partitionValue(id.toString()).build();
        getTable().deleteItem(key);
    }

    private DynamoDbTable<ClienteEntity> getTable() {
        return dynamoDbEnhancedClient.table(tableName, TableSchema.fromBean(ClienteEntity.class));
    }
}
