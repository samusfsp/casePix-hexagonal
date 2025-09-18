package br.com.casePix.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeDefinition;
import software.amazon.awssdk.services.dynamodb.model.BillingMode;
import software.amazon.awssdk.services.dynamodb.model.CreateGlobalSecondaryIndexAction;
import software.amazon.awssdk.services.dynamodb.model.CreateTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableRequest;
import software.amazon.awssdk.services.dynamodb.model.DescribeTableResponse;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndexDescription;
import software.amazon.awssdk.services.dynamodb.model.GlobalSecondaryIndexUpdate;
import software.amazon.awssdk.services.dynamodb.model.IndexStatus;
import software.amazon.awssdk.services.dynamodb.model.KeySchemaElement;
import software.amazon.awssdk.services.dynamodb.model.KeyType;
import software.amazon.awssdk.services.dynamodb.model.Projection;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ProvisionedThroughput;
import software.amazon.awssdk.services.dynamodb.model.ResourceInUseException;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;
import software.amazon.awssdk.services.dynamodb.model.ScalarAttributeType;
import software.amazon.awssdk.services.dynamodb.model.UpdateTableRequest;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DynamoDBInitializer {

    private final DynamoDbClient dynamoDbClient;
    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final DynamoDBTablesConfig tablesConfig;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeDynamoDB() {
        try {
            createTableIfNotExists(
                    tablesConfig.getClientesTableName(),
                    List.of(
                            AttributeDefinition.builder()
                                    .attributeName("id")
                                    .attributeType(ScalarAttributeType.S)
                                    .build()
                    ),
                    List.of(
                            KeySchemaElement.builder()
                                    .attributeName("id")
                                    .keyType(KeyType.HASH)
                                    .build()
                    )
            );

            createTableIfNotExists(
                    tablesConfig.getChavesPixTableName(),
                    List.of(
                            AttributeDefinition.builder()
                                    .attributeName("id")
                                    .attributeType(ScalarAttributeType.S)
                                    .build()
                    ),
                    List.of(
                            KeySchemaElement.builder()
                                    .attributeName("id")
                                    .keyType(KeyType.HASH)
                                    .build()
                    )
            );

            // Adicionando índice secundário para busca por valorChave
            createSecondaryIndexIfNotExists(
                    tablesConfig.getChavesPixTableName(),
                    "valorChaveIndex",
                    List.of(
                            AttributeDefinition.builder()
                                    .attributeName("valorChave")
                                    .attributeType(ScalarAttributeType.S)
                                    .build()
                    ),
                    List.of(
                            KeySchemaElement.builder()
                                    .attributeName("valorChave")
                                    .keyType(KeyType.HASH)
                                    .build()
                    )
            );

            // Adicionando índice secundário para busca por clienteId
            createSecondaryIndexIfNotExists(
                    tablesConfig.getChavesPixTableName(),
                    "clienteIdIndex",
                    List.of(
                            AttributeDefinition.builder()
                                    .attributeName("clienteId")
                                    .attributeType(ScalarAttributeType.S)
                                    .build()
                    ),
                    List.of(
                            KeySchemaElement.builder()
                                    .attributeName("clienteId")
                                    .keyType(KeyType.HASH)
                                    .build()
                    )
            );

            log.info("DynamoDB tables initialized successfully");
        } catch (Exception e) {
            log.error("Error initializing DynamoDB tables: {}", e.getMessage(), e);
        }
    }

    private void createTableIfNotExists(String tableName, List<AttributeDefinition> attributeDefinitions,
                                       List<KeySchemaElement> keySchema) {
        try {
            log.info("Checking if table {} exists", tableName);
            dynamoDbClient.describeTable(builder -> builder.tableName(tableName).build());
            log.info("Table {} already exists", tableName);
        } catch (ResourceNotFoundException e) {
            log.info("Table {} does not exist, creating...", tableName);
            CreateTableRequest request = CreateTableRequest.builder()
                    .tableName(tableName)
                    .attributeDefinitions(attributeDefinitions)
                    .keySchema(keySchema)
                    .billingMode(BillingMode.PAY_PER_REQUEST)
                    .build();

            dynamoDbClient.createTable(request);
            log.info("Table {} created successfully", tableName);
        }
    }

    /**
     * Cria um índice secundário em uma tabela do DynamoDB se ele não existir.
     *
     * @param tableName Nome da tabela
     * @param indexName Nome do índice secundário
     * @param attributeDefinitions Definições dos atributos usados no índice
     * @param keySchema Esquema de chaves para o índice
     */
    private void createSecondaryIndexIfNotExists(String tableName, String indexName,
                                               List<AttributeDefinition> attributeDefinitions,
                                               List<KeySchemaElement> keySchema) {
        try {
            // Primeiro, verifica se a tabela existe
            DescribeTableResponse describeTableResponse = dynamoDbClient.describeTable(
                DescribeTableRequest.builder()
                    .tableName(tableName)
                    .build()
            );

            // Verifica se o índice já existe
            boolean indexExists = describeTableResponse.table().globalSecondaryIndexes() != null &&
                    describeTableResponse.table().globalSecondaryIndexes().stream()
                            .anyMatch(gsi -> gsi.indexName().equals(indexName));

            if (indexExists) {
                log.info("Index {} already exists on table {}", indexName, tableName);
                return;
            }

            log.info("Creating secondary index {} on table {}", indexName, tableName);

            // Cria a solicitação de atualização para adicionar o índice
            UpdateTableRequest updateTableRequest = UpdateTableRequest.builder()
                    .tableName(tableName)
                    .attributeDefinitions(attributeDefinitions)
                    .globalSecondaryIndexUpdates(GlobalSecondaryIndexUpdate.builder()
                            .create(createGlobalSecondaryIndexAction(indexName, keySchema))
                            .build())
                    .build();

            dynamoDbClient.updateTable(updateTableRequest);
            log.info("Secondary index {} created successfully on table {}", indexName, tableName);

            // Aguarda a criação do índice
            waitForIndexToBecomeActive(tableName, indexName);

        } catch (ResourceInUseException e) {
            log.debug("Index {} already exists on table {}", indexName, tableName);
        } catch (Exception e) {
            log.error("Error creating secondary index {} on table {}: {}", indexName, tableName, e.getMessage(), e);
        }
    }

    /**
     * Cria uma ação de criação de índice secundário global.
     */
    private CreateGlobalSecondaryIndexAction createGlobalSecondaryIndexAction(String indexName,
                                                                          List<KeySchemaElement> keySchema) {
        return CreateGlobalSecondaryIndexAction.builder()
                .indexName(indexName)
                .keySchema(keySchema)
                .projection(Projection.builder()
                        .projectionType(ProjectionType.ALL)
                        .build())
                .provisionedThroughput(ProvisionedThroughput.builder()
                        .readCapacityUnits(5L)
                        .writeCapacityUnits(5L)
                        .build())
                .build();
    }

    /**
     * Aguarda até que o índice secundário esteja ativo.
     */
    private void waitForIndexToBecomeActive(String tableName, String indexName) {
        boolean indexActive = false;
        int attempts = 0;
        int maxAttempts = 10;
        long sleepTimeMillis = 1000; // 1 segundo

        log.info("Waiting for index {} on table {} to become active...", indexName, tableName);

        while (!indexActive && attempts < maxAttempts) {
            try {
                attempts++;
                DescribeTableResponse describeTableResponse = dynamoDbClient.describeTable(
                    DescribeTableRequest.builder()
                        .tableName(tableName)
                        .build()
                );

                GlobalSecondaryIndexDescription index = describeTableResponse.table().globalSecondaryIndexes().stream()
                        .filter(gsi -> gsi.indexName().equals(indexName))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException("Index not found after creation attempt"));

                if (index.indexStatus() == IndexStatus.ACTIVE) {
                    indexActive = true;
                    log.info("Index {} on table {} is now active", indexName, tableName);
                } else {
                    log.info("Index {} status: {}. Waiting... (attempt {}/{})",
                            indexName, index.indexStatusAsString(), attempts, maxAttempts);
                    Thread.sleep(sleepTimeMillis);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Interrupted while waiting for index to become active", e);
            } catch (Exception e) {
                log.error("Error while waiting for index to become active: {}", e.getMessage(), e);
                break;
            }
        }

        if (!indexActive) {
            log.warn("Index {} on table {} did not become active after {} attempts",
                    indexName, tableName, maxAttempts);
        }
    }
}
