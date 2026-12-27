# Laboratório Android com Firebase

**Android · Java · Firebase**

A tela inicial reúne exemplos de leitura, gravação e remoção de registros. Outras telas exploram listas de empresas e funcionários, transferência de arquivos e geração de PDF.

## Por onde começar

- [app/src/main/java/com/example/firebasecurso2/MainActivity.java](./app/src/main/java/com/example/firebasecurso2/MainActivity.java)
- [app/src/main/java/DataBase/LerGravarExcluirActivity.java](./app/src/main/java/DataBase/LerGravarExcluirActivity.java)
- [app/src/main/java/storage/StorageUploadActivity.java](./app/src/main/java/storage/StorageUploadActivity.java)

## Execução local

```bash
sh gradlew :app:assembleDebug
```

## Como conferir

Abra o projeto no Android Studio e confira a compatibilidade do JDK com o Gradle do repositório. Use um projeto Firebase de teste e dados fictícios. Cadastre um registro, recarregue a lista e remova apenas o registro criado.
