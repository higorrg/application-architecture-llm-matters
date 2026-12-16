package br.edu.biblioteca.domain.emprestimo;

import br.edu.biblioteca.domain.excecao.ConflitoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Empréstimo de um livro por um membro. Imutável: as operações devolvem uma nova instância. */
public final class Emprestimo {

    public static final int PRAZO_DEVOLUCAO_DIAS = 14;
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("2.00");
    public static final BigDecimal TETO_MULTA = new BigDecimal("20.00");

    private final Long id;
    private final Long livroId;
    private final Long membroId;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private final LocalDate dataDevolucao;
    private final BigDecimal multa;
    private final boolean multaPaga;

    private Emprestimo(Long id, Long livroId, Long membroId, LocalDate dataEmprestimo,
                       LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                       BigDecimal multa, boolean multaPaga) {
        this.id = id;
        this.livroId = livroId;
        this.membroId = membroId;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataDevolucao = dataDevolucao;
        this.multa = multa;
        this.multaPaga = multaPaga;
    }

    public static Emprestimo abrir(Long livroId, Long membroId, LocalDate hoje) {
        return new Emprestimo(null, livroId, membroId, hoje,
                hoje.plusDays(PRAZO_DEVOLUCAO_DIAS), null, null, false);
    }

    public static Emprestimo reconstituir(Long id, Long livroId, Long membroId, LocalDate dataEmprestimo,
                                          LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                                          BigDecimal multa, boolean multaPaga) {
        return new Emprestimo(id, livroId, membroId, dataEmprestimo,
                dataPrevistaDevolucao, dataDevolucao, multa, multaPaga);
    }

    public boolean estaAtivo() {
        return dataDevolucao == null;
    }

    /** Regra 3: um empréstimo ativo é atrasado quando hoje é posterior à data prevista. */
    public boolean estaAtrasadoEm(LocalDate hoje) {
        return estaAtivo() && hoje.isAfter(dataPrevistaDevolucao);
    }

    /** Regra 5: R$ 2,00 por dia de atraso, com teto de R$ 20,00; devolução no prazo gera multa zero. */
    public Emprestimo devolver(LocalDate hoje) {
        if (!estaAtivo()) {
            throw new ConflitoException("Empréstimo já foi devolvido");
        }
        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, hoje));
        BigDecimal valorMulta = MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso))
                .min(TETO_MULTA)
                .setScale(2);
        return new Emprestimo(id, livroId, membroId, dataEmprestimo,
                dataPrevistaDevolucao, hoje, valorMulta, multaPaga);
    }

    public boolean possuiMultaPendente() {
        return multa != null && multa.signum() > 0 && !multaPaga;
    }

    public BigDecimal valorMultaPendente() {
        return possuiMultaPendente() ? multa : BigDecimal.ZERO.setScale(2);
    }

    /** Regra 7: quitação da multa deste empréstimo. */
    public Emprestimo quitarMulta() {
        return new Emprestimo(id, livroId, membroId, dataEmprestimo,
                dataPrevistaDevolucao, dataDevolucao, multa, true);
    }

    public Long getId() {
        return id;
    }

    public Long getLivroId() {
        return livroId;
    }

    public Long getMembroId() {
        return membroId;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public BigDecimal getMulta() {
        return multa;
    }

    public boolean isMultaPaga() {
        return multaPaga;
    }
}
