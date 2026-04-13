package com.example.drewnomat2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etWeight, etMoisture;
    private Spinner spinnerType, spinnerFrequency;
    private CheckBox cbSawdust;
    private ImageView imagePreview;
    private Button btnCamera, btnGallery, btnSave;

    private Uri imageUri;

    private WoodDao woodDao;
    private RecyclerView recyclerView;
    private WoodAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        woodDao = AppDatabase.getDatabase(this).woodDao();

        setupRecyclerView();
        loadWood();

//        btnCamera.setOnClickListener(v -> openCamera());
//        btnGallery.setOnClickListener(v -> openGallery());
        btnSave.setOnClickListener(v -> saveWood());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationHelper.createChannel(this);
        }

        PeriodicWorkRequest work = new PeriodicWorkRequest.Builder(
                ReminderWorker.class,
                1, TimeUnit.SECONDS
        ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "wood_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                work
        );
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etWeight = findViewById(R.id.etWeight);
        etMoisture = findViewById(R.id.etMoisture);

        spinnerType = findViewById(R.id.spinnerType);
        spinnerFrequency = findViewById(R.id.spinnerFrequency);

        cbSawdust = findViewById(R.id.cbSawdust);

//        imagePreview = findViewById(R.id.imagePreview);
//
//        btnCamera = findViewById(R.id.btnCamera);
//        btnGallery = findViewById(R.id.btnGallery);
        btnSave = findViewById(R.id.btnSave);

        recyclerView = findViewById(R.id.recyclerView);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"owocowe", "liściaste", "iglaste"});
        spinnerType.setAdapter(typeAdapter);

        ArrayAdapter<String> freqAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"1 dzień", "3 dni", "7 dni", "14 dni"});
        spinnerFrequency.setAdapter(freqAdapter);
    }

    private void setupRecyclerView() {
        adapter = new WoodAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadWood() {
        woodDao.getAllWood().observe(this, new Observer<List<WoodEntity>>() {
            @Override
            public void onChanged(List<WoodEntity> woodEntities) {
                adapter.setData(woodEntities);
            }
        });
    }

    private void saveWood() {
        String name = etName.getText().toString();
        String weightStr = etWeight.getText().toString();

        if (name.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Uzupełnij dane", Toast.LENGTH_SHORT).show();
            return;
        }

        WoodEntity wood = new WoodEntity();
        wood.name = name;
        wood.type = spinnerType.getSelectedItem().toString();
        wood.initialWeight = Integer.parseInt(weightStr);
        wood.createdAt = System.currentTimeMillis();
        wood.measurementFrequencyDays = getFrequencyDays();
        wood.inSawdustBag = cbSawdust.isChecked();

        if (!etMoisture.getText().toString().isEmpty()) {
            wood.initialMoisture = Float.parseFloat(etMoisture.getText().toString());
        }

//        if (imageUri != null) {
//            wood.photoPath = imageUri.toString();
//        }

        new Thread(() -> woodDao.insertWood(wood)).start();

        Toast.makeText(this, "Dodano drewno", Toast.LENGTH_SHORT).show();
    }

    private int getFrequencyDays() {
        switch (spinnerFrequency.getSelectedItemPosition()) {
            case 0: return 1;
            case 1: return 3;
            case 2: return 7;
            case 3: return 14;
            default: return 7;
        }
    }

//    private void openCamera() {
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
//            openCameraIntent();
//        } else {
//            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
//        }
//    }
//
//    private void openCameraIntent() {
//        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        cameraLauncher.launch(intent);
//    }
//
//    private void openGallery() {
//        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//        galleryLauncher.launch(intent);
//    }

//    private final ActivityResultLauncher<String> requestPermissionLauncher =
//            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
//                if (isGranted) {
//                    openCameraIntent();
//                } else {
//                    Toast.makeText(this, "Wymagana zgoda na użycie aparatu", Toast.LENGTH_SHORT).show();
//                }
//            });
//
//    private final ActivityResultLauncher<Intent> cameraLauncher =
//            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
//                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
//                    Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
//                    imagePreview.setImageBitmap(photo);
//                }
//            });
//
//    private final ActivityResultLauncher<Intent> galleryLauncher =
//            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
//                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
//                    imageUri = result.getData().getData();
//                    imagePreview.setImageURI(imageUri);
//                }
//            });
}

class WoodAdapter extends RecyclerView.Adapter<WoodAdapter.ViewHolder> {

    private List<WoodEntity> list;

    public void setData(List<WoodEntity> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LinearLayout.inflate(parent.getContext(), android.R.layout.simple_list_item_2, null);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        WoodEntity wood = list.get(position);
        holder.text1.setText(wood.name + " (" + wood.type + ")");
        holder.text2.setText("Waga: " + wood.initialWeight + "g" + (wood.isDry ? " - SUCHE" : ""));
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), WoodDetailsActivity.class);
            intent.putExtra("woodId", wood.id);
            v.getContext().startActivity(intent);
        });
//        ImageView icon = holder.itemView.findViewById(android.R.id.icon);
//        if (wood.photoPath != null) {
//            icon.setImageURI(Uri.parse(wood.photoPath));
//        }
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;

        public ViewHolder(View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }


}
