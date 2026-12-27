package database_lista_funcionario;

import android.content.Intent;

import android.graphics.Bitmap;

import android.net.Uri;
import android.os.AsyncTask;

import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.example.firebasecurso2.R;
import DataBase_Lista_Empresa.Empresa;
import Util.DialogAlerta;
import Util.DialogProgress;
import androidx.appcompat.app.AlertDialog;
import Util.Util;
import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;

import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class DatabaseListaFuncionarioActivity extends AppCompatActivity implements View.OnClickListener, RecyclerView_ListaFuncionario.ClickFuncionario {

    private LinearLayout linearLayout;
    private ImageView imageView_LimparCampos;

    private EditText editText_Nome;
    private EditText editText_Idade;

    private Button button_Salvar;
    private ImageView imageView_Galeria;

    private RecyclerView recyclerView;
    private RecyclerView_ListaFuncionario recyclerView_listaFuncionario;
    private List<Funcionario> funcionarios = new ArrayList<Funcionario>();

    private FirebaseDatabase database;
    private FirebaseStorage storage;

    private Uri uri_imagem = null;

    private ChildEventListener childEventListener;
    private DatabaseReference reference_database;
    private List<String> keys = new ArrayList<String>();

    private Empresa empresa;
    private DialogProgress progress;
    private boolean imagem_Selecionada = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.database_lista_funcionario_activity);

        linearLayout = (LinearLayout)findViewById(R.id.linearLayout_Database_Funcionario);
        imageView_LimparCampos = (ImageView)findViewById(R.id.imageView_Database_Funcionario_LimparCampos);

        editText_Nome = (EditText)findViewById(R.id.editText_Database_Funcionario_Nome);
        editText_Idade = (EditText)findViewById(R.id.editText_Database_Funcionario_Idade);

        button_Salvar = (Button)findViewById(R.id.button_Database_Funcionario_Salvar);
        imageView_Galeria = (ImageView)findViewById(R.id.imageView_Database_Funcionario_Imagem);

        recyclerView = (RecyclerView)findViewById(R.id.recyclerView_Database_Funcionario_Lista);

        imageView_LimparCampos.setOnClickListener(this);
        button_Salvar.setOnClickListener(this);
        imageView_Galeria.setOnClickListener(this);

        database = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();

        empresa = getIntent().getParcelableExtra("empresa");
        if (empresa == null || empresa.getId() == null || empresa.getNome() == null) {
            Toast.makeText(this, R.string.empresa_invalida, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        setTitle(empresa.getNome());

        iniciarRecyclerView();

    }

    private void iniciarRecyclerView(){

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView_listaFuncionario = new RecyclerView_ListaFuncionario(getBaseContext(),funcionarios,this);
        recyclerView.setAdapter(recyclerView_listaFuncionario);

    }

    //------------------------------------------TRATAMENTO DE CLICKS-----------------------------------------------
    @Override
    public void onClick(View v) {

        switch (v.getId()){

            case R.id.imageView_Database_Funcionario_LimparCampos:

                limparCampos();

                break;

            case R.id.button_Database_Funcionario_Salvar:

                buttonSalvar();

                break;

            case R.id.imageView_Database_Funcionario_Imagem:

                obterImagem_Galeria();

                break;

        }

    }

    private void buttonSalvar(){

        String nome = editText_Nome.getText().toString();

        String idade_String = editText_Idade.getText().toString();

        if(Util.verificar_campos(getBaseContext(),nome,idade_String)){

            final int idade;
            try {
                idade = Integer.parseInt(idade_String);
                if (idade < 0) throw new NumberFormatException();
            } catch (NumberFormatException erro) {
                editText_Idade.setError(getString(R.string.idade_invalida));
                return;
            }

            if(imagem_Selecionada){

                salvarDadosStorage(nome,idade);

            }else{

                DialogAlerta alerta = new DialogAlerta("Imagem - Erro","É obrigatorio escolher uma imagem para Salvar os dados do Funcionário");
                alerta.show(getSupportFragmentManager(),"1");
            }

        }

    }

    //-----------------------------------------------MENU-----------------------------------------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.menu_database_lista_funcionario,menu);

        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        switch (item.getItemId()){

            case R.id.item_esconder_layout:

                linearLayout.setVisibility(View.GONE);

                return true;

            case R.id.item_mostrar_layout:

                linearLayout.setVisibility(View.VISIBLE);

                return true;

            case R.id.item_criar_pdf_funcionarios:

                itemCriarPdf();

                return true;

        }

        return super.onOptionsItemSelected(item);
    }

    private void itemCriarPdf(){

        if(funcionarios.size() > 0){

            new GerarPDF().execute();

        }else{

            DialogAlerta alerta = new DialogAlerta("Erro ao gerar PDF","Não existem Funcionários para gerar o Relatório PDF");
            alerta.show(getSupportFragmentManager(),"1");
        }

    }

    @Override
    public void click_Funcionario(Funcionario funcionario) {

        new AlertDialog.Builder(this)
                .setTitle(funcionario.getNome())
                .setMessage(getString(R.string.idade_funcionario, funcionario.getIdade()))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void obterImagem_Galeria(){

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.INTERNAL_CONTENT_URI);

        startActivityForResult(Intent.createChooser(intent,"Escolha uma Imagem"),0);

    }

    //---------------------------------------- REPOSTAS DE COMUNICACAO ----------------------------------------------------------------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(resultCode == RESULT_OK){

            if(requestCode == 0){ // RESPOSTA DA GALERIA

                if (data != null && data.getData() != null){ // CONTEUDO DA ESCOLHA DA IMAGEM DA GALERIA

                    imagem_Selecionada = false;
                    uri_imagem = data.getData();

                    Glide.with(getBaseContext()).asBitmap().load(uri_imagem).listener(new RequestListener<Bitmap>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {

                            Toast.makeText(getBaseContext(),"Erro ao carregar imagem",Toast.LENGTH_LONG).show();
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {

                            imagem_Selecionada = true;

                            return false;
                        }
                    }).into(imageView_Galeria);

                }else{

                    Toast.makeText(getBaseContext(),"Falha ao selecionar imagem",Toast.LENGTH_LONG).show();

                }
            }

        }
    }

    //----------------------------------------LIMPAR CAMPOS----------------------------------------------------------------

    private void limparCampos(){

        editText_Nome.setText("");
        editText_Idade.setText("");
        uri_imagem = null;
        imagem_Selecionada = false;

        imageView_Galeria.setImageResource(R.drawable.ic_galeria);

    }

    //---------------------------------------- SALVAR DADOS----------------------------------------------------------------

    private void salvarDadosStorage(final String nome, final int idade ){

        progress = new DialogProgress();
        progress.show(getSupportFragmentManager(),"2");

        StorageReference reference = storage.getReference().child("BD").child("empresas").child(empresa.getNome());

        final StorageReference nome_imagem = reference.child("CursoFirebase"+System.currentTimeMillis()+".jpg");

        Glide.with(getBaseContext()).asBitmap().load(uri_imagem).apply(new RequestOptions().override(1024,768))
                .listener(new RequestListener<Bitmap>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {

                        Toast.makeText(getBaseContext(),"Erro ao transformar imagem",Toast.LENGTH_LONG).show();

                        progress.dismiss();
                        return false;

                    }

                    @Override
                    public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {

                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

                        resource.compress(Bitmap.CompressFormat.JPEG,70, bytes);

                        ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes.toByteArray());

                        try {
                            bytes.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }

                        UploadTask uploadTask = nome_imagem.putStream(inputStream);

                        uploadTask.continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>(){

                            @Override
                            public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {

                                return nome_imagem.getDownloadUrl();
                            }

                        }).addOnCompleteListener(new OnCompleteListener<Uri>() {

                            @Override
                            public void onComplete(@NonNull Task<Uri> task) {

                                if(task.isSuccessful()){

                                    progress.dismiss();

                                    Uri uri = task.getResult();

                                    String url_imagem = uri.toString();

                                    salvarDadosDatabase(nome, idade, url_imagem);

                                }else{

                                    progress.dismiss();

                                    Toast.makeText(getBaseContext(),"Erro ao realizar Upload - Storage",Toast.LENGTH_LONG).show();
                                }

                            }
                        });

                        return false;
                    }
                }).submit();

    }

    private void salvarDadosDatabase(String nome, int idade, String urlimagem){

        progress = new DialogProgress();
        progress.show(getSupportFragmentManager(),"2");

        Funcionario funcionario = new Funcionario(nome,idade,urlimagem);

        DatabaseReference databaseReference = database.getReference().child("BD").child("Empresas").child(empresa.getId()).child("Funcionarios");

        databaseReference.push().setValue(funcionario).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if(task.isSuccessful()){

                    Toast.makeText(getBaseContext(),"Sucesso ao realizar Upload - Database",Toast.LENGTH_LONG).show();
                    progress.dismiss();

                }else{

                    Toast.makeText(getBaseContext(),"Erro ao realizar Upload - Database",Toast.LENGTH_LONG).show();
                    progress.dismiss();

                }

            }
        });
    }

    //------------------------------------------GERAR PDF----------------------------------------------------------------

    private File gerarPDF(List<Funcionario> dadosAtuais) throws DocumentException, IOException {
        File diretorio = new File(getCacheDir(), "relatorios");
        if (!diretorio.isDirectory() && !diretorio.mkdirs()) throw new IOException("Diretório indisponível");
        File pdf = File.createTempFile("RelatorioFuncionarios", ".pdf", diretorio);
        Document document = new Document();
        try (OutputStream outputStream = new FileOutputStream(pdf)) {
            PdfWriter.getInstance(document, outputStream);
            document.open();
            Font titulo = new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD);
            Font texto = new Font(Font.FontFamily.HELVETICA, 14, Font.NORMAL);
            Paragraph cabecalho = new Paragraph("Relatório de funcionários", titulo);
            cabecalho.setAlignment(Element.ALIGN_CENTER);
            document.add(cabecalho);

            PdfPTable tabela = new PdfPTable(2);
            tabela.setWidthPercentage(100);
            tabela.setSpacingBefore(30f);
            for (Funcionario funcionario : dadosAtuais) {
                String dados = "Nome: " + funcionario.getNome() + "\nIdade: " + funcionario.getIdade();
                PdfPCell celula = new PdfPCell(new Paragraph(dados, texto));
                celula.setPadding(10);
                celula.setBorder(Rectangle.NO_BORDER);
                tabela.addCell(celula);
            }
            tabela.completeRow();
            document.add(tabela);
            document.close();
        }
        return pdf;
    }

    private void visualizarPDF(File pdf) {
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdf);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (android.content.ActivityNotFoundException erro) {
            Toast.makeText(this, "Instale um leitor de PDF para abrir o arquivo.", Toast.LENGTH_LONG).show();
        }
    }

    private void ouvinte() {
         reference_database = database.getReference().child("BD").child("Empresas").child(empresa.getId()).child("Funcionarios");

        if(childEventListener == null){

            childEventListener = new ChildEventListener() {
                @Override
                public void onChildAdded(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                    String key = dataSnapshot.getKey();

                    Funcionario funcionario = dataSnapshot.getValue(Funcionario.class);
                    if (funcionario == null) return;

                    if (key == null) return;
                    keys.add(key);
                    funcionario.setId(key);

                    funcionarios.add(funcionario);

                    recyclerView_listaFuncionario.notifyDataSetChanged();

                }

                @Override
                public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                    String key = dataSnapshot.getKey();

                    int index = keys.indexOf(key);
                    if (index < 0) return;

                    Funcionario funcionario = dataSnapshot.getValue(Funcionario.class);
                    if (funcionario == null) return;

                    funcionario.setId(key);

                    funcionarios.set(index,funcionario);

                    recyclerView_listaFuncionario.notifyDataSetChanged();

                }

                @Override
                public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {

                    String key = dataSnapshot.getKey();

                    int index = keys.indexOf(key);
                    if (index < 0) return;

                    funcionarios.remove(index);

                    keys.remove(index);

                    recyclerView_listaFuncionario.notifyItemRemoved(index);

                }

                @Override
                public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {

                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(DatabaseListaFuncionarioActivity.this, R.string.erro_funcionarios, Toast.LENGTH_LONG).show();

                }
            };

           reference_database.addChildEventListener(childEventListener);
        }

    }

    //--------------------------------------------Ciclos de Vida------------------------------------

    @Override
    protected void onStart() {
        super.onStart();

        if (!isFinishing()) ouvinte();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if(childEventListener != null){

           reference_database.removeEventListener(childEventListener);
        }
    }

    private class GerarPDF extends AsyncTask<Void, Void, File> {
        private final List<Funcionario> dados = new ArrayList<>(funcionarios);

        @Override protected File doInBackground(Void... params) {
            try {
                return gerarPDF(dados);
            } catch (DocumentException | IOException erro) {
                return null;
            }
        }

        @Override protected void onPostExecute(File pdf) {
            if (isFinishing() || isChangingConfigurations()) return;
            if (pdf != null) visualizarPDF(pdf);
            else Toast.makeText(DatabaseListaFuncionarioActivity.this,
                    "Não foi possível gerar o relatório.", Toast.LENGTH_LONG).show();
        }
    }
}
