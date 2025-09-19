package br.com.casePix.adapters.in.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClienteResponse {
    private UUID id;
    private String nome;
    private String sobrenome;
    private String documento;
    private String tipoPessoa;
    private String tipoConta;
    private String agencia;
    private String conta;
    private LocalDateTime dataCriacao;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<ChavePixResponse> chavesPix;
}
