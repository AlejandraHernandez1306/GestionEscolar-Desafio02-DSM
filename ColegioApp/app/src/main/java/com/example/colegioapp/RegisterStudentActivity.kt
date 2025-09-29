package com.example.colegioapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class RegisterStudentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_student)

        val nameEditText: EditText = findViewById(R.id.studentNameEditText)
        val ageEditText: EditText = findViewById(R.id.studentAgeEditText)
        val saveButton: Button = findViewById(R.id.saveStudentButton)

        saveButton.setOnClickListener {
            val name = nameEditText.text.toString()
            val age = ageEditText.text.toString()

            if (name.isNotEmpty() && age.isNotEmpty()) {
                val database = FirebaseDatabase.getInstance()
                val studentsRef = database.getReference("students").push()
                val studentId = studentsRef.key ?: ""
                val student = mapOf(
                    "id" to studentId,
                    "name" to name,
                    "age" to age.toInt()
                )
                studentsRef.setValue(student)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Estudiante guardado", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}