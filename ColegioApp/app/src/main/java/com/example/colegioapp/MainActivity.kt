package com.example.colegioapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.registerStudentBtn).setOnClickListener {
            startActivity(Intent(this, RegisterStudentActivity::class.java))
        }
        findViewById<Button>(R.id.registerGradeBtn).setOnClickListener {
            startActivity(Intent(this, RegisterGradeActivity::class.java))
        }
        findViewById<Button>(R.id.listStudentsBtn).setOnClickListener {
            startActivity(Intent(this, ListStudentsActivity::class.java))
        }
        findViewById<Button>(R.id.updateStudentBtn).setOnClickListener {
            startActivity(Intent(this, UpdateStudentActivity::class.java))
        }
        findViewById<Button>(R.id.updateGradeBtn).setOnClickListener {
            startActivity(Intent(this, UpdateGradeActivity::class.java))
        }
        findViewById<Button>(R.id.logoutButton).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}