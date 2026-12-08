import java.io.File;
import java.time.LocalDateTime;

// Cria dados de demonstracao e grava-os no filmes.dat (APAGA o que la estiver).
// Usa so os metodos da ColecaoFilmes, por isso passa pelas mesmas regras que a aplicacao.
public class DadosDemo {
    static ColecaoFilmes c = new ColecaoFilmes();

    static LocalDateTime d(int dia, int mes, int ano) {
        return LocalDateTime.of(ano, mes, dia, 0, 0);
    }

    static Filme fisico(String titulo, String realizador, int ano, int dur, double cl, String formato,
                        Localizacao l, String saga, int nSaga, String[] generos, String[] atores,
                        LocalDateTime data, double preco, String origem) throws Exception {
        Filme f = new FilmeFisico(c.getProximoCodigoFilme(), titulo, realizador, ano, dur, cl, formato, l);
        return completar(f, saga, nSaga, generos, atores, data, preco, origem);
    }

    static Filme digital(String titulo, String realizador, int ano, int dur, double cl, String plataforma,
                         String saga, int nSaga, String[] generos, String[] atores,
                         LocalDateTime data, double preco) throws Exception {
        Filme f = new FilmeDigital(c.getProximoCodigoFilme(), titulo, realizador, ano, dur, cl, plataforma);
        return completar(f, saga, nSaga, generos, atores, data, preco, plataforma);
    }

    static Filme completar(Filme f, String saga, int nSaga, String[] generos, String[] atores,
                           LocalDateTime data, double preco, String origem) throws Exception {
        if (!saga.equals("")) {
            f.setSaga(saga, nSaga);
        }
        for (int i = 0; i < generos.length; i++) {
            f.adicionarGenero(generos[i]);
        }
        java.util.ArrayList<String> a = new java.util.ArrayList<String>();
        for (int i = 0; i < atores.length; i++) {
            a.add(atores[i]);
        }
        f.setAtores(a);
        f.setIdioma("Inglês");
        c.registarAquisicao(f, data, preco, origem);
        return f;
    }

