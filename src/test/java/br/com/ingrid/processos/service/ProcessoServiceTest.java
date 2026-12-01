package br.com.ingrid.processos.service;

import br.com.ingrid.processos.dto.ProcessoRequest;
import br.com.ingrid.processos.dto.ProcessoResponse;
import br.com.ingrid.processos.exception.RecursoNaoEncontradoException;
import br.com.ingrid.processos.exception.RegraNegocioException;
import br.com.ingrid.processos.model.Processo;
import br.com.ingrid.processos.model.StatusProcesso;
import br.com.ingrid.processos.repository.ProcessoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes de UNIDADE: testam só o service. O repository é um mock (objeto falso),
 * então nenhum banco é usado.
 */
@ExtendWith(MockitoExtension.class)
class ProcessoServiceTest {

    @Mock
    private ProcessoRepository repository;

    @InjectMocks
    private ProcessoService service;

    private final ProcessoRequest request =
            new ProcessoRequest("0001234-56.2026.8.26.0100", "Cível", "Cobrança", LocalDate.of(2026, 3, 10));

    @Test
    @DisplayName("Cria o processo já com a movimentação de distribuição")
    void criaProcesso() {
        when(repository.existsByNumero(request.numero())).thenReturn(false);
        when(repository.save(any(Processo.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        ProcessoResponse criado = service.criar(request);

        assertEquals(StatusProcesso.ATIVO, criado.status());
        assertEquals(1, criado.movimentacoes().size());
        assertEquals("Processo distribuído", criado.movimentacoes().get(0).descricao());
    }

    @Test
    @DisplayName("Não deixa cadastrar dois processos com o mesmo número")
    void rejeitaNumeroDuplicado() {
        when(repository.existsByNumero(request.numero())).thenReturn(true);

        assertThrows(RegraNegocioException.class, () -> service.criar(request));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Lança 'não encontrado' para um id que não existe")
    void processoInexistente() {
        when(repository.buscarComMovimentacoes(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscar(99L));
    }

    @Test
    @DisplayName("Lista do processo mais recente para o mais antigo")
    void listaOrdenadaPorData() {
        Processo antigo = new Processo("1", "Cível", null, LocalDate.of(2025, 1, 1));
        Processo recente = new Processo("2", "Criminal", null, LocalDate.of(2026, 1, 1));
        when(repository.findAll()).thenReturn(List.of(antigo, recente));

        List<ProcessoResponse> lista = service.listar(null);

        assertEquals(List.of("2", "1"), lista.stream().map(ProcessoResponse::numero).toList());
    }

    @Test
    @DisplayName("Não arquiva duas vezes o mesmo processo")
    void naoArquivaDuasVezes() {
        Processo processo = new Processo("1", "Cível", null, LocalDate.of(2026, 1, 1));
        processo.arquivar();
        when(repository.buscarComMovimentacoes(1L)).thenReturn(Optional.of(processo));

        assertThrows(IllegalStateException.class, () -> service.arquivar(1L));
    }
}
