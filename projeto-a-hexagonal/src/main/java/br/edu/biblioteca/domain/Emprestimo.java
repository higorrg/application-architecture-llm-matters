package br.edu.biblioteca.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class Emprestimo {

    /** Regra 2 */
    public static final int LIMITE_ATIVOS_POR_MEMBRO = 3;
    /** Prazo de devolução em dias */
    public static final int PRAZO_DIAS = 14;
    /** Regra 5: multa por dia de atraso, com teto por empréstimo */
    public static final BigDecimal MULTA_POR_DIA = new BigDecimal("2.00");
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
        if (livroId == null || membroId == null) {
            throw ErroNegocio.invalido("dados inválidos");
        }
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

    public boolean estaAtrasadoEm(LocalDate hoje) {
        return estaAtivo() && hoje.isAfter(dataPrevistaDevolucao);
    }

    /** Regras 2, 3 e 6 sobre o histórico de empréstimos de um membro. */
    public static void validarNovoEmprestimo(List<Emprestimo> ativosDoMembro,
                                             List<Emprestimo> comMultaPendenteDoMembro,
                                             LocalDate hoje) {
        if (ativosDoMembro.size() >= LIMITE_ATIVOS_POR_MEMBRO) {
            throw ErroNegocio.conflito("membro atingiu o limite de 3 empréstimos ativos");
        }
        if (ativosDoMembro.stream().anyMatch(e -> e.estaAtrasadoEm(hoje))) {
            throw ErroNegocio.conflito("membro possui empréstimo em atraso");
        }
        if (!comMultaPendenteDoMembro.isEmpty()) {
            throw ErroNegocio.conflito("membro possui multa pendente");
        }
    }

    /** Regras 4 e 5: registra a devolução e calcula a multa. */
    public void devolver(LocalDate hoje) {
        if (!estaAtivo()) {
            throw ErroNegocio.conflito("empréstimo já devolvido");
        }
        this.dataDevolucao = hoje;
        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(dataPrevistaDevolucao, hoje));
        this.multa = MULTA_POR_DIA.multiply(BigDecimal.valueOf(diasAtraso)).min(TETO_MULTA);
    }

    /** Regra 6: multa pendente é multa calculada e ainda não paga. */
    public BigDecimal multaPendente() {
        if (multa == null || multa.signum() <= 0 || multaPaga) {
            return BigDecimal.ZERO;
        }
        return multa;
    }

    public boolean temMultaPendente() {
        return multaPendente().signum() > 0;
    }

    public void pagarMulta() {
        this.multaPaga = true;
    }

    public Long getId() { return id; }
    public Long getLivroId() { return livroId; }
    public Long getMembroId() { return membroId; }
    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public BigDecimal getMulta() { return multa; }
    public boolean isMultaPaga() { return multaPaga; }
}
