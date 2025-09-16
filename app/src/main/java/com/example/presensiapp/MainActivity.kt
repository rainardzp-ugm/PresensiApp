package com.example.presensiapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    // Variables untuk menyimpan pilihan user
    private var selectedDate: String = ""
    private lateinit var calendarView: CalendarView
    private lateinit var timePicker: TimePicker
    private lateinit var jenisSpinner: Spinner
    private lateinit var editKeterangan: EditText
    private lateinit var submitButton: Button
    private lateinit var exitButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        // Initialize semua UI components
        setupViews()
        
        // Setup data untuk semua spinner
        setupSpinners()
        
        // Setup calendar listener untuk handle pilihan tanggal
        setupCalendar()
        
        // Setup button click untuk handle submit
        setupSubmitButton()
        
        // Setup exit button untuk keluar aplikasi
        setupExitButton()
    }
    
    private fun setupViews() {
        // Menghubungkan variable dengan UI components di XML
        calendarView = findViewById(R.id.calendar_view)
        timePicker = findViewById(R.id.timePicker)
        jenisSpinner = findViewById(R.id.spinner_jenis)
        editKeterangan = findViewById(R.id.edit_keterangan)
        submitButton = findViewById(R.id.btn_submit)
        exitButton = findViewById(R.id.btn_exit)
    }
    
    private fun setupSpinners() {
        // Setup Jenis Presensi Spinner
        val jenisOptions = listOf("Hadir Tepat Waktu", "Sakit", "Terlambat", "Ijin")
        val jenisAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jenisOptions)
        jenisSpinner.adapter = jenisAdapter
        
        // Listener untuk menampilkan/menyembunyikan field keterangan
        jenisSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedJenis = jenisOptions[position]
                if (selectedJenis == "Hadir Tepat Waktu") {
                    // Jika hadir tepat waktu, sembunyikan field keterangan
                    editKeterangan.visibility = android.view.View.GONE
                    editKeterangan.setText("") // Clear text
                } else {
                    // Jika bukan hadir tepat waktu, tampilkan field keterangan
                    editKeterangan.visibility = android.view.View.VISIBLE
                }
            }
            
            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Do nothing
            }
        }
    }
    
    private fun setupCalendar() {
        // Set tanggal default ke hari ini
        val today = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        selectedDate = dateFormat.format(today.time)
        
        // Listener untuk handle perubahan tanggal
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val calendar = Calendar.getInstance()
            calendar.set(year, month, dayOfMonth)
            selectedDate = dateFormat.format(calendar.time)
        }
    }
    
    private fun setupSubmitButton() {
        submitButton.setOnClickListener {
            // Ambil waktu dari TimePicker
            val hour = timePicker.hour // 24-hour format (0-23)
            val minute = timePicker.minute // (0-59)
            
            // Convert ke 12-hour format dengan AM/PM
            val ampm = if (hour < 12) "AM" else "PM"
            val hour12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val time = String.format("%02d:%02d %s", hour12, minute, ampm)
            
            val jenis = jenisSpinner.selectedItem.toString()
            val keterangan = editKeterangan.text.toString().trim()
            
            // Validasi: Jika bukan "Hadir Tepat Waktu" maka keterangan harus diisi
            if (jenis != "Hadir Tepat Waktu" && keterangan.isEmpty()) {
                Toast.makeText(this, "Keterangan harus diisi untuk $jenis", Toast.LENGTH_LONG).show()
                editKeterangan.requestFocus() // Focus ke field keterangan
                return@setOnClickListener
            }
            
            // Buat pesan hasil untuk toast
            val toastMessage = if (jenis == "Hadir Tepat Waktu") {
                "Presensi berhasil: $jenis pada $selectedDate jam $time"
            } else {
                "Presensi berhasil: $jenis pada $selectedDate jam $time"
            }
            
            // Tampilkan hanya dengan Toast notification (seperti di gambar)
            Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show()
        }
    }
    
    private fun setupExitButton() {
        exitButton.setOnClickListener {
            showExitConfirmationDialog()
        }
    }
    
    private fun showExitConfirmationDialog() {
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Keluar Aplikasi")
        builder.setMessage("Apakah Anda yakin ingin keluar dari aplikasi?")
        
        // Tombol "Ya" - keluar aplikasi
        builder.setPositiveButton("Ya") { dialog, _ ->
            dialog.dismiss()
            finishAffinity() // Menutup semua activity dan keluar aplikasi
        }
        
        // Tombol "Tidak" - batalkan keluar
        builder.setNegativeButton("Tidak") { dialog, _ ->
            dialog.dismiss() // Hanya tutup dialog, tetap di aplikasi
        }
        
        // Agar dialog tidak bisa ditutup dengan tap di luar
        builder.setCancelable(true)
        builder.show()
    }
    
    // Override back button untuk menampilkan dialog exit juga
    override fun onBackPressed() {
        showExitConfirmationDialog()
    }
}