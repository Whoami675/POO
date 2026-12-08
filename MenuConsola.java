import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Interface de texto: so le, mostra e apanha excecoes. As regras estao na ColecaoFilmes.
public class MenuConsola {
    private static final File FICHEIRO = new File("filmes.dat");
    private static ColecaoFilmes colecao;

    public static void executar() {
        try {
            colecao = Persistencia.carregar(FICHEIRO);
        }
        catch (Exception e) {
            // nao continuar: gravar por cima apagaria os dados que estao no ficheiro
            System.out.println("Não foi possível ler " + FICHEIRO + ": " + e.getMessage());
            return;
        }
        int op;
        do {
            System.out.println("\n===== OS MEUS FILMES =====");
            System.out.println("1 - Filmes");
            System.out.println("2 - Amigos");
            System.out.println("3 - Empréstimos, vendas e desaparecimentos");
            System.out.println("4 - Pesquisas");
            System.out.println("5 - Estatísticas");
            System.out.println("0 - Sair");
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1: menuFilmes(); break;
                    case 2: menuAmigos(); break;
                    case 3: menuMovimentos(); break;
                    case 4: menuPesquisas(); break;
                    case 5: estatisticas(); break;
                    case 0: break;
                    default: System.out.println("Opção inválida");
                }
            }
            catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
            gravar();       // grava depois de cada operacao, para nao perder nada
        } while (op != 0);
    }

    private static void gravar() {
        try {
            Persistencia.guardar(colecao, FICHEIRO);
        }
        catch (IOException e) {
            System.out.println("ATENÇÃO: não foi possível gravar: " + e.getMessage());
        }
    }

    // ================= FILMES =================

    private static void menuFilmes() throws Exception {
        System.out.println("\n-- Filmes --");
        System.out.println("1 - Listar todos");
        System.out.println("2 - Adicionar filme (aquisição)");
        System.out.println("3 - Ver histórico de um filme");
        switch (lerInt("Opção: ")) {
            case 1: mostrarFilmes(colecao.getFilmes()); break;
            case 2: adicionarFilme(); break;
            case 3:
                ArrayList<Movimento> h = colecao.historicoFilme(lerInt("Código do filme: "));
                for (int i = 0; i < h.size(); i++) {
                    System.out.println(h.get(i));
                }
                break;
            default: System.out.println("Opção inválida");
        }
    }

    private static void adicionarFilme() throws Exception {
        int tipo = lerInt("1 - Físico  2 - Digital: ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido");
            return;
        }
        String titulo = lerTexto("Título: ");
        String realizador = lerTexto("Realizador: ");
        int ano = lerInt("Ano: ");
        int duracao = lerInt("Duração (min): ");
        double classificacao = lerDouble("Classificação IMDb (1.0 a 10.0): ");
        int codigo = colecao.getProximoCodigoFilme();

        Filme f;
        if (tipo == 1) {
            String formato = escolher("Formato", FilmeFisico.FORMATOS);
            Localizacao l;
            System.out.println("Onde está?");
            for (int i = 0; i < Localizacao.ESTANTES.length; i++) {
                System.out.println((i + 1) + " - Estante (" + Localizacao.ESTANTES[i] + ")");
            }
            System.out.println((Localizacao.ESTANTES.length + 1) + " - Outro sítio");
            int onde = lerInt("Opção: ");
            if (onde >= 1 && onde <= Localizacao.ESTANTES.length) {
                l = new Localizacao(Localizacao.ESTANTES[onde - 1],
                                    lerInt("Prateleira (1 a " + Localizacao.MAX_PRATELEIRA + "): "));
            } else {
                l = new Localizacao(lerTexto("Onde está o filme: "));
            }
            f = new FilmeFisico(codigo, titulo, realizador, ano, duracao, classificacao, formato, l);
        } else {
            String plataforma = escolher("Plataforma", FilmeDigital.PLATAFORMAS);
            f = new FilmeDigital(codigo, titulo, realizador, ano, duracao, classificacao, plataforma);
        }

        // generos: escolher ate 4 da lista
        int g;
        do {
            System.out.println("Géneros escolhidos: " + f.getGeneros());
            for (int i = 0; i < Filme.GENEROS.length; i++) {
                System.out.println((i + 1) + " - " + Filme.GENEROS[i]);
            }
            g = lerInt("Género (0 = terminar): ");
            if (g >= 1 && g <= Filme.GENEROS.length) {
                try {
                    f.adicionarGenero(Filme.GENEROS[g - 1]);
                }
                catch (DadosInvalidosException e) {
                    System.out.println(e.getMessage());
                }
            }
        } while (g != 0 && f.getGeneros().size() < Filme.MAX_GENEROS);

        // saga: escolher uma ja usada ou criar nova
        ArrayList<String> sagas = colecao.sagasUsadas();
        System.out.println("0 - Sem saga");
        for (int i = 0; i < sagas.size(); i++) {
            System.out.println((i + 1) + " - " + sagas.get(i));
        }
        System.out.println((sagas.size() + 1) + " - Nova saga...");
        int s = lerInt("Saga: ");
        if (s >= 1 && s <= sagas.size()) {
            f.setSaga(sagas.get(s - 1), lerInt("Número na saga: "));
        } else if (s == sagas.size() + 1) {
            f.setSaga(lerTexto("Nome da nova saga: "), lerInt("Número na saga: "));
        }

        f.setIdioma(lerTexto("Idioma: "));
        f.setIdadeMinima(lerInt("Idade mínima (0 = todos): "));
        f.setAtores(lerLista("Ator"));
        f.setLegendas(lerLista("Legenda (idioma)"));
        f.setNotasPessoais(lerTexto("Notas pessoais: "));

        LocalDateTime data = lerData("Data da aquisição");
        double preco = lerDouble("Preço (0 = oferta): ");
        String origem = lerTexto("Origem (loja, site, quem ofereceu): ");
        colecao.registarAquisicao(f, data, preco, origem);
        System.out.println("Filme registado com o código " + f.getCodigo());
    }

    // ================= AMIGOS =================

    private static void menuAmigos() throws Exception {
        System.out.println("\n-- Amigos --");
        System.out.println("1 - Listar");
        System.out.println("2 - Registar amigo");
        System.out.println("3 - Empréstimos de um amigo");
        switch (lerInt("Opção: ")) {
            case 1:
                ArrayList<Amigo> a = colecao.getAmigos();
                for (int i = 0; i < a.size(); i++) {
                    System.out.println(a.get(i));
                }
                break;
            case 2:
                String nome = lerTexto("Nome: ");
                String alcunha = lerTexto("Alcunha: ");
                String email = lerTexto("Email (Enter = não indicar): ");
                long telefone = lerLong("Telefone (0 = não indicar): ");
                colecao.registarAmigo(new Amigo(nome, alcunha, email, telefone));
                System.out.println("Amigo registado");
                break;
            case 3:
                ArrayList<Emprestimo> h = colecao.historicoAmigo(lerTexto("Alcunha: "));
                for (int i = 0; i < h.size(); i++) {
                    System.out.println(h.get(i));
                }
                break;
            default: System.out.println("Opção inválida");
        }
    }

    // ================= MOVIMENTOS =================

    private static void menuMovimentos() throws Exception {
        System.out.println("\n-- Movimentos --");
        System.out.println("1 - Emprestar");
        System.out.println("2 - Devolver");
        System.out.println("3 - Vender");
        System.out.println("4 - Registar desaparecimento");
        System.out.println("5 - Listar todos os movimentos");
        switch (lerInt("Opção: ")) {
            case 1:
                colecao.emprestar(lerInt("Código do filme: "), lerTexto("Alcunha do amigo: "),
                                  lerData("Data do empréstimo"), lerData("Data prevista de devolução"));
                System.out.println("Empréstimo registado");
                break;
            case 2:
                colecao.devolver(lerInt("Código do filme: "), lerData("Data da devolução"));
                System.out.println("Devolução registada");
                break;
            case 3:
                colecao.vender(lerInt("Código do filme: "), lerData("Data da venda"),
                               lerDouble("Preço: "), lerTexto("Comprador (nome, eBay, Vinted...): "));
                System.out.println("Venda registada");
                break;
            case 4:
                colecao.registarDesaparecimento(lerInt("Código do filme: "), lerData("Data"), lerTexto("Motivo: "));
                System.out.println("Desaparecimento registado");
                break;
            case 5:
                ArrayList<Movimento> m = colecao.getMovimentos();
                for (int i = 0; i < m.size(); i++) {
                    System.out.println(m.get(i));
                }
                break;
            default: System.out.println("Opção inválida");
        }
    }

    // ================= PESQUISAS =================

    // pesquisa combinada: vai-se escolhendo filtros; um filme aparece se cumprir TODOS ("" = qualquer)
    private static void menuPesquisas() {
        String titulo = "", realizador = "", ator = "", genero = "", saga = "";
        String formato = "", plataforma = "", local = "", estado = "";
        int op;
        do {
            System.out.println("\n-- Pesquisa combinada --");
            System.out.println("Filtros: título=" + mostrar(titulo) + " | realizador=" + mostrar(realizador)
                               + " | ator=" + mostrar(ator) + " | género=" + mostrar(genero) + " | saga=" + mostrar(saga));
            System.out.println("         formato=" + mostrar(formato) + " | plataforma=" + mostrar(plataforma)
                               + " | local=" + mostrar(local) + " | estado=" + mostrar(estado));
            System.out.println("1 - Título (parte)");
            System.out.println("2 - Realizador");
            System.out.println("3 - Ator");
            System.out.println("4 - Género");
            System.out.println("5 - Saga");
            System.out.println("6 - Formato");
            System.out.println("7 - Plataforma");
            System.out.println("8 - Local");
            System.out.println("9 - Estado");
            System.out.println("10 - PESQUISAR");
            System.out.println("11 - Limpar filtros");
            System.out.println("12 - Empréstimos atrasados");
            System.out.println("0 - Voltar");
            op = lerInt("Opção: ");
            switch (op) {
                case 1: titulo = lerTexto("Parte do título (Enter = todos): "); break;
                case 2: realizador = escolherOuTodos("Realizador", colecao.realizadoresUsados()); break;
                case 3: ator = escolherOuTodos("Ator", colecao.atoresUsados()); break;
                case 4: genero = escolherOuTodos("Género", lista(Filme.GENEROS)); break;
                case 5: saga = escolherOuTodos("Saga", colecao.sagasUsadas()); break;
                case 6:
                    ArrayList<String> formatos = lista(FilmeFisico.FORMATOS);
                    formatos.add("Digital");
                    formato = escolherOuTodos("Formato", formatos);
                    break;
                case 7: plataforma = escolherOuTodos("Plataforma", lista(FilmeDigital.PLATAFORMAS)); break;
                case 8: local = escolherOuTodos("Local", colecao.locaisUsados()); break;
                case 9:
                    estado = escolherOuTodos("Estado", lista(new String[]{Filme.DISPONIVEL, Filme.EMPRESTADO,
                                                                          Filme.VENDIDO, Filme.DESAPARECIDO}));
                    break;
                case 10:
                    ArrayList<Filme> r = colecao.pesquisar(titulo, realizador, ator, genero, saga,
                                                           formato, plataforma, local, estado);
                    mostrarFilmes(r);
                    System.out.println(r.size() + " filme(s)");
                    break;
                case 11:
                    titulo = ""; realizador = ""; ator = ""; genero = ""; saga = "";
                    formato = ""; plataforma = ""; local = ""; estado = "";
                    break;
                case 12:
                    ArrayList<Emprestimo> e = colecao.emprestimosAtrasados();
                    for (int i = 0; i < e.size(); i++) {
                        System.out.println(e.get(i));
                    }
                    System.out.println(e.size() + " empréstimo(s) atrasado(s)");
                    break;
                case 0: break;
                default: System.out.println("Opção inválida");
            }
        } while (op != 0);
    }

    private static String mostrar(String filtro) {
        return filtro.equals("") ? "(todos)" : filtro;
    }

    // lista numerada com "0 - (todos)"; devolve "" para todos
    private static String escolherOuTodos(String nome, ArrayList<String> valores) {
        System.out.println("0 - (todos)");
        for (int i = 0; i < valores.size(); i++) {
            System.out.println((i + 1) + " - " + valores.get(i));
        }
        int n = lerInt(nome + ": ");
        while (n < 0 || n > valores.size()) {
            n = lerInt("Escolha de 0 a " + valores.size() + ": ");
        }
        return n == 0 ? "" : valores.get(n - 1);
    }

    private static ArrayList<String> lista(String[] v) {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < v.length; i++) {
            r.add(v[i]);
        }
        return r;
    }

    // ================= ESTATISTICAS =================

    private static void estatisticas() {
        System.out.println("\n-- Estatísticas --");
        System.out.println("Total ganho com vendas: " + colecao.totalGanho() + " €");
        System.out.println("Total gasto em aquisições: " + colecao.totalGasto() + " €");
        String gf = colecao.generoFavorito();
        System.out.println("Género favorito: " + (gf == null ? "-" : gf));
        String sg = colecao.sagaComMaisFilmes();
        System.out.println("Saga com mais filmes: " + (sg == null ? "-" : sg));
        Amigo a = colecao.amigoComMaisEmprestimos();
        System.out.println("Amigo com mais empréstimos: " + (a == null ? "-" : a.getAlcunha()));
        System.out.println("Filmes por género:");
        for (int i = 0; i < Filme.GENEROS.length; i++) {
            int n = colecao.contarPorGenero(Filme.GENEROS[i]);
            if (n > 0) {
                System.out.println("   " + Filme.GENEROS[i] + ": " + n);
            }
        }
        System.out.println("Filmes nunca emprestados:");
        mostrarFilmes(colecao.filmesNuncaEmprestados());
    }

    // ================= LEITURA E ESCRITA =================

    private static void mostrarFilmes(ArrayList<Filme> lista) {
        if (lista.isEmpty()) {
            System.out.println("(nenhum filme)");
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.println(lista.get(i));
        }
    }

    private static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return Ler.umaString().trim();
    }

    private static int lerInt(String pergunta) {
        System.out.print(pergunta);
        return Ler.umInt();
    }

    private static long lerLong(String pergunta) {
        System.out.print(pergunta);
        return Ler.umLong();
    }

    private static double lerDouble(String pergunta) {
        System.out.print(pergunta);
        return Ler.umDouble();
    }

    // le uma data; repete se o dia/mes nao existirem (LocalDateTime.of lanca excecao)
    private static LocalDateTime lerData(String pergunta) {
        while (true) {
            System.out.println(pergunta + ":");
            int dia = lerInt("   dia: ");
            int mes = lerInt("   mês: ");
            int ano = lerInt("   ano: ");
            try {
                return LocalDateTime.of(ano, mes, dia, 0, 0);
            }
            catch (Exception e) {
                System.out.println("Data inválida");
            }
        }
    }

    // mostra a lista numerada e devolve o valor escolhido
    private static String escolher(String nome, String[] lista) {
        for (int i = 0; i < lista.length; i++) {
            System.out.println((i + 1) + " - " + lista[i]);
        }
        int n = lerInt(nome + ": ");
        while (n < 1 || n > lista.length) {
            n = lerInt("Escolha de 1 a " + lista.length + ": ");
        }
        return lista[n - 1];
    }

    // le varios textos ate Enter vazio
    private static ArrayList<String> lerLista(String nome) {
        ArrayList<String> r = new ArrayList<String>();
        String s = lerTexto(nome + " (Enter = terminar): ");
        while (!s.equals("")) {
            r.add(s);
            s = lerTexto(nome + " (Enter = terminar): ");
        }
        return r;
    }
}
