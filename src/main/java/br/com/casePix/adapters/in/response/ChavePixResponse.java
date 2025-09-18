package br.com.casePix.adapters.in.response;

import br.com.casePix.domain.enums.TipoChaveEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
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
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChavePixResponse {
    private UUID id;
    private TipoChaveEnum tipoChave;
    private String valorChave;
    private UUID clienteid;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private LocalDateTime dataInativacao;
    
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    private boolean ativa;
}
