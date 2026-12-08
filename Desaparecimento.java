import java.time.LocalDateTime;

public class Desaparecimento extends Movimento {
    private static final long serialVersionUID = 1L;
    private String motivo;

    public Desaparecimento(Filme filme, LocalDateTime data, String motivo) {
        super(filme, data);
        this.motivo = motivo;
    }

    public String getMotivo() { return motivo; }

    public String toString() {
        return super.toString() + " | Desaparecido: " + motivo;
    }
}
