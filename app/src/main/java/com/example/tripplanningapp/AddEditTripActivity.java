package com.example.tripplanningapp;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class AddEditTripActivity extends AppCompatActivity {

    private EditText etTitle, etDestination, etBudget;
    private TextView tvDate;
    private Button btnPickDate, btnSave, btnBackAdd;
    private RadioGroup rgTravelMode;
    private RadioButton rbCar, rbBus, rbPlane;
    private CheckBox cbHotel;
    private Switch swImportant;

    private String mode = "add";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_trip);

        etTitle = findViewById(R.id.etTitle);
        etDestination = findViewById(R.id.etDestination);
        etBudget = findViewById(R.id.etBudget);
        tvDate = findViewById(R.id.tvDate);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSave);
        btnBackAdd = findViewById(R.id.btnBackAdd);
        rgTravelMode = findViewById(R.id.rgTravelMode);
        rbCar = findViewById(R.id.rbCar);
        rbBus = findViewById(R.id.rbBus);
        rbPlane = findViewById(R.id.rbPlane);
        cbHotel = findViewById(R.id.cbNeedHotel);
        swImportant = findViewById(R.id.swImportant);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "add";

        if (mode.equals("edit")) {
            setTitle("Edit Trip");
            loadDataFromIntent();
        } else {
            setTitle("Add Trip");
        }

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnSave.setOnClickListener(v -> saveTrip());
        btnBackAdd.setOnClickListener(v -> finish());
    }

    private void loadDataFromIntent() {
        Intent i = getIntent();
        String title = i.getStringExtra("title");
        String destination = i.getStringExtra("destination");
        String date = i.getStringExtra("date");
        float budget = i.getFloatExtra("budget", 0f);
        String travelMode = i.getStringExtra("travelMode");
        boolean needHotel = i.getBooleanExtra("needHotel", false);
        boolean important = i.getBooleanExtra("important", false);

        etTitle.setText(title);
        etDestination.setText(destination);
        etBudget.setText(String.valueOf(budget));
        tvDate.setText(date);
        cbHotel.setChecked(needHotel);
        swImportant.setChecked(important);

        if (travelMode != null) {
            if (travelMode.equals("Car")) rbCar.setChecked(true);
            else if (travelMode.equals("Bus")) rbBus.setChecked(true);
            else if (travelMode.equals("Plane")) rbPlane.setChecked(true);
        }
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dpd = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int y, int m, int d) {
                        String date = d + "/" + (m + 1) + "/" + y;
                        tvDate.setText(date);
                    }
                }, year, month, day);
        dpd.show();
    }

    private void saveTrip() {
        String title = etTitle.getText().toString().trim();
        String dest = etDestination.getText().toString().trim();
        String budgetStr = etBudget.getText().toString().trim();
        String date = tvDate.getText().toString();

        if (title.isEmpty() || dest.isEmpty() || budgetStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        float budget;
        try {
            budget = Float.parseFloat(budgetStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid budget", Toast.LENGTH_SHORT).show();
            return;
        }

        String travelMode = "Car";
        int selectedId = rgTravelMode.getCheckedRadioButtonId();
        if (selectedId == R.id.rbCar) {
            travelMode = "Car";
        } else if (selectedId == R.id.rbBus) {
            travelMode = "Bus";
        } else if (selectedId == R.id.rbPlane) {
            travelMode = "Plane";
        }

        boolean needHotel = cbHotel.isChecked();
        boolean important = swImportant.isChecked();

        Intent data = new Intent();
        data.putExtra("title", title);
        data.putExtra("destination", dest);
        data.putExtra("date", date);
        data.putExtra("budget", budget);
        data.putExtra("travelMode", travelMode);
        data.putExtra("needHotel", needHotel);
        data.putExtra("important", important);

        setResult(RESULT_OK, data);
        finish();
    }
}
