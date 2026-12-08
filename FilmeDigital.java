public class FilmeDigital extends Filme {
    private static final long serialVersionUID = 1L;
    public static final String[] PLATAFORMAS = {"Netflix", "Disney+", "HBO", "Prime Video", "Apple TV"};

    private String plataforma;

    public FilmeDigital(int codigo, String titulo, String realizador, int ano, int duracao,
                        double classificacao, String plataforma) throws DadosInvalidosException {
        super(codigo, titulo, realizador, ano, duracao, classificacao);
        setPlataforma(plataforma);
    }

    // construtor de copia (T06)
    public FilmeDigital(FilmeDigital f) {
        super(f);
        this.plataforma = f.plataforma;
    }

    // um filme digital nao se empresta nem se vende
    public boolean podeEmprestar() {
        return false;
    }

    public String getPlataforma() { return plataforma; }

    public void setPlataforma(String plataforma) throws DadosInvalidosException {
        if (!existeEm(PLATAFORMAS, plataforma)) {
            throw new DadosInvalidosException("Plataforma inválida: " + plataforma);
        }
        this.plataforma = plataforma;
    }

    public String toString() {
        return super.toString() + "\n   Digital | " + plataforma;
    }

    public boolean equals(Object obj) {
        if (obj != null && this.getClass() == obj.getClass()) {
            FilmeDigital f = (FilmeDigital) obj;
            return super.equals(f) && this.plataforma.equals(f.plataforma);
        }
        return false;
    }

    public Object clone() {
        return new FilmeDigital(this);
    }
}
