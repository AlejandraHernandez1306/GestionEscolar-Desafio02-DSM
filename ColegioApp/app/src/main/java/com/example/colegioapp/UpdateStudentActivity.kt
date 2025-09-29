package com.example.colegioapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class UpdateStudentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_student)

        val studentSpinner: Spinner = findViewById(R.id.studentSpinner)
        val newNameEditText: EditText = findViewById(R.id.newNameEditText)
        val newAgeEditText: EditText = findViewById(R.id.newAgeEditText)
        val updateButton: Button = findViewById(R.id.updateButton)
        val deleteButton: Button = findViewById(R.id.deleteButton)

        val database = FirebaseDatabase.getInstance()
        val studentsRef = database.getReference("students")
        val studentNames = mutableListOf<String>()

        studentsRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                studentNames.clear()
                studentNames.add("Selecciona Estudiante")
                for (child in snapshot.children) {
                    val name = child.child("name").value.toString()
                    studentNames.add(name)
                }
                studentSpinner.adapter = ArrayAdapter(this@UpdateStudentActivity, android.R.layout.simple_spinner_item, studentNames)
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })

        updateButton.setOnClickListener {
            val selectedStudent = studentSpinner.selectedItem.toString()
            if (selectedStudent != "Selecciona Estudiante") {
                val newName = newNameEditText.text.toString()
                val newAge = newAgeEditText.text.toString()
                if (newName.isNotEmpty() || newAge.isNotEmpty()) {
                    studentsRef.orderByChild("name").equalTo(selectedStudent).addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                        override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                            for (child in snapshot.children) {
                                val key = child.key
                                val updates = mutableMapOf<String, Any>()
                                if (newName.isNotEmpty()) updates["name"] = newName
                                if (newAge.isNotEmpty()) updates["age"] = newAge.toInt()
                                key?.let { studentsRef.child(it).updateChildren(updates) }
                            }
                            Toast.makeText(this@UpdateStudentActivity, "Estudiante actualizado", Toast.LENGTH_SHORT).show()
                            finish()
                        }

                        override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
                    })
                } else {
                    Toast.makeText(this@UpdateStudentActivity, "Ingresa nuevos datos", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this@UpdateStudentActivity, "Selecciona un estudiante", Toast.LENGTH_SHORT).show()
            }
        }

        deleteButton.setOnClickListener {
            val selectedStudent = studentSpinner.selectedItem.toString()
            if (selectedStudent != "Selecciona Estudiante") {
                studentsRef.orderByChild("name").equalTo(selectedStudent).addListenerForSingleValueEvent(object : com.google.firebase.database.ValueEventListener {
                    override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                        for (child in snapshot.children) {
                            child.ref.removeValue()
                        }
                        Toast.makeText(this@UpdateStudentActivity, "Estudiante eliminado", Toast.LENGTH_SHORT).show()
                        finish()
                    }

                    override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
                })
            } else {
                Toast.makeText(this@UpdateStudentActivity, "Selecciona un estudiante", Toast.LENGTH_SHORT).show()
            }
        }
    }
}