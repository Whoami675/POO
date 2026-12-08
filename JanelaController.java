import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

// Controlador da Janela.fxml: tal como o MenuConsola, so le os campos, chama a ColecaoFilmes
// e mostra o resultado ou o getMessage() da excecao. As regras estao todas na ColecaoFilmes.
public class JanelaController {
    private static final File FICHEIRO = new File("filmes.dat");
    private ColecaoFilmes colecao;

    // Filmes
    @FXML private ListView<Filme> lstFilmes;
    @FXML private ComboBox<String> cbTipo, cbFormato, cbPlataforma, cbSaga;
    @FXML private ComboBox<String> cbLocal;
    @FXML private ComboBox<Integer> cbPrateleira;
    @FXML private TextField txtTitulo, txtRealizador, txtAno, txtDuracao, txtClassificacao, txtOutroSitio,
                            txtNumeroSaga, txtIdioma, txtIdade, txtNotas, txtPreco, txtOrigem;
    @FXML private ListView<String> lstGeneros;
    @FXML private TextArea txtAtores, txtLegendas;
    @FXML private DatePicker dpAquisicao;
    // Amigos
    @FXML private ListView<Amigo> lstAmigos;
    @FXML private TextField txtNome, txtAlcunha, txtEmail, txtTelefone;
    // Movimentos
    @FXML private ListView<Movimento> lstMovimentos;
    @FXML private ComboBox<Filme> cbFilmeMov;
    @FXML private ComboBox<Amigo> cbAmigoMov;
    @FXML private DatePicker dpData, dpPrevista;
    @FXML private TextField txtPrecoVenda, txtComprador, txtMotivo;
    // Pesquisas e estatisticas
    @FXML private TextField txtFTitulo;
    @FXML private ComboBox<String> cbFRealizador, cbFAtor, cbFGenero, cbFSaga, cbFFormato, cbFPlataforma, cbFLocal, cbFEstado;
    @FXML private Label lblResultados;
    @FXML private ListView<Object> lstResultados;
    private static final String TODOS = "(todos)";
    private boolean aPreencherFiltros = false;     // evita pesquisar enquanto se enchem as listas
    @FXML private TextArea txtEstatisticas;

    // chamado sozinho pelo FXMLLoader depois de ligar os @FXML
    @FXML
    private void initialize() {
        try {
            colecao = Persistencia.carregar(FICHEIRO);
        }
        catch (Exception e) {
            // nao continuar: gravar por cima apagaria os dados que estao no ficheiro
            new Alert(Alert.AlertType.ERROR, "Não foi possível ler " + FICHEIRO + ": " + e.getMessage()).showAndWait();
            Platform.exit();
            return;
        }
        cbTipo.getItems().addAll("Físico", "Digital");
        cbTipo.setValue("Físico");
        cbFormato.getItems().addAll(FilmeFisico.FORMATOS);
        cbPlataforma.getItems().addAll(FilmeDigital.PLATAFORMAS);
        for (int i = 0; i < Localizacao.ESTANTES.length; i++) {
            cbLocal.getItems().add("Estante (" + Localizacao.ESTANTES[i] + ")");
        }
        cbLocal.getItems().add("Outro sítio");
        cbLocal.getSelectionModel().select(0);
        for (int p = 1; p <= Localizacao.MAX_PRATELEIRA; p++) {
            cbPrateleira.getItems().add(p);
        }
        lstGeneros.getItems().addAll(Filme.GENEROS);
        lstGeneros.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        // nas caixas de escolha, o filme aparece numa linha so (o toString do Filme tem varias)
        cbFilmeMov.setConverter(new StringConverter<Filme>() {
            public String toString(Filme f) {
                return f == null ? "" : "[" + f.getCodigo() + "] " + f.getTitulo() + " (" + f.getEstado() + ")";
            }
            public Filme fromString(String s) {
                return null;
            }
        });
        dpAquisicao.setValue(LocalDate.now());
        dpData.setValue(LocalDate.now());
        onTipoMudou();
        atualizar();
    }

    // volta a mostrar as listas depois de cada alteracao e grava (para nao perder nada)
    private void atualizar() {
        lstFilmes.getItems().setAll(colecao.getFilmes());
        lstAmigos.getItems().setAll(colecao.getAmigos());
        lstMovimentos.getItems().setAll(colecao.getMovimentos());
        cbFilmeMov.getItems().setAll(colecao.getFilmes());
        cbAmigoMov.getItems().setAll(colecao.getAmigos());
        cbSaga.getItems().setAll(colecao.sagasUsadas());
        try {
            Persistencia.guardar(colecao, FICHEIRO);
        }
        catch (IOException e) {
            erro("ATENÇÃO: não foi possível gravar: " + e.getMessage());
        }
    }

