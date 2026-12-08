import java.io.*;

// Onde esta um filme fisico: numa estante (quarto ou sala, prateleira 1 a 8) ou noutro sitio escrito a mao.
// Nao tem setters: para mudar o filme de sitio cria-se uma Localizacao nova (filme.setLocalizacao).
public class Localizacao implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String[] ESTANTES = {"Quarto", "Sala"};
    public static final int MAX_PRATELEIRA = 8;

    private String sitio;       // "Quarto" / "Sala", ou o outro sitio escrito
    private int prateleira;     // 1 a 8 nas estantes; 0 = outro sitio

    // numa estante
    public Localizacao(String estante, int prateleira) throws DadosInvalidosException {
        if (!Filme.existeEm(ESTANTES, estante)) {
            throw new DadosInvalidosException("Estante inválida: " + estante);
        }
        if (prateleira < 1 || prateleira > MAX_PRATELEIRA) {
            throw new DadosInvalidosException("A prateleira tem de ser de 1 a " + MAX_PRATELEIRA);
        }
        this.sitio = estante;
        this.prateleira = prateleira;
    }

    // noutro sitio
    public Localizacao(String outroSitio) throws DadosInvalidosException {
        if (outroSitio.equals("")) {
            throw new DadosInvalidosException("Escreva onde está o filme");
        }
        this.sitio = outroSitio;
        this.prateleira = 0;
    }

    public String getSitio()        { return sitio; }
    public int getPrateleira()      { return prateleira; }
    public boolean isNaEstante()    { return prateleira != 0; }

    public String toString() {
        if (isNaEstante()) {
            return "Estante (" + sitio + "), prateleira " + prateleira;
        }
        return sitio;
    }

    public boolean equals(Object obj) {
        boolean iguais = false;
        if (obj != null && this.getClass() == obj.getClass()) {
            Localizacao l = (Localizacao) obj;
            iguais = this.sitio.equals(l.sitio) && this.prateleira == l.prateleira;
        }
        return iguais;
    }

    // construtor de copia (T06): o clone nao precisa de voltar a validar
    public Localizacao(Localizacao l) {
        this.sitio = l.sitio;
        this.prateleira = l.prateleira;
    }

    public Object clone() {
        return new Localizacao(this);
    }
}
