import java.time.LocalDateTime;

public class Aquisicao extends Movimento {
    private static final long serialVersionUID = 1L;
    private double preco;       // 0 = oferta
    private String origem;      // loja, site, quem ofereceu...

    public Aquisicao(Filme filme, LocalDateTime data, double preco, String origem) throws DadosInvalidosException {
        super(filme, data);
        if (preco < 0) {
            throw new DadosInvalidosException("O preço não pode ser negativo");
        }
        this.preco = preco;
        this.origem = origem;
    }

    public double getPreco()     { return preco; }
    public String getOrigem()    { return origem; }
    public boolean isOferta()    { return preco == 0; }

    public String toString() {
        String s = super.toString() + " | Aquisição: ";
        if (isOferta()) {
            s = s + "oferta";
        } else {
            s = s + preco + " €";
        }
        return s + " (" + origem + ")";
    }
}
