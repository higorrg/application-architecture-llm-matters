package br.edu.biblioteca.domain.model;

import br.edu.biblioteca.domain.exception.ConflitoException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Empréstimo de um livro a um membro.
 */
public final class Emprestimo {

    public static final int PRAZO_DIAS = 14;
    public static final int LIMITE_ATIVOS_POR_MEMBRO = 3;
    public static final BigDecimal MULTA_POR_DIA_ATRASO = new BigDecimal("2.00");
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

    public static Emprestimo abrir(Long livroId, Long membroId, LocalDate hoje) {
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

    /** Regra 3: empréstimo ativo com prazo vencido em relação a {@code hoje}. */
    public boolean estaAtrasadoEm(LocalDate hoje) {
        return estaAtivo() && hoje.isAfter(dataPrevistaDevolucao);
    }

    /** Registra a devolução e calcula a multa (regra 5). */
    public void devolver(LocalDate hoje) {
        if (!estaAtivo()) {
            throw new ConflitoException("O empréstimo já foi devolvido");
        }
        this.dataDevolucao = hoje;
        this.multa = calcularMulta(hoje);
        this.multaPaga = false;
    }

    private BigDecimal calcularMulta(LocalDate dataDaDevolucao) {
        long diasDeAtraso = ChronoUnit.DAYS.between(dataPrevistaDevolucao, dataDaDevolucao);
        if (diasDeAtraso <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return MULTA_POR_DIA_ATRASO.multiply(BigDecimal.valueOf(diasDeAtraso)).min(TETO_MULTA);
    }

    public boolean temMultaPendente() {
        return multa != null && multa.signum() > 0 && !multaPaga;
    }

    /** Quita a multa pendente e devolve o valor pago (zero se não houver pendência). */
    public BigDecimal pagarMulta() {
        if (!temMultaPendente()) {
            return BigDecimal.ZERO.setScale(2);
        }
        multaPaga = true;
        return multa;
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
