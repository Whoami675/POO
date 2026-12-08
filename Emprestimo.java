import java.time.LocalDateTime;

public class Emprestimo extends Movimento {
    private static final long serialVersionUID = 1L;
    private Amigo amigo;
    private LocalDateTime dataPrevista;
    private LocalDateTime dataDevolucao;     // null = ainda emprestado

    public Emprestimo(Filme filme, LocalDateTime data, Amigo amigo, LocalDateTime dataPrevista)
                      throws DadosInvalidosException {
        super(filme, data);
        if (dataPrevista.isBefore(data)) {
            throw new DadosInvalidosException("A data prevista de devolução é anterior ao empréstimo");
        }
        this.amigo = amigo;
        this.dataPrevista = dataPrevista;
        this.dataDevolucao = null;
    }

    public Amigo getAmigo()                   { return amigo; }
    public LocalDateTime getDataPrevista()    { return dataPrevista; }
    public LocalDateTime getDataDevolucao()   { return dataDevolucao; }

    public boolean isAtivo() {
        return dataDevolucao == null;
    }

    public boolean isAtrasado() {
        return isAtivo() && LocalDateTime.now().isAfter(dataPrevista);
    }

    public void registarDevolucao(LocalDateTime data) throws DadosInvalidosException {
        if (data.isBefore(getData())) {
            throw new DadosInvalidosException("A devolução não pode ser antes do empréstimo");
        }
        this.dataDevolucao = data;
    }

    public String toString() {
        String s = super.toString() + " | Empréstimo a " + amigo.getAlcunha() + ", até " + dataPrevista;
        if (isAtivo()) {
            s = s + " | por devolver";
            if (isAtrasado()) {
                s = s + " (ATRASADO)";
            }
        } else {
            s = s + " | devolvido a " + dataDevolucao;
        }
        return s;
    }
}
