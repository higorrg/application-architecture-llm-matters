package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ErroDeNegocio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class Emprestimo {

    public static final int PRAZO_DIAS = 14;
    public static final BigDecimal MULTA_POR_DIA_DE_ATRASO = new BigDecimal("2.00");
    public static final BigDecimal TETO_MULTA = new BigDecimal("20.00");

    private final Long id;
    private final Long livroId;
    private final Long membroId;
    private final LocalDate dataEmprestimo;
    private final LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private BigDecimal multa;
    private boolean multaPaga;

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

    public static Emprestimo novo(Long livroId, Long membroId, LocalDate hoje) {
        return new Emprestimo(null, livroId, membroId, hoje, hoje.plusDays(PRAZO_DIAS), null, null, false);
    }

    public static Emprestimo reconstituir(Long id, Long livroId, Long membroId, LocalDate dataEmprestimo,
                                          LocalDate dataPrevistaDevolucao, LocalDate dataDevolucao,
                                          BigDecimal multa, boolean multaPaga) {
        return new Emprestimo(id, livroId, membroId, dataEmprestimo, dataPrevistaDevolucao,
                dataDevolucao, multa, multaPaga);
    }

    public boolean estaAtivo() {
        return dataDevolucao == null;
    }

    /** Regra 3: ativo e com data de hoje posterior à data prevista. */
    public boolean estaAtrasadoEm(LocalDate hoje) {
        return estaAtivo() && hoje.isAfter(dataPrevistaDevolucao);
    }

    /** Regras 4 e 5: registra a devolução e calcula a multa (R$ 2,00 por dia de atraso, teto de R$ 20,00). */
    public void registrarDevolucao(LocalDate hoje) {
        if (!estaAtivo()) {
            throw ErroDeNegocio.conflito("O empréstimo " + id + " já foi devolvido.");
        }
        this.dataDevolucao = hoje;
        this.multa = calcularMulta(hoje);
    }

    /** Regra 6: multa positiva e ainda não paga. */
    public boolean possuiMultaPendente() {
        return multa != null && multa.signum() > 0 && !multaPaga;
    }

    /** Regra 7: quita a multa e devolve o valor quitado. */
    public BigDecimal quitarMulta() {
        multaPaga = true;
        return multa;
    }

    private BigDecimal calcularMulta(LocalDate devolucao) {
        long diasDeAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, devolucao));
        BigDecimal multa = MULTA_POR_DIA_DE_ATRASO.multiply(BigDecimal.valueOf(diasDeAtraso)).setScale(2);
        return multa.min(TETO_MULTA);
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
