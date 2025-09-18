// Arquivo: src/main/java/br/com/casePix/config/DynamoDBTablesConfig.java
package br.com.casePix.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração dos nomes das tabelas do DynamoDB.
 * Os nomes das tabelas podem ser configurados no arquivo application.properties.
 */
@Configuration
public class DynamoDBTablesConfig {

    private final String clientesTableName;
    private final String chavesPixTableName;

    public DynamoDBTablesConfig(
            @Value("${dynamodb.tables.clientes:Clientes}") String clientesTableName,
            @Value("${dynamodb.tables.chaves-pix:ChavesPix}") String chavesPixTableName) {
        this.clientesTableName = clientesTableName;
        this.chavesPixTableName = chavesPixTableName;
    }

    /**
     * @return Nome da tabela de clientes
     */
    public String getClientesTableName() {
        return clientesTableName;
    }

    /**
     * @return Nome da tabela de chaves PIX
     */
    public String getChavesPixTableName() {
        return chavesPixTableName;
    }
}