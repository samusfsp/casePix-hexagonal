package br.com.casePix.adapters.in.request;

//import br.com.casePix.validation.ValorChaveValido;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClienteRequest {
    private UUID id;

    @JsonProperty("nomeCorrentista")
    @Size(max = 30, message = "Nome do correntista deve ter no máximo 30 caracteres")
    @NotBlank(message = "Nome do correntista é obrigatório")
    private String nome;

    @JsonProperty("sobreNomeCorrentista")
    @Size(max = 45, message = "Sobrenome do correntista deve ter no máximo 45 caracteres")
    @NotBlank(message = "Sobrenome do correntista é obrigatório")
    private String sobrenome;

    @JsonProperty("cpf/cnpj")
    @Pattern(regexp = "^\\d{11,14}$", 
            message = "CPF/CNPJ deve conter apenas números, com 11 dígitos para CPF e 14 dígitos para CNPJ")
    @NotBlank(message = "CPF/CNPJ é obrigatório")
    private String documento;

    @Pattern(regexp = "(?i)(fisica|juridica)", 
            message = "Tipo de pessoa inválido. Valores permitidos: fisica, juridica")
    @NotBlank(message = "Tipo de pessoa é obrigatório")
    private String tipoPessoa;

    @Pattern(regexp = "(?i)(corrente|poupanca)", 
            message = "Tipo de conta inválido. Valores permitidos: corrente, poupanca")
    @NotBlank(message = "Tipo de conta é obrigatório")
    private String tipoConta;

    @Pattern(regexp = "^\\d{4}$",
            message = "Número da agência deve ter exatamente 4 dígitos numéricos")
    @NotBlank(message = "Número da agência é obrigatório")
    @JsonProperty("numeroAgencia")
    private String agencia;
    @JsonProperty("numeroConta")
    @Pattern(regexp = "^\\d{6,8}$",
            message = "Número da conta deve ter entre 6 e 8 dígitos numéricos")
    @NotBlank(message = "Número da conta é obrigatório")
    private String conta;

    private LocalDateTime dataCriacao;
    
    @Valid
    @JsonProperty("chavePix")
    private ChavePixRequest chavePix;
}

