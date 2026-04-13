package com.example.drewnomat2;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;
import java.util.List;

public class WoodDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvInfo;
    private EditText etWeight, etMoisture, etNote;
    private Button btnAddMeasurement, btnAddNote;
    private ImageView imageView;

    private RecyclerView rvMeasurements;
    private MeasurementAdapter adapter;

    private LineChart chart;

    private int woodId;
    private WoodDao woodDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wood_details);

        woodId = getIntent().getIntExtra("woodId", -1);
        woodDao = AppDatabase.getDatabase(this).woodDao();

        initViews();
        loadData();

        btnAddMeasurement.setOnClickListener(v -> addMeasurement());
//        btnAddNote.setOnClickListener(v -> addNote());
    }

    private void initViews() {
        tvName = findViewById(R.id.tvName);
        tvInfo = findViewById(R.id.tvInfo);
        imageView = findViewById(R.id.imageView);

        etWeight = findViewById(R.id.etWeight);
        etMoisture = findViewById(R.id.etMoisture);
//        etNote = findViewById(R.id.etNote);

        btnAddMeasurement = findViewById(R.id.btnAddMeasurement);
//        btnAddNote = findViewById(R.id.btnAddNote);

        chart = findViewById(R.id.chart);

        rvMeasurements = findViewById(R.id.rvMeasurements);
        adapter = new MeasurementAdapter();
        rvMeasurements.setLayoutManager(new LinearLayoutManager(this));
        rvMeasurements.setAdapter(adapter);
    }

    private void loadData() {
        woodDao.getWoodDetails(woodId).observe(this, wood -> {
            if (wood != null) {
                tvName.setText(wood.wood.name);
                tvInfo.setText("Typ: " + wood.wood.type + "\nWaga: " + wood.wood.initialWeight + "g");

//                if (wood.wood.photoPath != null) {
//                    imageView.setImageURI(android.net.Uri.parse(wood.wood.photoPath));
//                    imageView.setVisibility(android.view.View.VISIBLE);
//                } else {
//                    imageView.setVisibility(android.view.View.GONE);
//                }

                adapter.setData(wood.measurements);
                updateChart(wood.measurements);
            }
        });
    }

    private void updateChart(List<MeasurementEntity> list) {
        List<Entry> entries = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            entries.add(new Entry(i, list.get(i).weight));
        }

        LineDataSet dataSet = new LineDataSet(entries, "Waga");
        dataSet.setColor(Color.BLUE);

        chart.setData(new LineData(dataSet));
        chart.invalidate();
    }

    private void addMeasurement() {
        String weightStr = etWeight.getText().toString();
        if (weightStr.isEmpty()) return;

        MeasurementEntity m = new MeasurementEntity();
        m.woodId = woodId;
        m.weight = Integer.parseInt(weightStr);
        m.date = System.currentTimeMillis();

        new Thread(() -> woodDao.insertMeasurement(m)).start();
    }

    private void addNote() {
        String text = etNote.getText().toString();
        if (text.isEmpty()) return;

        NoteEntity note = new NoteEntity();
        note.woodId = woodId;
        note.content = text;
        note.date = System.currentTimeMillis();

        new Thread(() -> woodDao.insertNote(note)).start();
    }
}

class MeasurementAdapter extends RecyclerView.Adapter<MeasurementAdapter.ViewHolder> {

    private List<MeasurementEntity> list;

    public void setData(List<MeasurementEntity> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
        android.view.View view = android.view.LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        MeasurementEntity m = list.get(position);
        holder.text1.setText("Waga: " + m.weight + "g");
        holder.text2.setText("Data: " + new java.util.Date(m.date).toString());
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;

        public ViewHolder(android.view.View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}


