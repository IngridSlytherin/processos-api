package br.com.ingrid.processos.dto;

import br.com.ingrid.processos.model.Movimentacao;
import br.com.ingrid.processos.model.Processo;
import br.com.ingrid.processos.model.StatusProcesso;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de saída: o que a API devolve. Evita expor a entidade JPA diretamente.
 */
public record ProcessoResponse(
        Long id,
        String numero,
        String classe,
        String assunto,
        StatusProcesso status,
        LocalDate dataDistribuicao,
        List<MovimentacaoResponse> movimentacoes
) {

    public record MovimentacaoResponse(Long id, String descricao, LocalDateTime dataHora) {
        static MovimentacaoResponse de(Movimentacao m) {
            return new MovimentacaoResponse(m.getId(), m.getDescricao(), m.getDataHora());
        }
    }

    /** Converte a entidade em DTO usando Stream e method reference (Java 8+). */
    public static ProcessoResponse de(Processo p) {
        List<MovimentacaoResponse> movs = p.getMovimentacoes().stream()
                .map(MovimentacaoResponse::de)
                .toList();
        return new ProcessoResponse(p.getId(), p.getNumero(), p.getClasse(), p.getAssunto(),
                p.getStatus(), p.getDataDistribuicao(), movs);
    }
}
