package com.example.gerenciadordedespesas;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class CadastroDespesaActivity extends AppCompatActivity {

    private EditText etDescricao, etValor, etData;
    private Spinner spinnerCategoria, spinnerFormaPagamento;
    private CheckBox checkBoxPaga;
    private Button btnSalvar;
    private DatabaseHelper db;
    private int idEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_despesa);

        db = new DatabaseHelper(this);

        etDescricao = findViewById(R.id.etDescricao);
        etValor = findViewById(R.id.etValor);
        etData = findViewById(R.id.etData);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerFormaPagamento = findViewById(R.id.spinnerFormaPagamento);
        checkBoxPaga = findViewById(R.id.checkBoxPaga);
        btnSalvar = findViewById(R.id.btnSalvar);

        configurarSpinners();
        configurarDatePicker();
        verificarEdicao();

        btnSalvar.setOnClickListener(v -> salvar());
    }

    private void configurarSpinners() {
        String[] categorias = {"Alimentação", "Transporte", "Lazer", "Saúde", "Contas"};
        ArrayAdapter<String> adapterCat = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapterCat);

        String[] formas = {"Dinheiro", "Pix", "Débito", "Crédito"};
        ArrayAdapter<String> adapterForma = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, formas);
        adapterForma.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFormaPagamento.setAdapter(adapterForma);
    }

    private void configurarDatePicker() {
        etData.setOnClickListener(v -> {
            Calendar calendario = Calendar.getInstance();
            int ano = calendario.get(Calendar.YEAR);
            int mes = calendario.get(Calendar.MONTH);
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(CadastroDespesaActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        String data = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                        etData.setText(data);
                    }, ano, mes, dia);
            datePicker.show();
        });
    }

    private void verificarEdicao() {
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("id")) {
            idEdicao = extras.getInt("id");
            etDescricao.setText(extras.getString("descricao"));
            etValor.setText(String.valueOf(extras.getDouble("valor")));
            etData.setText(extras.getString("data"));
            checkBoxPaga.setChecked(extras.getBoolean("paga"));

            String categoria = extras.getString("categoria");
            String[] categorias = {"Alimentação", "Transporte", "Lazer", "Saúde", "Contas"};
            for (int i = 0; i < categorias.length; i++) {
                if (categorias[i].equals(categoria)) {
                    spinnerCategoria.setSelection(i);
                    break;
                }
            }

            String forma = extras.getString("formaPagamento");
            String[] formas = {"Dinheiro", "Pix", "Débito", "Crédito"};
            for (int i = 0; i < formas.length; i++) {
                if (formas[i].equals(forma)) {
                    spinnerFormaPagamento.setSelection(i);
                    break;
                }
            }

            btnSalvar.setText("Atualizar");
        }
    }

    private void salvar() {
        String descricao = etDescricao.getText().toString().trim();
        String valorStr = etValor.getText().toString().trim();
        String data = etData.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        String formaPagamento = spinnerFormaPagamento.getSelectedItem().toString();
        boolean paga = checkBoxPaga.isChecked();

        if (descricao.isEmpty()) {
            etDescricao.setError("Informe a descrição");
            etDescricao.requestFocus();
            return;
        }
        if (valorStr.isEmpty()) {
            etValor.setError("Informe o valor");
            etValor.requestFocus();
            return;
        }
        if (data.isEmpty()) {
            etData.setError("Informe a data");
            etData.requestFocus();
            return;
        }

        double valor = Double.parseDouble(valorStr);
        Despesa despesa = new Despesa(idEdicao, descricao, categoria, valor, data, formaPagamento, paga);

        if (idEdicao == -1) {
            db.inserir(despesa);
            Toast.makeText(this, "Despesa cadastrada!", Toast.LENGTH_SHORT).show();
        } else {
            db.atualizar(despesa);
            Toast.makeText(this, "Despesa atualizada!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}