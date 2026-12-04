package com.example.latihanfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    DatabaseReference dbRef;
    FirebaseAuth mAuth;
    EditText etKode, etNama, etSatuan, etHarga;
    Button btnSave, btnLogout;
    RecyclerView recyclerView;
    List<Item> itemList = new ArrayList<>();
    ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        String userId = currentUser.getUid();

        FirebaseApp.initializeApp(this);
        String databaseUrl = "https://latihan01-94553-default-rtdb.asia-southeast1.firebasedatabase.app/";
        FirebaseDatabase database = FirebaseDatabase.getInstance(databaseUrl);
        dbRef = database.getReference("users").child(userId).child("items");

        // Hubungkan komponen layout
        etKode = findViewById(R.id.etKode);
        etNama = findViewById(R.id.etNama);
        etSatuan = findViewById(R.id.etSatuan);
        etHarga = findViewById(R.id.etHarga);
        btnSave = findViewById(R.id.btnSave);
        btnLogout = findViewById(R.id.btnLogout);
        recyclerView = findViewById(R.id.recyclerView);

        // Setup Adapter
        adapter = new ItemAdapter(itemList, dbRef);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Tombol Logout
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            redirectToLogin();
        });

        // Tombol Simpan (Create) dengan Validasi Server Real-time
        btnSave.setOnClickListener(v -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) {
                Toast.makeText(this, "Akun tidak terdaftar!", Toast.LENGTH_SHORT).show();
                redirectToLogin();
                return;
            }

            // Paksa cek ke server Firebase saat tombol simpan diklik
            user.getIdToken(true).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    // Jika akun sudah dihapus di Console, server akan menolak token ini
                    Toast.makeText(this, "Akun tidak terdaftar atau sudah dihapus!", Toast.LENGTH_LONG).show();
                    mAuth.signOut();
                    redirectToLogin();
                } else {
                    // Jika akun masih valid, jalankan proses simpan data
                    String kode = etKode.getText().toString().trim();
                    String nama = etNama.getText().toString().trim();
                    String satuan = etSatuan.getText().toString().trim();
                    String hargaStr = etHarga.getText().toString().trim();

                    if (kode.isEmpty() || nama.isEmpty() || satuan.isEmpty() || hargaStr.isEmpty()) {
                        Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int harga = Integer.parseInt(hargaStr);
                    Item item = new Item(kode, nama, satuan, harga);

                    dbRef.child(kode).setValue(item)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(MainActivity.this, "Item berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                etKode.setText("");
                                etNama.setText("");
                                etSatuan.setText("");
                                etHarga.setText("");
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(MainActivity.this, "Gagal (Akses Ditolak): " + e.getMessage(), Toast.LENGTH_LONG).show()
                            );
                }
            });
        });

        // Read Data (Realtime)
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                itemList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Item item = data.getValue(Item.class);
                    if (item != null) {
                        itemList.add(item);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this, "Akses Database Ditolak oleh Server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void redirectToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}