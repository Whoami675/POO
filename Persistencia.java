import java.io.*;

// Um unico writeObject: as referencias cruzadas (o filme do emprestimo e o do catalogo) sao repostas (T09)
public class Persistencia {
    public static void guardar(ColecaoFilmes c, File f) throws IOException {
        ObjectOutputStream os = new ObjectOutputStream(new FileOutputStream(f));
        os.writeObject(c);
        os.close();
    }

    // primeira execucao: se o ficheiro nao existir, comeca com uma colecao vazia
    public static ColecaoFilmes carregar(File f) throws IOException, ClassNotFoundException {
        if (!f.exists()) {
            return new ColecaoFilmes();
        }
        ObjectInputStream is = new ObjectInputStream(new FileInputStream(f));
        ColecaoFilmes c = (ColecaoFilmes) is.readObject();
        is.close();
        return c;
    }
}
