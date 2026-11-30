package com.example.mobileproject

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mobileproject.databinding.ActivityMainBinding
import java.time.LocalDateTime

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbManager: DatabaseManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.sleepResults) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        dbManager = DatabaseManager(this)
        dbManager.prepareDatabase()

        requestNotifications()
        val helper = Notifications(this)
        helper.createChannels()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun SetWakingUpTime_Click(view: View) {
        val wakeUpTime = binding.timeOfWakeUpEditText.text.toString()

        if (wakeUpTime.isBlank() || wakeUpTime == "00:00") {
            Toast.makeText(this, "Пожалуйста, введите корректное время", Toast.LENGTH_SHORT).show()
            return
        }
        val currentDateTime = LocalDateTime.now().toString()
        val duration = wakeUpTime.toInt() - currentDateTime.toInt()
        val quality: Int
        if (duration > 8.0 && duration < 9.0){
            quality = 5
        }
        else if (duration > 7.0 && duration > 8.0){
            quality = 4
        }
        else if (duration > 6.0 && duration > 7.0) {
            quality = 3
        }
        else {
            quality = 2
        }
        try {
            dbManager.insertSleepRecord(currentDateTime, duration, quality)
            Toast.makeText(this, "Запись о сне успешно сохранена!", Toast.LENGTH_SHORT).show()
            binding.timeOfWakeUpEditText.setText("00:00")

        } catch (e: Exception) {
            Toast.makeText(this, "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
        val intent = Intent(this, MainActivity2::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    fun CancelWakingUpTime_Click(view: View) {
        binding.timeOfWakeUpEditText.setText("00:00")
        Toast.makeText(this, "Время сброшено", Toast.LENGTH_SHORT).show()
    }

    fun ComingToProfile_click(view: View) {
        val intent = Intent(this, MainActivity4::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun requestNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }
    }
}