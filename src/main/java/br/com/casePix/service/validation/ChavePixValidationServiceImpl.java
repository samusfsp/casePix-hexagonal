package br.com.casePix.service.validation;

import br.com.casePix.domain.Cliente;
import br.com.casePix.exception.LimiteChavesExcedidoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChavePixValidationServiceImpl implements ChavePixValidationService {

    private static final int LIMITE_CHAVES_PF = 5;
    private static final int LIMITE_CHAVES_PJ = 20;
    
    private final ChavePixValidationRepository validationRepository;

    @Override
    public void validarLimiteChavesPix(Cliente cliente) {
        if (cliente == null || cliente.getId() == null) {
            throw new IllegalArgumentException("Cliente inválido");
        }
        
        String tipoPessoa = cliente.getTipoPessoa();
        if (tipoPessoa == null) {
            throw new IllegalArgumentException("Tipo de pessoa não informado");
        }
        
        boolean isPF = isPessoaFisica(cliente);
        boolean isPJ = isPessoaJuridica(cliente);
        
        if (!isPF && !isPJ) {
            throw new IllegalArgumentException("Tipo de pessoa inválido: " + tipoPessoa);
        }
        
        int limiteChaves = isPF ? LIMITE_CHAVES_PF : LIMITE_CHAVES_PJ;
        String descricaoTipoPessoa = isPF ? "pessoa física" : "pessoa jurídica";
        
        // Busca todas as chaves ativas do cliente
        var chavesAtivas = validationRepository.findAtivasByClienteId(cliente.getId());
        
        // Se já tiver atingido o limite de chaves ativas, lança exceção
        if (chavesAtivas.size() >= limiteChaves) {
            throw new LimiteChavesExcedidoException(
                String.format("Limite de %d chaves PIX ativas para %s atingido para o cliente %s", 
                limiteChaves, descricaoTipoPessoa, cliente.getId())
            );
        }
    }
    
    private boolean isPessoaFisica(Cliente cliente) {
        return "FISICA".equalsIgnoreCase(cliente.getTipoPessoa());
    }
    
    private boolean isPessoaJuridica(Cliente cliente) {
        return "JURIDICA".equalsIgnoreCase(cliente.getTipoPessoa());
    }
}
