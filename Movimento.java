import java.io.*;
import java.time.LocalDateTime;

public abstract class Movimento implements Serializable {
    private static final long serialVersionUID = 1L;
    private Filme filme;            // o MESMO objeto do catalogo (nao e copia): assim o historico segue o filme
    private LocalDateTime data;

    public Movimento(Filme filme, LocalDateTime data) {
        this.filme = filme;
        this.data = data;
    }

    public Filme getFilme()          { return filme; }
    public LocalDateTime getData()   { return data; }

    public String toString() {
        return data + " | " + filme.getTitulo() + " [" + filme.getCodigo() + "]";
    }
}
