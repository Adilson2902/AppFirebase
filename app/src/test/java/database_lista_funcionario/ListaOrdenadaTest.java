package database_lista_funcionario;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class ListaOrdenadaTest {
    @Test public void sincronizaSemDuplicatas() {
        ListaOrdenada<String> lista = new ListaOrdenada<>();
        lista.atualizar("a", null, "Ana");
        lista.atualizar("b", "a", "Bia");
        lista.atualizar("a", null, "Ana 2");
        assertEquals(Arrays.asList("Ana 2", "Bia"), lista.dados());
        lista.atualizar("b", null, "Bia");
        assertEquals(Arrays.asList("Bia", "Ana 2"), lista.dados());
        assertEquals(-1, lista.remover("x"));
        assertEquals(1, lista.remover("a"));
        lista.limpar();
        assertTrue(lista.dados().isEmpty());
        lista.atualizar("b", null, "Bia");
        assertEquals(Arrays.asList("Bia"), lista.dados());
    }
}
