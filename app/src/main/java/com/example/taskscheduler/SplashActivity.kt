package com.example.taskscheduler

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.taskscheduler.databinding.ActivitySplashBinding
import com.example.taskscheduler.notification.NotificationReceiver

class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NotificationReceiver.createNotificationChannel(this)

        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.tvWelcomeTitle.startAnimation(fadeIn)

        binding.btnGetStarted.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }
}