    // ================= FILMES =================

    @FXML
    private void onTipoMudou() {
        boolean fisico = cbTipo.getValue().equals("Físico");
        cbFormato.setDisable(!fisico);
        cbLocal.setDisable(!fisico);
        cbPlataforma.setDisable(fisico);
        onLocalMudou();
    }

    // estante: escolhe-se a prateleira; outro sitio: escreve-se onde esta
    @FXML
    private void onLocalMudou() {
        boolean fisico = cbTipo.getValue().equals("Físico");
        boolean estante = cbLocal.getSelectionModel().getSelectedIndex() < Localizacao.ESTANTES.length;
        cbPrateleira.setDisable(!fisico || !estante);
        txtOutroSitio.setDisable(!fisico || estante);
    }

    @FXML
    private void onAdicionarFilme() {
        try {
            int codigo = colecao.getProximoCodigoFilme();
            String titulo = txtTitulo.getText().trim();
            String realizador = txtRealizador.getText().trim();
            int ano = lerInt(txtAno, "Ano");
            int duracao = lerInt(txtDuracao, "Duração");
            double classificacao = lerDouble(txtClassificacao, "Classificação");
            Filme f;
            if (cbTipo.getValue().equals("Físico")) {
                if (cbFormato.getValue() == null) {
                    throw new DadosInvalidosException("Escolha o formato");
                }
                Localizacao l;
                int onde = cbLocal.getSelectionModel().getSelectedIndex();
                if (onde < Localizacao.ESTANTES.length) {
                    if (cbPrateleira.getValue() == null) {
                        throw new DadosInvalidosException("Escolha a prateleira");
                    }
                    l = new Localizacao(Localizacao.ESTANTES[onde], cbPrateleira.getValue());
                } else {
                    l = new Localizacao(txtOutroSitio.getText().trim());
                }
                f = new FilmeFisico(codigo, titulo, realizador, ano, duracao, classificacao, cbFormato.getValue(), l);
            } else {
                if (cbPlataforma.getValue() == null) {
                    throw new DadosInvalidosException("Escolha a plataforma");
                }
                f = new FilmeDigital(codigo, titulo, realizador, ano, duracao, classificacao, cbPlataforma.getValue());
            }
            ArrayList<String> generos = new ArrayList<String>(lstGeneros.getSelectionModel().getSelectedItems());
            for (int i = 0; i < generos.size(); i++) {
                f.adicionarGenero(generos.get(i));       // o 5.o lanca DadosInvalidosException
            }
            String saga = cbSaga.getEditor().getText().trim();
            if (!saga.equals("")) {
                f.setSaga(saga, lerInt(txtNumeroSaga, "Número na saga"));
            }
            f.setIdioma(txtIdioma.getText().trim());
            f.setIdadeMinima(lerInt(txtIdade, "Idade mínima"));
            f.setAtores(linhas(txtAtores));
            f.setLegendas(linhas(txtLegendas));
            f.setNotasPessoais(txtNotas.getText().trim());
            colecao.registarAquisicao(f, lerData(dpAquisicao, "Data da aquisição"),
                                      lerDouble(txtPreco, "Preço"), txtOrigem.getText().trim());
            atualizar();
            limparFormularioFilme();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private void limparFormularioFilme() {
        txtTitulo.clear(); txtRealizador.clear(); txtAno.clear(); txtDuracao.clear(); txtClassificacao.clear();
        txtOutroSitio.clear(); cbPrateleira.setValue(null); txtNumeroSaga.clear(); txtIdioma.clear();
        txtIdade.setText("0"); txtNotas.clear(); txtPreco.setText("0"); txtOrigem.clear();
        txtAtores.clear(); txtLegendas.clear();
        cbSaga.getEditor().clear();
        lstGeneros.getSelectionModel().clearSelection();
    }

    @FXML
    private void onHistoricoFilme() {
        Filme f = lstFilmes.getSelectionModel().getSelectedItem();
        if (f == null) {
            erro("Selecione um filme na lista");
            return;
        }
        try {
            mostrarLista("Histórico de " + f.getTitulo(), colecao.historicoFilme(f.getCodigo()));
        }
        catch (FilmeNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    // ================= AMIGOS =================

    @FXML
    private void onRegistarAmigo() {
        try {
            long telefone = 0;
            if (!txtTelefone.getText().trim().equals("")) {
                telefone = lerLong(txtTelefone, "Telefone");
            }
            colecao.registarAmigo(new Amigo(txtNome.getText().trim(), txtAlcunha.getText().trim(),
                                            txtEmail.getText().trim(), telefone));
            atualizar();
            txtNome.clear(); txtAlcunha.clear(); txtEmail.clear(); txtTelefone.clear();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void onHistoricoAmigo() {
        Amigo a = lstAmigos.getSelectionModel().getSelectedItem();
        if (a == null) {
            erro("Selecione um amigo na lista");
            return;
        }
        try {
            mostrarLista("Empréstimos a " + a.getAlcunha(), colecao.historicoAmigo(a.getAlcunha()));
        }
        catch (AmigoNaoEncontradoException e) {
            erro(e.getMessage());
        }
    }

    // ================= MOVIMENTOS =================

    @FXML
    private void onEmprestar() {
        try {
            if (cbAmigoMov.getValue() == null) {
                throw new DadosInvalidosException("Escolha o amigo");
            }
            colecao.emprestar(filmeEscolhido().getCodigo(), cbAmigoMov.getValue().getAlcunha(),
                              lerData(dpData, "Data"), lerData(dpPrevista, "Devolução prevista"));
            atualizar();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void onDevolver() {
        try {
            colecao.devolver(filmeEscolhido().getCodigo(), lerData(dpData, "Data"));
            atualizar();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void onVender() {
        try {
            colecao.vender(filmeEscolhido().getCodigo(), lerData(dpData, "Data"),
                           lerDouble(txtPrecoVenda, "Preço da venda"), txtComprador.getText().trim());
            atualizar();
            txtPrecoVenda.clear(); txtComprador.clear();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    @FXML
    private void onDesaparecer() {
        try {
            colecao.registarDesaparecimento(filmeEscolhido().getCodigo(), lerData(dpData, "Data"),
                                            txtMotivo.getText().trim());
            atualizar();
            txtMotivo.clear();
        }
        catch (Exception e) {
            erro(e.getMessage());
        }
    }

    private Filme filmeEscolhido() throws DadosInvalidosException {
        if (cbFilmeMov.getValue() == null) {
            throw new DadosInvalidosException("Escolha o filme");
        }
        return cbFilmeMov.getValue();
    }

    // ================= PESQUISAS =================

    // ao abrir o separador: enche os filtros com os valores que existem na colecao
    @FXML
    private void onAbrirPesquisas() {
        if (colecao == null || cbFRealizador == null) {
            return;     // o separador e selecionado antes de o initialize correr
        }
        aPreencherFiltros = true;
        preencher(cbFRealizador, colecao.realizadoresUsados());
        preencher(cbFAtor, colecao.atoresUsados());
        preencher(cbFGenero, lista(Filme.GENEROS));
        preencher(cbFSaga, colecao.sagasUsadas());
        ArrayList<String> formatos = lista(FilmeFisico.FORMATOS);
        formatos.add("Digital");
        preencher(cbFFormato, formatos);
        preencher(cbFPlataforma, lista(FilmeDigital.PLATAFORMAS));
        preencher(cbFLocal, colecao.locaisUsados());
        preencher(cbFEstado, lista(new String[]{Filme.DISPONIVEL, Filme.EMPRESTADO, Filme.VENDIDO, Filme.DESAPARECIDO}));
        aPreencherFiltros = false;
        onPesquisar();
    }

    // "(todos)" + valores pela ordem em que foram inseridos; mantem a escolha anterior se ainda existir
    private void preencher(ComboBox<String> cb, ArrayList<String> valores) {
        String antes = cb.getValue();
        cb.getItems().setAll(TODOS);
        cb.getItems().addAll(valores);
        cb.setValue(antes != null && cb.getItems().contains(antes) ? antes : TODOS);
    }

    private ArrayList<String> lista(String[] v) {
        ArrayList<String> r = new ArrayList<String>();
        for (int i = 0; i < v.length; i++) {
            r.add(v[i]);
        }
        return r;
    }

    // valor do filtro para a ColecaoFilmes: "" quando e "(todos)"
    private String filtro(ComboBox<String> cb) {
        return cb.getValue() == null || cb.getValue().equals(TODOS) ? "" : cb.getValue();
    }

    @FXML
    private void onPesquisar() {
        if (aPreencherFiltros) {
            return;
        }
        ArrayList<Filme> r = colecao.pesquisar(txtFTitulo.getText().trim(), filtro(cbFRealizador), filtro(cbFAtor),
                                               filtro(cbFGenero), filtro(cbFSaga), filtro(cbFFormato),
                                               filtro(cbFPlataforma), filtro(cbFLocal), filtro(cbFEstado));
        lstResultados.getItems().setAll(r);
        lblResultados.setText(r.size() + " filme(s)");
    }

    @FXML
    private void onLimparFiltros() {
        aPreencherFiltros = true;
        txtFTitulo.clear();
        ComboBox[] todos = {cbFRealizador, cbFAtor, cbFGenero, cbFSaga, cbFFormato, cbFPlataforma, cbFLocal, cbFEstado};
        for (int i = 0; i < todos.length; i++) {
            todos[i].setValue(TODOS);
        }
        aPreencherFiltros = false;
        onPesquisar();
    }

    @FXML
    private void onAtrasados() {
        ArrayList<Emprestimo> e = colecao.emprestimosAtrasados();
        lstResultados.getItems().setAll(e);
        lblResultados.setText(e.size() + " empréstimo(s) atrasado(s)");
    }

    // ================= ESTATISTICAS =================

    @FXML
    private void onAtualizarEstatisticas() {
        if (colecao == null || txtEstatisticas == null) {
            return;     // o separador e selecionado antes de o initialize correr
        }
        String gf = colecao.generoFavorito();
        String sg = colecao.sagaComMaisFilmes();
        Amigo a = colecao.amigoComMaisEmprestimos();
        String s = "Total ganho com vendas:     " + colecao.totalGanho() + " €\n"
                 + "Total gasto em aquisições:  " + colecao.totalGasto() + " €\n"
                 + "Género favorito:            " + (gf == null ? "-" : gf) + "\n"
                 + "Saga com mais filmes:       " + (sg == null ? "-" : sg) + "\n"
                 + "Amigo com mais empréstimos: " + (a == null ? "-" : a.getAlcunha()) + "\n\n"
                 + "Filmes por género:\n";
        for (int i = 0; i < Filme.GENEROS.length; i++) {
            int n = colecao.contarPorGenero(Filme.GENEROS[i]);
            if (n > 0) {
                s = s + "   " + Filme.GENEROS[i] + ": " + n + "\n";
            }
        }
        s = s + "\nFilmes nunca emprestados:\n";
        ArrayList<Filme> nunca = colecao.filmesNuncaEmprestados();
        for (int i = 0; i < nunca.size(); i++) {
            s = s + "   [" + nunca.get(i).getCodigo() + "] " + nunca.get(i).getTitulo() + "\n";
        }
        txtEstatisticas.setText(s);
    }

    // ================= AUXILIARES =================

    private int lerInt(TextField campo, String nome) throws DadosInvalidosException {
        try {
            return Integer.parseInt(campo.getText().trim());
        }
        catch (NumberFormatException e) {
            throw new DadosInvalidosException(nome + ": escreva um número inteiro");
        }
    }

    private long lerLong(TextField campo, String nome) throws DadosInvalidosException {
        try {
            return Long.parseLong(campo.getText().trim());
        }
        catch (NumberFormatException e) {
            throw new DadosInvalidosException(nome + ": escreva só algarismos");
        }
    }

    private double lerDouble(TextField campo, String nome) throws DadosInvalidosException {
        try {
            return Double.parseDouble(campo.getText().trim().replace(',', '.'));
        }
        catch (NumberFormatException e) {
            throw new DadosInvalidosException(nome + ": escreva um número");
        }
    }

    // o DatePicker da um LocalDate; guardamos LocalDateTime (inicio do dia)
    private LocalDateTime lerData(DatePicker dp, String nome) throws DadosInvalidosException {
        if (dp.getValue() == null) {
            throw new DadosInvalidosException(nome + ": escolha a data");
        }
        return dp.getValue().atStartOfDay();
    }

    // uma entrada por linha; ignora linhas vazias
    private ArrayList<String> linhas(TextArea area) {
        ArrayList<String> r = new ArrayList<String>();
        for (CharSequence linha : area.getParagraphs()) {
            String s = linha.toString().trim();
            if (!s.equals("")) {
                r.add(s);
            }
        }
        return r;
    }

    private void mostrarLista(String titulo, ArrayList<? extends Movimento> lista) {
        String s = "";
        for (int i = 0; i < lista.size(); i++) {
            s = s + lista.get(i) + "\n";
        }
        TextArea area = new TextArea(lista.isEmpty() ? "(nenhum)" : s);
        area.setEditable(false);
        area.setPrefSize(800, 300);
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(titulo);
        a.getDialogPane().setContent(area);
        a.showAndWait();
    }

    private void erro(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
}
