public class FilmeFisico extends Filme {
    private static final long serialVersionUID = 1L;
    public static final String[] FORMATOS = {"DVD", "Blu-ray", "4K UHD", "VHS"};

    private String formato;
    private Localizacao localizacao;     // composicao (T04): um filme fisico tem uma localizacao

    public FilmeFisico(int codigo, String titulo, String realizador, int ano, int duracao,
                       double classificacao, String formato, Localizacao localizacao)
                       throws DadosInvalidosException {
        super(codigo, titulo, realizador, ano, duracao, classificacao);
        setFormato(formato);
        setLocalizacao(localizacao);
    }

    // construtor de copia (T06, como o EE)
    public FilmeFisico(FilmeFisico f) {
        super(f);
        this.formato = f.formato;
        this.localizacao = (Localizacao) f.localizacao.clone();
    }

    public boolean podeEmprestar() {
        return true;
    }

    public String getFormato()               { return formato; }
    public Localizacao getLocalizacao()      { return localizacao; }

    public void setFormato(String formato) throws DadosInvalidosException {
        if (!existeEm(FORMATOS, formato)) {
            throw new DadosInvalidosException("Formato inválido: " + formato);
        }
        this.formato = formato;
    }

    // guarda uma copia: mudar a localizacao de fora nao muda o filme (aliasing)
    public void setLocalizacao(Localizacao localizacao) {
        this.localizacao = (Localizacao) localizacao.clone();
    }

    public String toString() {
        return super.toString() + "\n   " + formato + " | " + localizacao;
    }

    public boolean equals(Object obj) {
        if (obj != null && this.getClass() == obj.getClass()) {
            FilmeFisico f = (FilmeFisico) obj;
            return super.equals(f) && this.formato.equals(f.formato)
                   && this.localizacao.equals(f.localizacao);
        }
        return false;
    }

    public Object clone() {
        return new FilmeFisico(this);
    }
}
