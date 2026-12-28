# Laboratório Android com Firebase

**Android · Java · Firebase**

A tela inicial reúne exemplos de leitura, gravação e remoção de registros. Outras telas exploram listas de empresas e funcionários, transferência de arquivos e geração de PDF.

## Sincronização dos funcionários

A tela segue a ordem das chaves recebidas do Firebase. Eventos repetidos atualizam o mesmo registro, inclusive quando ele muda de posição. Ao sair da tela, a atividade desliga o ouvinte e esvazia a lista. Ao retornar, ela refaz a assinatura. O teste `ListaOrdenadaTest` cobre o comportamento da coleção sem conexão externa.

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

## Inspetor de empresas

Confira os vínculos de funcionários e a qualidade dos cadastros antes de testar a lista no Android.

Baixe o repositório e abra [o painel local](empresas/index.html) no navegador. O exemplo já vem preenchido. Use um JSON de teste com BD.Empresas e a coleção Funcionarios dentro de cada empresa. Também aceita a raiz Empresas. Use **Fixar referência**, altere os parâmetros e clique em **Analisar** para comparar os indicadores.

Até 500 empresas e 5000 funcionários. A presença de urlimagem é avaliada sem abrir endereços. O relatório oculta os nomes de funcionários e, por padrão, os de empresas. Use apenas simulações. A análise roda localmente e não altera a aplicação. Use dados fictícios. O CSV respeita a busca e a ordenação. O JSON inclui toda a entrada e os parâmetros.

Para testar o cálculo com Node.js 18 ou superior, execute `node --test empresas/empresas.test.cjs`.
