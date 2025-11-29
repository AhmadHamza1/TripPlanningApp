package com.example.tripplanningapp;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String PREF_NAME = "trip_prefs";
    private static final String KEY_TRIPS = "trips_set";

    public static final int REQ_ADD_TRIP = 1;
    public static final int REQ_EDIT_TRIP = 2;

    private RecyclerView recyclerView;
    private TripAdapter adapter;
    private ArrayList<TripItem> tripList = new ArrayList<>();

    private Button btnAdd;
    private Button btnAbout;
    private Button btnSearch;
    private EditText etSearch;
    private TextView tvSearchResult;

    private int editingPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate");
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerTrips);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnAdd = findViewById(R.id.btnAddTrip);
        btnAbout = findViewById(R.id.btnAbout);
        btnSearch = findViewById(R.id.btnSearch);
        etSearch = findViewById(R.id.etSearch);
        tvSearchResult = findViewById(R.id.tvSearchResult);

        loadTripsFromPrefs();

        adapter = new TripAdapter(tripList, new TripAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                editingPosition = position;
                TripItem item = tripList.get(position);
                Intent intent = new Intent(MainActivity.this, AddEditTripActivity.class);
                intent.putExtra("mode", "edit");
                intent.putExtra("title", item.getTitle());
                intent.putExtra("destination", item.getDestination());
                intent.putExtra("date", item.getDate());
                intent.putExtra("budget", item.getBudget());
                intent.putExtra("travelMode", item.getTravelMode());
                intent.putExtra("needHotel", item.isNeedHotel());
                intent.putExtra("important", item.isImportant());
                startActivityForResult(intent, REQ_EDIT_TRIP);
            }

            @Override
            public void onItemLongClick(int position) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Trip")
                        .setMessage("Are you sure you want to delete this trip?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            tripList.remove(position);
                            adapter.notifyItemRemoved(position);
                            saveTripsToPrefs();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            editingPosition = -1;
            Intent intent = new Intent(MainActivity.this, AddEditTripActivity.class);
            intent.putExtra("mode", "add");
            startActivityForResult(intent, REQ_ADD_TRIP);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> doSearch());
    }

    private void doSearch() {
        String q = etSearch.getText().toString().trim().toLowerCase();
        if (q.isEmpty()) {
            tvSearchResult.setText("Please enter a title to search.");
            return;
        }

        for (TripItem item : tripList) {
            if (item.getTitle().toLowerCase().contains(q)) {
                String result = "Found:\n" +
                        "Title: " + item.getTitle() + "\n" +
                        "Destination: " + item.getDestination() + "\n" +
                        "Date: " + item.getDate() + "\n" +
                        "Budget: " + item.getBudget();
                tvSearchResult.setText(result);
                return;
            }
        }

        tvSearchResult.setText("No trip found with this title.");
    }

    private void loadTripsFromPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_TRIPS, new HashSet<String>());
        tripList.clear();
        if (set != null) {
            for (String s : set) {
                TripItem item = TripItem.fromStorageString(s);
                if (item != null) {
                    tripList.add(item);
                }
            }
        }
    }

    private void saveTripsToPrefs() {
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Set<String> set = new HashSet<>();
        for (TripItem item : tripList) {
            set.add(item.toStorageString());
        }
        editor.putStringSet(KEY_TRIPS, set);
        editor.apply();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        String title = data.getStringExtra("title");
        String destination = data.getStringExtra("destination");
        String date = data.getStringExtra("date");
        float budget = data.getFloatExtra("budget", 0f);
        String travelMode = data.getStringExtra("travelMode");
        boolean needHotel = data.getBooleanExtra("needHotel", false);
        boolean important = data.getBooleanExtra("important", false);

        TripItem newItem = new TripItem(title, destination, date, budget, travelMode, needHotel, important);

        if (requestCode == REQ_ADD_TRIP) {
            tripList.add(newItem);
            adapter.notifyItemInserted(tripList.size() - 1);
        } else if (requestCode == REQ_EDIT_TRIP && editingPosition >= 0) {
            tripList.set(editingPosition, newItem);
            adapter.notifyItemChanged(editingPosition);
        }

        saveTripsToPrefs();
    }
}
