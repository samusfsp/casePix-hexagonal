package br.com.casePix.domain;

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
public class Cliente {


        private UUID id;
        private String nome;
        private String sobrenome;
        private String documento;
        private String tipoPessoa;
        private String tipoConta;
        private String agencia;
        private String conta;
        private LocalDateTime dataCriacao;
        private List<ChavePix> chavesPix;

}