    public static void main(String[] args) throws Exception {
        // ---- amigos ----
        c.registarAmigo(new Amigo("Rui Costa", "Ruca", "rui.costa@mail.pt", 912345678L));
        c.registarAmigo(new Amigo("Ana Silva", "Aninhas"));
        c.registarAmigo(new Amigo("Pedro Santos", "Pedrocas", "", 934567890L));
        c.registarAmigo(new Amigo("Marta Lopes", "Martinha", "marta@mail.pt", 0));
        c.registarAmigo(new Amigo("João Ferreira", "Jota"));

        // ---- filmes fisicos ----
        fisico("Harry Potter e a Pedra Filosofal", "Chris Columbus", 2001, 152, 7.7, "DVD",
               new Localizacao("Quarto", 1), "Harry Potter", 1, new String[]{"Aventura", "Família", "Fantasia"},
               new String[]{"Daniel Radcliffe", "Emma Watson", "Rupert Grint"}, d(10, 1, 2025), 9.99, "Fnac");
        fisico("Harry Potter e a Câmara dos Segredos", "Chris Columbus", 2002, 161, 7.5, "DVD",
               new Localizacao("Quarto", 1), "Harry Potter", 2, new String[]{"Aventura", "Família", "Fantasia"},
               new String[]{"Daniel Radcliffe", "Emma Watson", "Rupert Grint"}, d(10, 1, 2025), 9.99, "Fnac");
        fisico("Harry Potter e o Prisioneiro de Azkaban", "Alfonso Cuarón", 2004, 142, 7.9, "Blu-ray",
               new Localizacao("Quarto", 1), "Harry Potter", 3, new String[]{"Aventura", "Família", "Fantasia", "Mistério"},
               new String[]{"Daniel Radcliffe", "Emma Watson", "Gary Oldman"}, d(25, 12, 2025), 0, "Prenda de Natal da avó");
        fisico("O Senhor dos Anéis: A Irmandade do Anel", "Peter Jackson", 2001, 178, 8.9, "4K UHD",
               new Localizacao("Sala", 2), "O Senhor dos Anéis", 1, new String[]{"Aventura", "Ação", "Fantasia"},
               new String[]{"Elijah Wood", "Ian McKellen", "Viggo Mortensen"}, d(3, 3, 2025), 24.90, "Worten");
        fisico("O Senhor dos Anéis: As Duas Torres", "Peter Jackson", 2002, 179, 8.8, "4K UHD",
               new Localizacao("Sala", 2), "O Senhor dos Anéis", 2, new String[]{"Aventura", "Ação", "Fantasia"},
               new String[]{"Elijah Wood", "Ian McKellen", "Viggo Mortensen"}, d(3, 3, 2025), 24.90, "Worten");
        fisico("O Senhor dos Anéis: O Regresso do Rei", "Peter Jackson", 2003, 201, 9.0, "4K UHD",
               new Localizacao("Sala", 2), "O Senhor dos Anéis", 3, new String[]{"Aventura", "Ação", "Fantasia", "Drama"},
               new String[]{"Elijah Wood", "Ian McKellen", "Viggo Mortensen"}, d(3, 3, 2025), 24.90, "Worten");
        fisico("O Padrinho", "Francis Ford Coppola", 1972, 175, 9.2, "Blu-ray",
               new Localizacao("Sala", 5), "", 0, new String[]{"Crime", "Drama"},
               new String[]{"Marlon Brando", "Al Pacino"}, d(14, 6, 2025), 12.50, "Amazon");
        fisico("Pulp Fiction", "Quentin Tarantino", 1994, 154, 8.9, "DVD",
               new Localizacao("Sala", 5), "", 0, new String[]{"Crime", "Drama"},
               new String[]{"John Travolta", "Uma Thurman", "Samuel L. Jackson"}, d(2, 8, 2025), 4.00, "Feira da Ladra");
        fisico("Regresso ao Futuro", "Robert Zemeckis", 1985, 116, 8.5, "VHS",
               new Localizacao("Gaveta do escritório"), "Regresso ao Futuro", 1, new String[]{"Aventura", "Comédia", "Ficção Científica"},
               new String[]{"Michael J. Fox", "Christopher Lloyd"}, d(20, 4, 2024), 0, "Herdado do tio");
        fisico("O Rei Leão", "Roger Allers", 1994, 88, 8.5, "DVD",
               new Localizacao("Quarto", 4), "", 0, new String[]{"Animação", "Aventura", "Drama"},
               new String[]{"Matthew Broderick", "Jeremy Irons"}, d(1, 6, 2024), 5.00, "OLX");
        fisico("Gladiador", "Ridley Scott", 2000, 155, 8.5, "Blu-ray",
               new Localizacao("Sala", 6), "", 0, new String[]{"Ação", "Aventura", "Drama"},
               new String[]{"Russell Crowe", "Joaquin Phoenix"}, d(9, 9, 2025), 7.99, "Fnac");
        fisico("Titanic", "James Cameron", 1997, 194, 7.9, "DVD",
               new Localizacao("Caixa na garagem"), "", 0, new String[]{"Drama", "Romance"},
               new String[]{"Leonardo DiCaprio", "Kate Winslet"}, d(5, 2, 2023), 3.00, "Vinted");

        // ---- filmes digitais ----
        digital("Interstellar", "Christopher Nolan", 2014, 169, 8.7, "Netflix", "", 0,
                new String[]{"Aventura", "Drama", "Ficção Científica"},
                new String[]{"Matthew McConaughey", "Anne Hathaway"}, d(1, 10, 2025), 3.99);
        digital("Star Wars: Uma Nova Esperança", "George Lucas", 1977, 121, 8.6, "Disney+", "Star Wars", 4,
                new String[]{"Ação", "Aventura", "Fantasia", "Ficção Científica"},
                new String[]{"Mark Hamill", "Harrison Ford", "Carrie Fisher"}, d(15, 5, 2025), 0);
        digital("Star Wars: O Império Contra-Ataca", "Irvin Kershner", 1980, 124, 8.7, "Disney+", "Star Wars", 5,
                new String[]{"Ação", "Aventura", "Fantasia", "Ficção Científica"},
                new String[]{"Mark Hamill", "Harrison Ford", "Carrie Fisher"}, d(15, 5, 2025), 0);
        digital("Oppenheimer", "Christopher Nolan", 2023, 180, 8.3, "Prime Video", "", 0,
                new String[]{"Biografia", "Drama", "História"},
                new String[]{"Cillian Murphy", "Emily Blunt"}, d(20, 7, 2025), 4.99);
        digital("Duna", "Denis Villeneuve", 2021, 155, 8.0, "HBO", "", 0,
                new String[]{"Ação", "Aventura", "Ficção Científica"},
                new String[]{"Timothée Chalamet", "Zendaya"}, d(11, 11, 2025), 0);

        // ---- emprestimos ----
        // devolvidos (historico)
        c.emprestar(1, "Ruca", d(1, 2, 2025), d(15, 2, 2025));
        c.devolver(1, d(12, 2, 2025));
        c.emprestar(4, "Ruca", d(1, 4, 2025), d(15, 4, 2025));
        c.devolver(4, d(20, 4, 2025));
        c.emprestar(7, "Aninhas", d(5, 7, 2025), d(12, 7, 2025));
        c.devolver(7, d(10, 7, 2025));
        c.emprestar(1, "Pedrocas", d(1, 9, 2025), d(8, 9, 2025));
        c.devolver(1, d(8, 9, 2025));
        // ainda emprestados, ATRASADOS (prazo ja passou)
        c.emprestar(5, "Ruca", d(1, 11, 2026), d(15, 11, 2026));
        c.emprestar(8, "Jota", d(10, 10, 2026), d(24, 10, 2026));
        // ainda emprestados, dentro do prazo
        c.emprestar(6, "Aninhas", d(1, 12, 2026), d(31, 12, 2026));
        c.emprestar(11, "Martinha", d(5, 12, 2026), d(19, 12, 2026));

        // ---- venda e desaparecimentos ----
        c.vender(12, d(15, 3, 2026), 6.50, "Comprador da Vinted");
        c.registarDesaparecimento(10, d(2, 9, 2026), "Disco riscado, foi para o lixo");
        c.registarDesaparecimento(17, d(1, 12, 2026), "Saiu do catálogo da HBO");

        Persistencia.guardar(c, new File("filmes.dat"));
        System.out.println("Gravado filmes.dat: " + c.getFilmes().size() + " filmes, " + c.getAmigos().size()
                           + " amigos, " + c.getMovimentos().size() + " movimentos");
    }
}
