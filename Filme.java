import java.io.*;
import java.util.ArrayList;

public abstract class Filme implements Serializable {
    private static final long serialVersionUID = 1L;
    // listas fixas (constantes de classe)
    public static final String[] GENEROS = {"Ação", "Aventura", "Animação", "Biografia", "Comédia",
        "Crime", "Documentário", "Drama", "Família", "Fantasia", "Film-Noir", "História", "Terror",
        "Música", "Musical", "Mistério", "Romance", "Ficção Científica", "Desporto", "Thriller",
        "Guerra", "Western"};
    public static final int MAX_GENEROS = 4;

    // estados possiveis: so a ColecaoFilmes os muda (F5)
    public static final String DISPONIVEL = "Disponível";
    public static final String EMPRESTADO = "Emprestado";
    public static final String VENDIDO = "Vendido";
    public static final String DESAPARECIDO = "Desaparecido";
    public static final String[] ESTADOS = {DISPONIVEL, EMPRESTADO, VENDIDO, DESAPARECIDO};

    private int codigo;                // dado pela ColecaoFilmes
    private String titulo;
    private String realizador;
    private int ano;
    private int duracao;               // minutos
    private double classificacao;      // 1.0 a 10.0 (IMDb)
    private String idioma;
    private int idadeMinima;           // 0 = todos os publicos
    private String notasPessoais;
    private String estado;
    private String saga;               // "" = nao pertence a uma saga
    private int numeroNaSaga;          // 0 = sem saga
    private ArrayList<String> generos;
    private ArrayList<String> atores;
    private ArrayList<String> legendas;

    // so com os dados principais; o resto comeca "vazio" e muda-se com os setters
    public Filme(int codigo, String titulo, String realizador, int ano, int duracao,
                 double classificacao) throws DadosInvalidosException {
        this.codigo = codigo;
        this.titulo = titulo;
        this.realizador = realizador;
        setAno(ano);                   // os setters validam
        setDuracao(duracao);
        setClassificacao(classificacao);
        this.idioma = "";
        this.idadeMinima = 0;
        this.notasPessoais = "";
        this.estado = DISPONIVEL;
        this.saga = "";
        this.numeroNaSaga = 0;
        this.generos = new ArrayList<String>();
        this.atores = new ArrayList<String>();
        this.legendas = new ArrayList<String>();
    }

    // construtor de copia (T06): usado pelo clone das subclasses; nao valida, o original ja e valido
    public Filme(Filme f) {
        this.codigo = f.codigo;
        this.titulo = f.titulo;
        this.realizador = f.realizador;
        this.ano = f.ano;
        this.duracao = f.duracao;
        this.classificacao = f.classificacao;
        this.idioma = f.idioma;
        this.idadeMinima = f.idadeMinima;
        this.notasPessoais = f.notasPessoais;
        this.estado = f.estado;
        this.saga = f.saga;
        this.numeroNaSaga = f.numeroNaSaga;
        this.generos = (ArrayList<String>) f.generos.clone();
        this.atores = (ArrayList<String>) f.atores.clone();
        this.legendas = (ArrayList<String>) f.legendas.clone();
    }

    // cada subclasse responde a sua maneira (polimorfismo)
    public abstract boolean podeEmprestar();
    public abstract Object clone();

    // devolve true se o valor estiver na lista (usado para validar generos, formatos e plataformas)
    public static boolean existeEm(String[] lista, String valor) {
        for (int i = 0; i < lista.length; i++) {
            if (lista[i].equals(valor)) {
                return true;
            }
        }
        return false;
    }

