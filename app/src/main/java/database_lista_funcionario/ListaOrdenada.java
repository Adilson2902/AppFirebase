package database_lista_funcionario;

import java.util.ArrayList;
import java.util.List;

/** Mantém a mesma lista usada pelo adaptador. A chave identifica o registro. */
final class ListaOrdenada<T> {
    private final List<String> chaves = new ArrayList<>();
    private final List<T> dados = new ArrayList<>();

    List<T> dados() { return dados; }

    void atualizar(String chave, String anterior, T valor) {
        if (chave == null || valor == null) return;
        remover(chave);
        int indice = anterior == null ? 0 : chaves.indexOf(anterior) + 1;
        if (anterior != null && indice == 0) indice = dados.size();
        chaves.add(indice, chave);
        dados.add(indice, valor);
    }

    int remover(String chave) {
        int indice = chaves.indexOf(chave);
        if (indice >= 0) {
            chaves.remove(indice);
            dados.remove(indice);
        }
        return indice;
    }

    void limpar() {
        chaves.clear();
        dados.clear();
    }
}
