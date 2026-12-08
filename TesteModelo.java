// Teste da F1: clone cria um objeto NOVO (== false) com o MESMO conteudo (equals true)
public class TesteModelo {
    public static void main(String[] args) throws DadosInvalidosException {
        Localizacao l1 = new Localizacao("Quarto", 2);
        Localizacao l2 = (Localizacao) l1.clone();
        Localizacao l3 = new Localizacao("Gaveta da cómoda");
        System.out.println(l1 + " | " + l3);
        System.out.println("Localizacao: equals=" + l1.equals(l2) + " ==" + (l1 == l2));
        try {
            new Localizacao("Cozinha", 1);
            System.out.println("FALHOU: estante Cozinha devia dar exceção");
        } catch (DadosInvalidosException e) {
            System.out.println("ok: " + e.getMessage());
        }
        try {
            new Localizacao("Sala", 9);
            System.out.println("FALHOU: prateleira 9 devia dar exceção");
        } catch (DadosInvalidosException e) {
            System.out.println("ok: " + e.getMessage());
        }
        try {
            new Localizacao("");
            System.out.println("FALHOU: outro sítio vazio devia dar exceção");
        } catch (DadosInvalidosException e) {
            System.out.println("ok: " + e.getMessage());
        }

        Amigo a1 = new Amigo("Ana Silva", "Aninhas", "ana@mail.pt", 912345678L);
        Amigo a2 = (Amigo) a1.clone();
        Amigo a3 = new Amigo("Rui Costa", "Ruca");          // sem email nem telefone
        System.out.println(a1);
        System.out.println(a3);
        System.out.println("Amigo: equals=" + a1.equals(a2) + " ==" + (a1 == a2));
        System.out.println("equals(null)=" + a1.equals(null) + " equals(outra classe)=" + a1.equals(l1));

        // F4: lancar e apanhar uma excecao propria
        try {
            validarAlcunha("");
            System.out.println("ERRO: devia ter lancado a excecao");
        }
        catch (DadosInvalidosException e) {
            System.out.println("Apanhada: " + e.getMessage());
        }
        finally {
            System.out.println("finally corre sempre");
        }
    }

    // so para o teste: o metodo verdadeiro fica na ColecaoFilmes (F5)
    static void validarAlcunha(String alcunha) throws DadosInvalidosException {
        if (alcunha.equals("")) {
            throw new DadosInvalidosException("A alcunha e obrigatoria");
        }
    }
}
