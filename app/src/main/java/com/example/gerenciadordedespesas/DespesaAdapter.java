package com.example.gerenciadordedespesas;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class DespesaAdapter extends ArrayAdapter<Despesa> {

    private Context context;
    private List<Despesa> lista;

    public DespesaAdapter(Context context, List<Despesa> lista) {
        super(context, R.layout.item_despesa, lista);
        this.context = context;
        this.lista = lista;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_despesa, parent, false);
        }

        Despesa despesa = lista.get(position);

        TextView tvDescricao = convertView.findViewById(R.id.tvDescricao);
        TextView tvCategoria = convertView.findViewById(R.id.tvCategoria);
        TextView tvValor = convertView.findViewById(R.id.tvValor);
        TextView tvData = convertView.findViewById(R.id.tvData);
        TextView tvSituacao = convertView.findViewById(R.id.tvSituacao);

        tvDescricao.setText(despesa.getDescricao());
        tvCategoria.setText(despesa.getCategoria());
        tvValor.setText(String.format("R$ %.2f", despesa.getValor()));
        tvData.setText(despesa.getData());
        tvSituacao.setText(despesa.isPaga() ? "Paga" : "Pendente");

        return convertView;
    }
}