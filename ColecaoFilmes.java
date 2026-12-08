import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// Gestor: regras, pesquisas e estatisticas. Sem System.out nem Ler (Regra 2, T03).
public class ColecaoFilmes implements Serializable {
    // versao fixa: alterar metodos da classe nao impede ler o filmes.dat ja gravado
    private static final long serialVersionUID = 1L;

    private ArrayList<Filme> filmes;
    private ArrayList<Amigo> amigos;
    private ArrayList<Movimento> movimentos;
    private int proximoCodigoFilme;      // de instancia (nao static): e gravado com os dados

    public ColecaoFilmes() {
        filmes = new ArrayList<Filme>();
        amigos = new ArrayList<Amigo>();
        movimentos = new ArrayList<Movimento>();
        proximoCodigoFilme = 1;
    }

    public ArrayList<Filme> getFilmes()           { return filmes; }
    public ArrayList<Amigo> getAmigos()           { return amigos; }
    public ArrayList<Movimento> getMovimentos()   { return movimentos; }
    public int getProximoCodigoFilme()            { return proximoCodigoFilme; }

    // ================= OPERACOES =================

    // o filme e criado fora com getProximoCodigoFilme(); aqui entra na colecao com a sua aquisicao
    public void registarAquisicao(Filme f, LocalDateTime data, double preco, String origem)
                                  throws DadosInvalidosException {
        if (f.getCodigo() != proximoCodigoFilme) {
            throw new DadosInvalidosException("O código do filme tem de ser " + proximoCodigoFilme);
        }
        if (f.getTitulo().equals("")) {
            throw new DadosInvalidosException("O título é obrigatório");
        }
        movimentos.add(new Aquisicao(f, data, preco, origem));   // se o preco for invalido, nada fica registado
        filmes.add(f);
        proximoCodigoFilme++;
    }

    public void registarAmigo(Amigo a) throws DadosInvalidosException {
        if (a.getNome().equals("") || a.getAlcunha().equals("")) {
            throw new DadosInvalidosException("O nome e a alcunha são obrigatórios");
        }
        for (int i = 0; i < amigos.size(); i++) {
            if (amigos.get(i).getAlcunha().equals(a.getAlcunha())) {
                throw new DadosInvalidosException("Já existe um amigo com a alcunha " + a.getAlcunha());
            }
        }
        amigos.add(a);
    }

    public Filme procurarFilme(int codigo) throws FilmeNaoEncontradoException {
        for (int i = 0; i < filmes.size(); i++) {
            if (filmes.get(i).getCodigo() == codigo) {
                return filmes.get(i);
            }
        }
        throw new FilmeNaoEncontradoException("Não existe o filme com o código " + codigo);
    }

    public Amigo procurarAmigo(String alcunha) throws AmigoNaoEncontradoException {
        for (int i = 0; i < amigos.size(); i++) {
            if (amigos.get(i).getAlcunha().equals(alcunha)) {
                return amigos.get(i);
            }
        }
        throw new AmigoNaoEncontradoException("Não existe o amigo " + alcunha);
    }

    public void emprestar(int codFilme, String alcunha, LocalDateTime data, LocalDateTime prevista)
                          throws FilmeNaoEncontradoException, AmigoNaoEncontradoException,
                                 FilmeIndisponivelException, DadosInvalidosException {
        Filme f = procurarFilme(codFilme);
        Amigo a = procurarAmigo(alcunha);
        if (!f.podeEmprestar()) {
            throw new FilmeIndisponivelException("Um filme digital não pode ser emprestado");
        }
        if (!f.getEstado().equals(Filme.DISPONIVEL)) {
            throw new FilmeIndisponivelException("O filme não está disponível (" + f.getEstado() + ")");
        }
        movimentos.add(new Emprestimo(f, data, a, prevista));
        f.setEstado(Filme.EMPRESTADO);
    }

    public void devolver(int codFilme, LocalDateTime data)
                         throws FilmeNaoEncontradoException, FilmeIndisponivelException, DadosInvalidosException {
        Filme f = procurarFilme(codFilme);
        Emprestimo e = emprestimoAtivo(f);
        if (e == null) {
            throw new FilmeIndisponivelException("O filme não está emprestado");
        }
        e.registarDevolucao(data);
        f.setEstado(Filme.DISPONIVEL);
    }

    public void vender(int codFilme, LocalDateTime data, double preco, String comprador)
                       throws FilmeNaoEncontradoException, FilmeIndisponivelException, DadosInvalidosException {
        Filme f = procurarFilme(codFilme);
        if (!f.podeEmprestar()) {
            throw new FilmeIndisponivelException("Um filme digital não pode ser vendido");
        }
        if (!f.getEstado().equals(Filme.DISPONIVEL)) {
            throw new FilmeIndisponivelException("O filme não está disponível (" + f.getEstado() + ")");
        }
        movimentos.add(new Venda(f, data, preco, comprador));
        f.setEstado(Filme.VENDIDO);
    }

