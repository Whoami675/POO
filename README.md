# POO 2026/27 – Trabalho Prático G04 – T04 "Os meus filmes"

Grupo G04:
- 54321 – Maria Terrinha
- 54113 – João Belo
- 54542 – Rodrigo Quadrado
- 53715 – Afonso Dinis

## Correr

É preciso o JavaFX SDK (ex: `javafx-sdk-21`). Trocar `CAMINHO` pela pasta `lib` do SDK.

```
javac -encoding UTF-8 --module-path CAMINHO --add-modules javafx.controls,javafx.fxml -d bin *.java
cp Janela.fxml bin/
java -cp bin Main                                                                  # consola
java --module-path CAMINHO --add-modules javafx.controls,javafx.fxml -cp bin MainFX  # interface gráfica
```

Correr na pasta do projeto: os dados ficam em `filmes.dat` (já traz dados de exemplo).
No Eclipse/VS Code: adicionar os JARs do JavaFX e os VM arguments `--module-path CAMINHO --add-modules javafx.controls,javafx.fxml`.
