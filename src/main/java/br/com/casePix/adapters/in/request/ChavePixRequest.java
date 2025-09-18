package br.com.casePix.adapters.in.request;

import br.com.casePix.domain.enums.TipoChaveEnum;
import br.com.casePix.validation.ClienteIdObrigatorio;
import br.com.casePix.validation.ValorChaveValido;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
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
@ValorChaveValido
public class ChavePixRequest {
    
    private UUID id;
    
    @NotNull(message = "Tipo da chave é obrigatório")
    private String tipoChave;
    
    @NotBlank(message = "Valor da chave é obrigatório")
    private String valorChave;
    
    @JsonProperty("clienteId")
    private UUID clienteId;
    
    // Método para verificar se é uma chave criada junto com o cliente
    public boolean isCriadaComCliente() {
        return this.clienteId == null;
    }
    
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private LocalDateTime dataInativacao;
    private boolean ativa;
    
    // Método auxiliar para obter o enum do tipo de chave
    public TipoChaveEnum getTipoChaveEnum() {
        try {
            return TipoChaveEnum.valueOf(this.tipoChave.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
