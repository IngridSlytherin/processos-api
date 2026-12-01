package br.com.ingrid.processos.service;

import br.com.ingrid.processos.dto.MovimentacaoRequest;
import br.com.ingrid.processos.dto.ProcessoRequest;
import br.com.ingrid.processos.dto.ProcessoResponse;
import br.com.ingrid.processos.exception.RecursoNaoEncontradoException;
import br.com.ingrid.processos.exception.RegraNegocioException;
import br.com.ingrid.processos.model.Processo;
import br.com.ingrid.processos.model.StatusProcesso;
import br.com.ingrid.processos.repository.ProcessoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Camada de regra de negócio.
 * O repository chega pelo construtor: injeção de dependência feita pelo Spring.
 */
@Service
public class ProcessoService {

    private final ProcessoRepository repository;

    public ProcessoService(ProcessoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProcessoResponse criar(ProcessoRequest dados) {
        if (repository.existsByNumero(dados.numero())) {
            throw new RegraNegocioException("Já existe um processo com o número " + dados.numero());
        }
        Processo processo = new Processo(dados.numero(), dados.classe(), dados.assunto(), dados.dataDistribuicao());
        processo.adicionarMovimentacao("Processo distribuído");
        return ProcessoResponse.de(repository.save(processo));
    }

    @Transactional(readOnly = true)
    public ProcessoResponse buscar(Long id) {
        return ProcessoResponse.de(buscarEntidade(id));
    }

    /**
     * Lista os processos, opcionalmente filtrando pelo status,
     * do mais recente para o mais antigo (Stream + Comparator).
     */
    @Transactional(readOnly = true)
    public List<ProcessoResponse> listar(StatusProcesso status) {
        List<Processo> processos = (status == null) ? repository.findAll() : repository.findByStatus(status);
        return processos.stream()
                .sorted(Comparator.comparing(Processo::getDataDistribuicao).reversed())
                .map(ProcessoResponse::de)
                .toList();
    }

    @Transactional
    public ProcessoResponse movimentar(Long id, MovimentacaoRequest dados) {
        Processo processo = buscarEntidade(id);
        processo.adicionarMovimentacao(dados.descricao());
        // Dentro da transação o JPA já gravaria sozinho (dirty checking);
        // o saveAndFlush força o INSERT agora para a movimentação nova voltar com id.
        return ProcessoResponse.de(repository.saveAndFlush(processo));
    }

    @Transactional
    public ProcessoResponse arquivar(Long id) {
        Processo processo = buscarEntidade(id);
        processo.arquivar();
        return ProcessoResponse.de(repository.saveAndFlush(processo));
    }

    private Processo buscarEntidade(Long id) {
        return repository.buscarComMovimentacoes(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Processo " + id + " não encontrado"));
    }
}
