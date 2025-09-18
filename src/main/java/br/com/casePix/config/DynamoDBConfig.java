package br.com.casePix.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.http.apache.ApacheHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;

@Configuration
public class DynamoDBConfig {

    private static final Logger logger = LoggerFactory.getLogger(DynamoDBConfig.class);

    @Value("${aws.region:sa-east-1}")
    private String awsRegion;

    @Value("${aws.dynamodb.endpoint:http://localhost:4566}")
    private String dynamoDbEndpoint;

    @Value("${aws.accessKeyId:test}")
    private String awsAccessKey;

    @Value("${aws.secretKey:test}")
    private String awsSecretKey;

    @Bean
    public DynamoDbClient dynamoDbClient() {
        try {
            logger.info("Configurando cliente DynamoDB para a região: {}", awsRegion);
            logger.debug("Usando endpoint do DynamoDB: {}", dynamoDbEndpoint);

            // Configuração do cliente HTTP
            ApacheHttpClient.Builder httpClientBuilder = ApacheHttpClient.builder()
                    .connectionTimeout(Duration.ofSeconds(10))
                    .socketTimeout(Duration.ofSeconds(30));

            return DynamoDbClient.builder()
                    .httpClientBuilder(httpClientBuilder)
                    .region(Region.of(awsRegion))
                    .endpointOverride(new URI(dynamoDbEndpoint))
                    .credentialsProvider(StaticCredentialsProvider.create(
                            AwsBasicCredentials.create(awsAccessKey, awsSecretKey)))
                    .build();
        } catch (URISyntaxException e) {
            String errorMsg = String.format("URL do endpoint do DynamoDB inválida: %s", dynamoDbEndpoint);
            logger.error(errorMsg, e);
            throw new IllegalArgumentException(errorMsg, e);
        } catch (Exception e) {
            String errorMsg = "Erro ao configurar o cliente DynamoDB";
            logger.error(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient dynamoDbClient) {
        logger.debug("Criando cliente DynamoDB Enhanced");
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();
    }
}