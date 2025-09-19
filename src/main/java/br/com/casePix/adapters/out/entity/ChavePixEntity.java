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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class ChavePixEntity {

    private String id;
    private String tipoChave;
    private String valorChave;
    private String clienteid;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private LocalDateTime dataInativacao;
    private boolean ativa;

    @DynamoDbPartitionKey
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    @DynamoDbAttribute("tipoChave")
    public String getTipoChave() {
        return tipoChave;
    }
    
    public void setTipoChave(String tipoChave) {
        this.tipoChave = tipoChave;
    }
    @DynamoDbAttribute("valorChave")
    public String getValorChave() {
        return valorChave;
    }
    
    public void setValorChave(String valorChave) {
        this.valorChave = valorChave;
    }
    @DynamoDbAttribute("clienteid")
    public String getClienteid() {
        return clienteid;}
        
    public void setClienteid(String clienteid) {
        this.clienteid = clienteid;
    }
    @DynamoDbAttribute("dataCriacao")
    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }
    
    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
    @DynamoDbAttribute("dataAtualizacao")
    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }
    
    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }
    @DynamoDbAttribute("dataInativacao")
    public LocalDateTime getDataInativacao() {
        return dataInativacao;
    }
    
    public void setDataInativacao(LocalDateTime dataInativacao) {
        this.dataInativacao = dataInativacao;
    }
    @DynamoDbAttribute("ativa")
    public boolean isAtiva() {
        return ativa;
    }
    
    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
