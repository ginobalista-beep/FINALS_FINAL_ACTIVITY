package com.example.finalsfinalactivity;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseReference database;
    private EditText etInput1, etInput2;
    private Button btnSave, btnLoad;
    private ListView lvEntries;

    private ArrayList<String> entryList;
    private ArrayAdapter<String> adapter;

    // Data model class required by Firebase Realtime Database
    public static class EntryItem {
        public String id;
        public String field1;
        public String field2;

        public EntryItem() {
            // Default constructor required for DataSnapshot.getValue()
        }

        public EntryItem(String id, String field1, String field2) {
            this.id = id;
            this.field1 = field1;
            this.field2 = field2;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Realtime Database node "entries" with your Singapore URL
        database = FirebaseDatabase.getInstance("https://finals-final-activity-c2090-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("entries");

        // Bind views from activity_main.xml
        etInput1 = findViewById(R.id.etInput1);
        etInput2 = findViewById(R.id.etInput2);
        btnSave = findViewById(R.id.btnSave);
        btnLoad = findViewById(R.id.btnLoad);
        lvEntries = findViewById(R.id.lvEntries);

        // Set up ListView adapter
        entryList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, entryList);
        lvEntries.setAdapter(adapter);

        // Save button click listener
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveEntry();
            }
        });

        // Load button click listener (only loads when tapped)
        btnLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadEntries();
            }
        });
    }

    private void saveEntry() {
        String text1 = etInput1.getText().toString().trim();
        String text2 = etInput2.getText().toString().trim();

        if (text1.isEmpty() || text2.isEmpty()) {
            Toast.makeText(this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String entryId = database.push().getKey();
        if (entryId == null) return;

        EntryItem item = new EntryItem(entryId, text1, text2);

        database.child(entryId).setValue(item)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(MainActivity.this, "Saved to Firebase!", Toast.LENGTH_SHORT).show();
                    etInput1.setText("");
                    etInput2.setText("");
                })
                .addOnFailureListener(error -> {
                    Toast.makeText(MainActivity.this, "Failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadEntries() {
        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                entryList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    EntryItem item = child.getValue(EntryItem.class);
                    if (item != null) {
                        entryList.add(item.field1 + "  •  " + item.field2);
                    }
                }
                adapter.notifyDataSetChanged();

                if (entryList.isEmpty()) {
                    Toast.makeText(MainActivity.this, "No entries found", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Loaded " + entryList.size() + " entries", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}