import java.time.LocalDateTime;

public class Venda extends Movimento {
    private static final long serialVersionUID = 1L;
    private double preco;
    private String comprador;    // texto livre: amigo, eBay, Vinted...

    public Venda(Filme filme, LocalDateTime data, double preco, String comprador) throws DadosInvalidosException {
        super(filme, data);
        if (preco < 0) {
            throw new DadosInvalidosException("O preço não pode ser negativo");
        }
        if (comprador.equals("")) {
            throw new DadosInvalidosException("Indique quem comprou");
        }
        this.preco = preco;
        this.comprador = comprador;
    }

    public double getPreco()       { return preco; }
    public String getComprador()   { return comprador; }

    public String toString() {
        return super.toString() + " | Venda: " + preco + " € a " + comprador;
    }
}
