import java.util.ArrayList;

// Teste da F2: validacoes, generos, sagas, clone sem aliasing e polimorfismo
public class TesteFilme {
    public static void main(String[] args) {
        try {
            FilmeFisico f1 = new FilmeFisico(1, "Harry Potter e o Prisioneiro de Azkaban", "Alfonso Cuarón",
                                             2004, 142, 7.9, "Blu-ray", new Localizacao("Quarto", 2));
            f1.setSaga("Harry Potter", 3);
            f1.adicionarGenero("Aventura");
            f1.adicionarGenero("Família");
            f1.adicionarGenero("Fantasia");
            f1.adicionarGenero("Mistério");
            FilmeDigital f2 = new FilmeDigital(2, "Interstellar", "Christopher Nolan", 2014, 169, 8.7, "Netflix");
            System.out.println(f1);
            System.out.println(f2);

            // polimorfismo: a lista e de Filme, mas cada um responde como a sua classe
            ArrayList<Filme> lista = new ArrayList<Filme>();
            lista.add(f1);
            lista.add(f2);
            for (int i = 0; i < lista.size(); i++) {
                System.out.println(lista.get(i).getTitulo() + " pode emprestar? " + lista.get(i).podeEmprestar());
            }

            // clone: igual em conteudo, objeto diferente, e sem partilhar a localizacao nem os generos
            FilmeFisico c = (FilmeFisico) f1.clone();
            System.out.println("clone: equals=" + f1.equals(c) + " ==" + (f1 == c));
            c.removerGenero("Mistério");
            System.out.println("original depois de mudar o clone: generos " + f1.getGeneros());
            System.out.println("fisico.equals(digital)=" + f1.equals(f2));

            // erros: cada um deve lancar DadosInvalidosException
            try {
                f1.adicionarGenero("Drama");
                System.out.println("FALHOU (5.º género): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (5.º género): " + e.getMessage());
            }
            try {
                f2.adicionarGenero("Drama"); f2.adicionarGenero("Drama");
                System.out.println("FALHOU (género repetido): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (género repetido): " + e.getMessage());
            }
            try {
                f2.adicionarGenero("Cowboys");
                System.out.println("FALHOU (género fora da lista): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (género fora da lista): " + e.getMessage());
            }
            try {
                f2.setClassificacao(11);
                System.out.println("FALHOU (classificação 11): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (classificação 11): " + e.getMessage());
            }
            try {
                f2.setAno(1500);
                System.out.println("FALHOU (ano 1500): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (ano 1500): " + e.getMessage());
            }
            try {
                f1.setFormato("Cassete");
                System.out.println("FALHOU (formato Cassete): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (formato Cassete): " + e.getMessage());
            }
            try {
                f2.setPlataforma("YouTube");
                System.out.println("FALHOU (plataforma YouTube): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (plataforma YouTube): " + e.getMessage());
            }
            try {
                f2.setSaga("Batman", 0);
                System.out.println("FALHOU (saga sem número): não lançou exceção");
            }
            catch (DadosInvalidosException e) {
                System.out.println("ok (saga sem número): " + e.getMessage());
            }
        }
        catch (DadosInvalidosException e) {
            System.out.println("ERRO inesperado: " + e.getMessage());
        }
    }

}