    // copia um array para um ArrayList (usado nas listas de escolha das duas interfaces)
    public static ArrayList<String> lista(String[] v) {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < v.length; i++) {
            r.add(v[i]);
        }
        return r;
    }

    // ---- getters e setters ----
    public int getCodigo()                         { return codigo; }
    public String getTitulo()                      { return titulo; }
    public void setTitulo(String titulo)           { this.titulo = titulo; }
    public String getRealizador()                  { return realizador; }
    public void setRealizador(String realizador)   { this.realizador = realizador; }
    public int getAno()                            { return ano; }
    public int getDuracao()                        { return duracao; }
    public double getClassificacao()               { return classificacao; }
    public String getIdioma()                      { return idioma; }
    public void setIdioma(String idioma)           { this.idioma = idioma; }
    public int getIdadeMinima()                    { return idadeMinima; }
    public String getNotasPessoais()               { return notasPessoais; }
    public void setNotasPessoais(String notas)     { this.notasPessoais = notas; }
    public String getEstado()                      { return estado; }
    public void setEstado(String estado)           { this.estado = estado; }
    public String getSaga()                        { return saga; }
    public int getNumeroNaSaga()                   { return numeroNaSaga; }
    public ArrayList<String> getGeneros()          { return generos; }
    public ArrayList<String> getAtores()           { return atores; }
    public ArrayList<String> getLegendas()         { return legendas; }

    public void setAno(int ano) throws DadosInvalidosException {
        if (ano < 1888) {   // 1888: o filme mais antigo que se conhece
            throw new DadosInvalidosException("Ano inválido: " + ano);
        }
        this.ano = ano;
    }

    public void setDuracao(int duracao) throws DadosInvalidosException {
        if (duracao <= 0) {
            throw new DadosInvalidosException("Duração inválida: " + duracao);
        }
        this.duracao = duracao;
    }

    public void setClassificacao(double classificacao) throws DadosInvalidosException {
        if (classificacao < 1.0 || classificacao > 10.0) {
            throw new DadosInvalidosException("A classificação tem de ser de 1.0 a 10.0");
        }
        this.classificacao = classificacao;
    }

    public void setIdadeMinima(int idade) throws DadosInvalidosException {
        if (idade < 0 || idade > 18) {
            throw new DadosInvalidosException("Idade mínima inválida: " + idade);
        }
        this.idadeMinima = idade;
    }

    // saga e numero mudam juntos, para nunca ficarem incoerentes
    public void setSaga(String saga, int numeroNaSaga) throws DadosInvalidosException {
        if (saga.equals("") && numeroNaSaga != 0) {
            throw new DadosInvalidosException("Um filme sem saga não tem número na saga");
        }
        if (!saga.equals("") && numeroNaSaga < 1) {
            throw new DadosInvalidosException("O número na saga tem de ser 1 ou mais");
        }
        this.saga = saga;
        this.numeroNaSaga = numeroNaSaga;
    }

    // listas livres: guarda uma copia, para evitar aliasing (T05-Exemplo, setListaY)
    public void setAtores(ArrayList<String> atores)       { this.atores = (ArrayList<String>) atores.clone(); }
    public void setLegendas(ArrayList<String> legendas)   { this.legendas = (ArrayList<String>) legendas.clone(); }

    // generos: sem setter da lista inteira, para nao se fugir a validacao
    public void adicionarGenero(String g) throws DadosInvalidosException {
        if (!existeEm(GENEROS, g)) {
            throw new DadosInvalidosException("Género desconhecido: " + g);
        }
        if (generos.contains(g)) {
            throw new DadosInvalidosException("O filme já tem o género " + g);
        }
        if (generos.size() >= MAX_GENEROS) {
            throw new DadosInvalidosException("Um filme tem no máximo " + MAX_GENEROS + " géneros");
        }
        generos.add(g);
    }

    public void removerGenero(String g) {
        generos.remove(g);
    }

    public boolean temGenero(String g) {
        return generos.contains(g);
    }

    public String toString() {
        String s = "[" + codigo + "] " + titulo + " (" + ano + "), de " + realizador
                 + " | " + duracao + " min | " + classificacao + "/10 | " + estado;
        if (!saga.equals("")) {
            s = s + "\n   Saga: " + saga + " n.º " + numeroNaSaga;
        }
        s = s + "\n   Géneros: " + generos + " | Atores: " + atores;
        s = s + "\n   Idioma: " + idioma + " | Legendas: " + legendas + " | M/" + idadeMinima;
        if (!notasPessoais.equals("")) {
            s = s + "\n   Notas: " + notasPessoais;
        }
        return s;
    }

    public boolean equals(Object obj) {
        boolean iguais = false;
        if (obj != null && this.getClass() == obj.getClass()) {
            Filme f = (Filme) obj;
            iguais = this.codigo == f.codigo && this.titulo.equals(f.titulo)
                     && this.realizador.equals(f.realizador) && this.ano == f.ano
                     && this.duracao == f.duracao && this.classificacao == f.classificacao
                     && this.idioma.equals(f.idioma) && this.idadeMinima == f.idadeMinima
                     && this.notasPessoais.equals(f.notasPessoais) && this.estado.equals(f.estado)
                     && this.saga.equals(f.saga) && this.numeroNaSaga == f.numeroNaSaga
                     && this.generos.equals(f.generos) && this.atores.equals(f.atores)
                     && this.legendas.equals(f.legendas);
        }
        return iguais;
    }
}
