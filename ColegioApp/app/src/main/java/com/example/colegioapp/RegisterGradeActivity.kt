package com.example.colegioapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RegisterGradeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_grade)

        val studentSpinner: Spinner = findViewById(R.id.studentSpinner)
        val subjectSpinner: Spinner = findViewById(R.id.subjectSpinner)
        val gradeEditText: EditText = findViewById(R.id.gradeEditText)
        val saveButton: Button = findViewById(R.id.saveGradeButton)

        // Cargar estudiantes desde Firebase
        val database = FirebaseDatabase.getInstance()
        val studentsRef = database.getReference("students")
        studentsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val students = mutableListOf<String>()
                students.add("Selecciona Estudiante")
                for (child in snapshot.children) {
                    val name = child.child("name").value.toString()
                    students.add(name)
                }
                val adapter = ArrayAdapter(this@RegisterGradeActivity, android.R.layout.simple_spinner_item, students)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                studentSpinner.adapter = adapter
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RegisterGradeActivity, "Error al cargar estudiantes", Toast.LENGTH_SHORT).show()
            }
        })

        // Opciones de materias
        val subjects = arrayOf(
            "Selecciona Materia",
            "Matemáticas", "Ciencias", "Historia", "Geografía",
            "Literatura", "Inglés", "Física", "Química", "Educación Física"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, subjects)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        subjectSpinner.adapter = adapter

        // Guardar nota
        saveButton.setOnClickListener {
            val student = studentSpinner.selectedItem.toString()
            val subject = subjectSpinner.selectedItem.toString()
            val grade = gradeEditText.text.toString().toIntOrNull() ?: 0

            if (student == "Selecciona Estudiante" || subject == "Selecciona Materia" || grade <= 0) {
                Toast.makeText(this, "Completa todos los campos correctamente", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (grade < 0 || grade > 10) {
                Toast.makeText(this, "Nota inválida (0-10)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance()
            val gradesRef = database.getReference("grades").push()
            val gradeData = hashMapOf(
                "student" to student,
                "subject" to subject,
                "grade" to grade
            )
            gradesRef.setValue(gradeData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Nota guardada", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
                }
        }
    }
}