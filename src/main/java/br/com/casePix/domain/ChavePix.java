package br.com.casePix.domain;

import br.com.casePix.domain.enums.TipoChaveEnum;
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
public class ChavePix {

    private UUID id;
    private TipoChaveEnum tipoChave;
    private String valorChave;
    private Cliente clienteid;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataAtualizacao;
    private LocalDateTime dataInativacao;
    private boolean ativa;
}
