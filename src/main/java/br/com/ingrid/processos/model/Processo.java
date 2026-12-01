package br.com.ingrid.processos.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA: cada instância é uma linha da tabela "processo".
 * Um processo tem várias movimentações (relacionamento 1:N).
 */
@Entity
@Table(name = "processo")
public class Processo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String numero;

    @Column(nullable = false, length = 100)
    private String classe;

    @Column(length = 255)
    private String assunto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusProcesso status = StatusProcesso.ATIVO;

    @Column(nullable = false)
    private LocalDate dataDistribuicao;

    // mappedBy: quem guarda a chave estrangeira é a Movimentacao
    @OneToMany(mappedBy = "processo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dataHora ASC")
    private List<Movimentacao> movimentacoes = new ArrayList<>();

    protected Processo() {
        // construtor vazio exigido pelo JPA
    }

    public Processo(String numero, String classe, String assunto, LocalDate dataDistribuicao) {
        this.numero = numero;
        this.classe = classe;
        this.assunto = assunto;
        this.dataDistribuicao = dataDistribuicao;
    }

    /** Regra de negócio dentro da entidade (encapsulamento). */
    public void arquivar() {
        if (status == StatusProcesso.ARQUIVADO) {
            throw new IllegalStateException("Processo " + numero + " já está arquivado");
        }
        adicionarMovimentacao("Processo arquivado");
        this.status = StatusProcesso.ARQUIVADO;
    }

    public Movimentacao adicionarMovimentacao(String descricao) {
        if (status == StatusProcesso.ARQUIVADO) {
            throw new IllegalStateException("Não é possível movimentar um processo arquivado");
        }
        Movimentacao movimentacao = new Movimentacao(this, descricao);
        movimentacoes.add(movimentacao);
        return movimentacao;
    }

    public boolean isAtivo() {
        return status == StatusProcesso.ATIVO;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public String getClasse() {
        return classe;
    }

    public String getAssunto() {
        return assunto;
    }

    public StatusProcesso getStatus() {
        return status;
    }

    public LocalDate getDataDistribuicao() {
        return dataDistribuicao;
    }

    public List<Movimentacao> getMovimentacoes() {
        return movimentacoes;
    }
}