    public void registarDesaparecimento(int codFilme, LocalDateTime data, String motivo)
                                        throws FilmeNaoEncontradoException, FilmeIndisponivelException,
                                               DadosInvalidosException {
        Filme f = procurarFilme(codFilme);
        if (f.getEstado().equals(Filme.VENDIDO) || f.getEstado().equals(Filme.DESAPARECIDO)) {
            throw new FilmeIndisponivelException("O filme já não está na coleção (" + f.getEstado() + ")");
        }
        Emprestimo e = emprestimoAtivo(f);
        if (e != null) {
            e.registarDevolucao(data);      // o amigo perdeu-o: o emprestimo fica fechado
        }
        movimentos.add(new Desaparecimento(f, data, motivo));
        f.setEstado(Filme.DESAPARECIDO);
    }

    // emprestimo por devolver de um filme, ou null
    private Emprestimo emprestimoAtivo(Filme f) {
        for (int i = 0; i < movimentos.size(); i++) {
            Movimento m = movimentos.get(i);
            if (m instanceof Emprestimo && m.getFilme() == f && ((Emprestimo) m).isAtivo()) {
                return (Emprestimo) m;
            }
        }
        return null;
    }

    // ================= PESQUISAS =================

    // true se "parte" aparece dentro de "texto" (a materia nao da String.contains: compara letra a letra)
    public static boolean contem(String texto, String parte) {
        for (int i = 0; i + parte.length() <= texto.length(); i++) {
            int j = 0;
            while (j < parte.length() && texto.charAt(i + j) == parte.charAt(j)) {
                j++;
            }
            if (j == parte.length()) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Filme> pesquisarPorGenero(String genero) {
        ArrayList<Filme> r = new ArrayList<Filme>();
        for (int i = 0; i < filmes.size(); i++) {
            if (filmes.get(i).temGenero(genero)) {
                r.add(filmes.get(i));
            }
        }
        return r;
    }

    // filmes da saga, por ordem do numero na saga (ordenacao por selecao, T04a)
    public ArrayList<Filme> pesquisarPorSaga(String saga) {
        ArrayList<Filme> r = new ArrayList<Filme>();
        for (int i = 0; i < filmes.size(); i++) {
            if (filmes.get(i).getSaga().equals(saga)) {
                r.add(filmes.get(i));
            }
        }
        ordenarPorNumeroNaSaga(r);
        return r;
    }

    // ordenacao por selecao (T04a) pelo numero na saga
    private static void ordenarPorNumeroNaSaga(ArrayList<Filme> r) {
        for (int i = 0; i < r.size() - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < r.size(); j++) {
                if (r.get(j).getNumeroNaSaga() < r.get(menor).getNumeroNaSaga()) {
                    menor = j;
                }
            }
            Filme aux = r.get(i);
            r.set(i, r.get(menor));
            r.set(menor, aux);
        }
    }

    // pesquisa combinada: um filme entra se cumprir TODOS os criterios preenchidos ("" = qualquer)
    // formato "Digital" = todos os filmes digitais
    public ArrayList<Filme> pesquisar(String titulo, String realizador, String ator, String genero, String saga,
                                      String formato, String plataforma, String local, String estado) {
        ArrayList<Filme> r = new ArrayList<Filme>();
        for (int i = 0; i < filmes.size(); i++) {
            Filme f = filmes.get(i);
            boolean ok = (titulo.equals("") || contem(f.getTitulo(), titulo))
                      && (realizador.equals("") || f.getRealizador().equals(realizador))
                      && (ator.equals("") || f.getAtores().contains(ator))
                      && (genero.equals("") || f.temGenero(genero))
                      && (saga.equals("") || f.getSaga().equals(saga))
                      && (estado.equals("") || f.getEstado().equals(estado));
            if (formato.equals("Digital")) {
                ok = ok && f instanceof FilmeDigital;
            } else if (!formato.equals("")) {
                ok = ok && f instanceof FilmeFisico && ((FilmeFisico) f).getFormato().equals(formato);
            }
            if (!plataforma.equals("")) {
                ok = ok && f instanceof FilmeDigital && ((FilmeDigital) f).getPlataforma().equals(plataforma);
            }
            if (!local.equals("")) {
                ok = ok && f instanceof FilmeFisico && ((FilmeFisico) f).getLocalizacao().getSitio().equals(local);
            }
            if (ok) {
                r.add(f);
            }
        }
        if (!saga.equals("")) {
            ordenarPorNumeroNaSaga(r);
        }
        return r;
    }

    // valores ja usados, sem repetidos (para escolher nos filtros sem escrever)
    public ArrayList<String> realizadoresUsados() {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < filmes.size(); i++) {
            if (!r.contains(filmes.get(i).getRealizador())) {
                r.add(filmes.get(i).getRealizador());
            }
        }
        return r;
    }

