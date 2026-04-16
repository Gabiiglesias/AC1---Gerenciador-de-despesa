package com.example.gerenciadordedespesas;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listViewDespesas;
    private Spinner spinnerFiltro;
    private DatabaseHelper db;
    private DespesaAdapter adapter;
    private List<Despesa> listaDespesas;

    public ListView getListViewDespesas() {
        return listViewDespesas;
    }

    public void setListViewDespesas(ListView listViewDespesas) {
        this.listViewDespesas = listViewDespesas;
    }

    public Spinner getSpinnerFiltro() {
        return spinnerFiltro;
    }

    public void setSpinnerFiltro(Spinner spinnerFiltro) {
        this.spinnerFiltro = spinnerFiltro;
    }

    public DespesaAdapter getAdapter() {
        return adapter;
    }

    public void setAdapter(DespesaAdapter adapter) {
        this.adapter = adapter;
    }

    public List<Despesa> getListaDespesas() {
        return listaDespesas;
    }

    public void setListaDespesas(List<Despesa> listaDespesas) {
        this.listaDespesas = listaDespesas;
    }

    public DatabaseHelper getDb() {
        return db;
    }

    public void setDb(DatabaseHelper db) {
        this.db = db;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        listViewDespesas = findViewById(R.id.listViewDespesas);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);

        configurarSpinnerFiltro();
        carregarDespesas();
        configurarCliques();

        findViewById(R.id.btnNovaDespesa).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CadastroDespesaActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        aplicarFiltro(spinnerFiltro.getSelectedItem().toString());
    }

    private void configurarSpinnerFiltro() {
        String[] categorias = {"Todas", "Alimentação", "Transporte", "Lazer", "Saúde", "Contas"};
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(adapterSpinner);

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                aplicarFiltro(parent.getItemAtPosition(position).toString());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void carregarDespesas() {
        listaDespesas = db.listarTodas();
        adapter = new DespesaAdapter(this, listaDespesas);
        listViewDespesas.setAdapter(adapter);
    }

    private void aplicarFiltro(String categoria) {
        if (categoria.equals("Todas")) {
            listaDespesas = db.listarTodas();
        } else {
            listaDespesas = db.listarPorCategoria(categoria);
        }
        adapter = new DespesaAdapter(this, listaDespesas);
        listViewDespesas.setAdapter(adapter);
    }

    private void configurarCliques() {
        listViewDespesas.setOnItemClickListener((parent, view, position, id) -> {
            Despesa despesa = listaDespesas.get(position);
            Intent intent = new Intent(MainActivity.this, CadastroDespesaActivity.class);
            intent.putExtra("id", despesa.getId());
            intent.putExtra("descricao", despesa.getDescricao());
            intent.putExtra("categoria", despesa.getCategoria());
            intent.putExtra("valor", despesa.getValor());
            intent.putExtra("data", despesa.getData());
            intent.putExtra("formaPagamento", despesa.getFormaPagamento());
            intent.putExtra("paga", despesa.isPaga());
            startActivity(intent);
        });

        listViewDespesas.setOnItemLongClickListener((parent, view, position, id) -> {
            Despesa despesa = listaDespesas.get(position);
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Excluir despesa")
                    .setMessage("Deseja excluir \"" + despesa.getDescricao() + "\"?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        db.excluir(despesa.getId());
                        aplicarFiltro(spinnerFiltro.getSelectedItem().toString());
                        Toast.makeText(MainActivity.this, "Despesa excluída", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Não", null)
                    .show();
            return true;
        });
    }
}
