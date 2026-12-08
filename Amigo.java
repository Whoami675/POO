import java.io.*;

public class Amigo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;
    private String alcunha;    // identifica o amigo: e unica (a ColecaoFilmes garante isso)
    private String email;      // opcional: "" = nao indicado
    private long telefone;     // opcional: 0 = nao indicado

    // so com os dados obrigatorios
    public Amigo(String nome, String alcunha) {
        this.nome = nome;
        this.alcunha = alcunha;
        this.email = "";
        this.telefone = 0;
    }

    // com todos os dados: reaproveita o de cima com this(...)
    public Amigo(String nome, String alcunha, String email, long telefone) {
        this(nome, alcunha);
        this.email = email;
        this.telefone = telefone;
    }

    public String getNome()                  { return nome; }
    public void setNome(String nome)         { this.nome = nome; }
    // alcunha: so getter, porque e o que identifica o amigo
    public String getAlcunha()               { return alcunha; }
    public String getEmail()                 { return email; }
    public void setEmail(String email)       { this.email = email; }
    public long getTelefone()                { return telefone; }
    public void setTelefone(long telefone)   { this.telefone = telefone; }

    public String toString() {
        String s = alcunha + " (" + nome + ")";
        if (!email.equals("")) {
            s = s + " | " + email;
        }
        if (telefone != 0) {
            s = s + " | " + telefone;
        }
        return s;
    }

    public boolean equals(Object obj) {
        boolean iguais = false;
        if (obj != null && this.getClass() == obj.getClass()) {
            Amigo a = (Amigo) obj;
            iguais = this.nome.equals(a.nome) && this.alcunha.equals(a.alcunha)
                     && this.email.equals(a.email) && this.telefone == a.telefone;
        }
        return iguais;
    }

    public Object clone() {
        return new Amigo(this.nome, this.alcunha, this.email, this.telefone);
    }
}