    public ArrayList<String> atoresUsados() {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < filmes.size(); i++) {
            ArrayList<String> a = filmes.get(i).getAtores();
            for (int j = 0; j < a.size(); j++) {
                if (!r.contains(a.get(j))) {
                    r.add(a.get(j));
                }
            }
        }
        return r;
    }

    public ArrayList<String> locaisUsados() {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < filmes.size(); i++) {
            if (filmes.get(i) instanceof FilmeFisico) {
                String s = ((FilmeFisico) filmes.get(i)).getLocalizacao().getSitio();
                if (!r.contains(s)) {
                    r.add(s);
                }
            }
        }
        return r;
    }

    public ArrayList<Emprestimo> emprestimosAtrasados() {
        ArrayList<Emprestimo> r = new ArrayList<Emprestimo>();
        for (int i = 0; i < movimentos.size(); i++) {
            Movimento m = movimentos.get(i);
            if (m instanceof Emprestimo && ((Emprestimo) m).isAtrasado()) {
                r.add((Emprestimo) m);
            }
        }
        return r;
    }

    public ArrayList<Movimento> historicoFilme(int codFilme) throws FilmeNaoEncontradoException {
        Filme f = procurarFilme(codFilme);
        ArrayList<Movimento> r = new ArrayList<Movimento>();
        for (int i = 0; i < movimentos.size(); i++) {
            if (movimentos.get(i).getFilme() == f) {
                r.add(movimentos.get(i));
            }
        }
        return r;
    }

    public ArrayList<Emprestimo> historicoAmigo(String alcunha) throws AmigoNaoEncontradoException {
        Amigo a = procurarAmigo(alcunha);
        ArrayList<Emprestimo> r = new ArrayList<Emprestimo>();
        for (int i = 0; i < movimentos.size(); i++) {
            Movimento m = movimentos.get(i);
            if (m instanceof Emprestimo && ((Emprestimo) m).getAmigo() == a) {
                r.add((Emprestimo) m);
            }
        }
        return r;
    }

    // nomes das sagas ja usadas, sem repetidos
    public ArrayList<String> sagasUsadas() {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < filmes.size(); i++) {
            String s = filmes.get(i).getSaga();
            if (!s.equals("") && !r.contains(s)) {
                r.add(s);
            }
        }
        return r;
    }

    // ================= ESTATISTICAS =================

    public double totalGanho() {
        double total = 0;
        for (int i = 0; i < movimentos.size(); i++) {
            if (movimentos.get(i) instanceof Venda) {
                total = total + ((Venda) movimentos.get(i)).getPreco();
            }
        }
        return total;
    }

    public double totalGasto() {
        double total = 0;
        for (int i = 0; i < movimentos.size(); i++) {
            if (movimentos.get(i) instanceof Aquisicao) {
                total = total + ((Aquisicao) movimentos.get(i)).getPreco();
            }
        }
        return total;
    }

    public int contarPorGenero(String genero) {
        return pesquisarPorGenero(genero).size();
    }

    // genero com mais filmes; null se nenhum filme tiver generos (algoritmo do maximo)
    public String generoFavorito() {
        String melhor = null;
        int max = 0;
        for (int i = 0; i < Filme.GENEROS.length; i++) {
            int n = contarPorGenero(Filme.GENEROS[i]);
            if (n > max) {
                max = n;
                melhor = Filme.GENEROS[i];
            }
        }
        return melhor;
    }

    // saga com mais filmes; null se nao houver sagas
    public String sagaComMaisFilmes() {
        ArrayList<String> sagas = sagasUsadas();
        String melhor = null;
        int max = 0;
        for (int i = 0; i < sagas.size(); i++) {
            int n = pesquisarPorSaga(sagas.get(i)).size();
            if (n > max) {
                max = n;
                melhor = sagas.get(i);
            }
        }
        return melhor;
    }

    public ArrayList<Filme> filmesNuncaEmprestados() {
        ArrayList<Filme> r = new ArrayList<Filme>();
        for (int i = 0; i < filmes.size(); i++) {
            Filme f = filmes.get(i);
            boolean emprestado = false;
            for (int j = 0; j < movimentos.size() && !emprestado; j++) {
                if (movimentos.get(j) instanceof Emprestimo && movimentos.get(j).getFilme() == f) {
                    emprestado = true;
                }
            }
            if (!emprestado && f.podeEmprestar()) {
                r.add(f);
            }
        }
        return r;
    }

    // amigo com mais emprestimos; null se ainda nao houve emprestimos
    public Amigo amigoComMaisEmprestimos() {
        Amigo melhor = null;
        int max = 0;
        for (int i = 0; i < amigos.size(); i++) {
            int n = 0;
            for (int j = 0; j < movimentos.size(); j++) {
                Movimento m = movimentos.get(j);
                if (m instanceof Emprestimo && ((Emprestimo) m).getAmigo() == amigos.get(i)) {
                    n++;
                }
            }
            if (n > max) {
                max = n;
                melhor = amigos.get(i);
            }
        }
        return melhor;
    }
}
