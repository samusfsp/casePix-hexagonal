package br.com.casePix.adapters.out.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDbBean
public class ClienteEntity {

    private String id;
    private String nome;
    private String sobrenome;
    private String documento;
    private String tipoPessoa;
    private String tipoConta;
    private String agencia;
    private String conta;
    private LocalDateTime dataCriacao;

    @DynamoDbPartitionKey
    public String getId() {
        return id;
    }

    @DynamoDbAttribute("nome")
    public String getNome() {
        return nome;

    }

    @DynamoDbAttribute("sobrenome")
    public String getSobrenome() {
        return sobrenome;
    }

    @DynamoDbAttribute("documento")
    public String getDocumento() {
        return documento;
    }

    @DynamoDbAttribute("tipoPessoa")
    public String getTipoPessoa() {
        return tipoPessoa;
    }

    @DynamoDbAttribute("tipoConta")
    public String getTipoConta() {
        return tipoConta;
    }

    @DynamoDbAttribute("agencia")
    public String getAgencia() {
        return agencia;
    }

    @DynamoDbAttribute("conta")
    public String getConta() {
        return conta;
    }

    @DynamoDbAttribute("dataCriacao")
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

}