package DataBase_Lista_Empresa;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebasecurso2.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import database_lista_funcionario.DatabaseListaFuncionarioActivity;
import java.util.ArrayList;
import java.util.List;

public class DatabaseListaEmpresaActivity extends AppCompatActivity
        implements RecyclerView_ListaEmpresa.ClickEmpresa, ValueEventListener {
    private final List<Empresa> empresas = new ArrayList<>();
    private DatabaseReference referencia;
    private RecyclerView_ListaEmpresa adaptador;
    private TextView estado;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.database_lista_empresa_activity);
        estado = findViewById(R.id.estado_empresas);
        RecyclerView lista = findViewById(R.id.recyclerView_Database_Empresa_Lista);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new RecyclerView_ListaEmpresa(this, empresas, this);
        lista.setAdapter(adaptador);
        referencia = FirebaseDatabase.getInstance().getReference().child("BD").child("Empresas");
    }

    @Override protected void onStart() {
        super.onStart();
        referencia.addValueEventListener(this);
    }

    @Override protected void onStop() {
        referencia.removeEventListener(this);
        super.onStop();
    }

    @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
        empresas.clear();
        for (DataSnapshot item : snapshot.getChildren()) {
            Object nome = item.child("nome").getValue();
            if (item.getKey() == null || !(nome instanceof String) || ((String) nome).trim().isEmpty()) {
                continue;
            }
            empresas.add(new Empresa((String) nome, item.getKey()));
        }
        adaptador.notifyDataSetChanged();
        estado.setText(R.string.sem_empresas);
        estado.setVisibility(empresas.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override public void onCancelled(@NonNull DatabaseError erro) {
        empresas.clear();
        adaptador.notifyDataSetChanged();
        estado.setText(R.string.erro_empresas);
        estado.setVisibility(View.VISIBLE);
    }

    @Override public void click_Empresa(Empresa empresa) {
        Intent intent = new Intent(this, DatabaseListaFuncionarioActivity.class);
        intent.putExtra("empresa", empresa);
        startActivity(intent);
    }
}
