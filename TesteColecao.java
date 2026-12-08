import java.io.*;
import java.time.LocalDateTime;

// Teste da F3, F5 e F6: o cenario do plano, mais gravar e carregar
public class TesteColecao {
    static int falhas = 0;

    static void verificar(String caso, boolean ok) {
        if (ok) {
            System.out.println("ok: " + caso);
        } else {
            System.out.println("FALHOU: " + caso);
            falhas++;
        }
    }

    public static void main(String[] args) throws Exception {
        ColecaoFilmes c = new ColecaoFilmes();
        LocalDateTime hoje = LocalDateTime.of(2026, 12, 7, 18, 0);

        FilmeFisico dvd = new FilmeFisico(c.getProximoCodigoFilme(), "Harry Potter e a Pedra Filosofal",
                                          "Chris Columbus", 2001, 152, 7.7, "DVD", new Localizacao("Sala", 1));
        dvd.setSaga("Harry Potter", 1);
        dvd.adicionarGenero("Fantasia");
        c.registarAquisicao(dvd, hoje, 10, "Fnac");

        FilmeFisico br = new FilmeFisico(c.getProximoCodigoFilme(), "Harry Potter e a Câmara dos Segredos",
                                         "Chris Columbus", 2002, 161, 7.5, "Blu-ray", new Localizacao("Gaveta da cómoda"));
        br.setSaga("Harry Potter", 2);
        br.adicionarGenero("Fantasia");
        br.adicionarGenero("Aventura");
        c.registarAquisicao(br, hoje, 0, "Prenda da avó");

        FilmeDigital dig = new FilmeDigital(c.getProximoCodigoFilme(), "Interstellar", "Christopher Nolan",
                                            2014, 169, 8.7, "Netflix");
        dig.adicionarGenero("Ficção Científica");
        c.registarAquisicao(dig, hoje, 4.99, "Netflix");

        c.registarAmigo(new Amigo("Rui Costa", "Ruca"));
        c.registarAmigo(new Amigo("Ana Silva", "Aninhas", "ana@mail.pt", 912345678L));
        try {
            c.registarAmigo(new Amigo("Outro Rui", "Ruca"));
            verificar("alcunha repetida dá exceção", false);
        } catch (DadosInvalidosException e) {
            verificar("alcunha repetida dá exceção", true);
        }

        c.emprestar(1, "Ruca", LocalDateTime.of(2026, 11, 1, 10, 0), LocalDateTime.of(2026, 11, 8, 10, 0));
        verificar("emprestado", dvd.getEstado().equals(Filme.EMPRESTADO));
        try {
            c.emprestar(1, "Aninhas", hoje, hoje.plusDays(7));
            verificar("emprestar 2x dá exceção", false);
        } catch (FilmeIndisponivelException e) {
            verificar("emprestar 2x dá exceção", true);
        }
        try {
            c.emprestar(3, "Aninhas", hoje, hoje.plusDays(7));
            verificar("emprestar digital dá exceção", false);
        } catch (FilmeIndisponivelException e) {
            verificar("emprestar digital dá exceção", true);
        }
        try {
            c.emprestar(99, "Aninhas", hoje, hoje);
            verificar("filme inexistente dá exceção", false);
        } catch (FilmeNaoEncontradoException e) {
            verificar("filme inexistente dá exceção", true);
        }
        verificar("empréstimo com prevista a 8 nov está atrasado", c.emprestimosAtrasados().size() == 1);

        c.devolver(1, hoje.plusDays(2));
        verificar("devolvido fica disponível", dvd.getEstado().equals(Filme.DISPONIVEL));
        verificar("sem atrasados depois de devolver", c.emprestimosAtrasados().size() == 0);
        c.emprestar(1, "Ruca", hoje.plusDays(3), hoje.plusDays(10));
        c.devolver(1, hoje.plusDays(4));

        c.vender(1, hoje.plusDays(5), 6.5, "Comprador da Vinted");
        verificar("vendido", dvd.getEstado().equals(Filme.VENDIDO));
        try {
            c.vender(3, hoje, 1, "X");
            verificar("vender digital dá exceção", false);
        } catch (FilmeIndisponivelException e) {
            verificar("vender digital dá exceção", true);
        }
        c.registarDesaparecimento(3, hoje.plusDays(6), "Saiu da Netflix");
        verificar("digital desaparecido", dig.getEstado().equals(Filme.DESAPARECIDO));

        verificar("total ganho = 6.5", c.totalGanho() == 6.5);
        verificar("total gasto = 14.99", c.totalGasto() == 10 + 0 + 4.99);
        verificar("género favorito = Fantasia", c.generoFavorito().equals("Fantasia"));
        verificar("saga com mais filmes = Harry Potter", c.sagaComMaisFilmes().equals("Harry Potter"));
        verificar("saga por ordem", c.pesquisarPorSaga("Harry Potter").get(0) == dvd
                                    && c.pesquisarPorSaga("Harry Potter").get(1) == br);
        verificar("amigo com mais empréstimos = Ruca", c.amigoComMaisEmprestimos().getAlcunha().equals("Ruca"));
        verificar("nunca emprestados = só o Blu-ray", c.filmesNuncaEmprestados().size() == 1
                                                      && c.filmesNuncaEmprestados().get(0) == br);
        verificar("pesquisa por local Sala = 1", c.pesquisar("", "", "", "", "", "", "", "Sala", "").size() == 1);
        verificar("combinada: realizador Columbus + género Aventura = só o Blu-ray",
                  c.pesquisar("", "Chris Columbus", "", "Aventura", "", "", "", "", "").size() == 1);
        verificar("combinada: saga HP por ordem", c.pesquisar("", "", "", "", "Harry Potter", "", "", "", "").get(0) == dvd);
        verificar("combinada: formato Digital = 1", c.pesquisar("", "", "", "", "", "Digital", "", "", "").size() == 1);
        verificar("combinada: sem filtros = todos", c.pesquisar("", "", "", "", "", "", "", "", "").size() == 3);
        verificar("realizadores sem repetidos = 2", c.realizadoresUsados().size() == 2);
        verificar("pesquisa parcial 'Câmara'", c.pesquisar("Câmara", "", "", "", "", "", "", "", "").size() == 1);
        verificar("histórico do filme 1 = 1 aquisição + 2 empréstimos + 1 venda", c.historicoFilme(1).size() == 4);
        verificar("histórico do Ruca = 2", c.historicoAmigo("Ruca").size() == 2);

        // F6: gravar, carregar e confirmar que as referencias cruzadas se mantem
        File f = new File("teste_colecao.dat");
        Persistencia.guardar(c, f);
        ColecaoFilmes c2 = Persistencia.carregar(f);
        f.delete();
        verificar("carregado: 3 filmes, 2 amigos", c2.getFilmes().size() == 3 && c2.getAmigos().size() == 2);
        verificar("carregado: o filme do movimento é o mesmo objeto do catálogo",
                  c2.getMovimentos().get(0).getFilme() == c2.getFilmes().get(0));
        verificar("carregado: próximo código continua em 4", c2.getProximoCodigoFilme() == 4);
        verificar("sem ficheiro arranca vazio", Persistencia.carregar(new File("nao_existe.dat")).getFilmes().size() == 0);

        System.out.println(falhas == 0 ? "TUDO OK" : falhas + " FALHAS");
    }
}
