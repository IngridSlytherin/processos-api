package br.com.ingrid.processos.repository;

import br.com.ingrid.processos.model.Processo;
import br.com.ingrid.processos.model.StatusProcesso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA gera a implementação sozinho.
 * findAll, findById, save e delete já vêm prontos do JpaRepository.
 */
public interface ProcessoRepository extends JpaRepository<Processo, Long> {

    // Consulta derivada do nome do método: WHERE numero = ?
    boolean existsByNumero(String numero);

    List<Processo> findByStatus(StatusProcesso status);

    // JPQL consulta ENTIDADES. O JOIN FETCH evita o problema N+1.
    @Query("SELECT DISTINCT p FROM Processo p LEFT JOIN FETCH p.movimentacoes WHERE p.id = :id")
    Optional<Processo> buscarComMovimentacoes(Long id);
}
