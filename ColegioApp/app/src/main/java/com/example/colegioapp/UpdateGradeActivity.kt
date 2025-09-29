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

class UpdateGradeActivity : AppCompatActivity() {
    private val database = FirebaseDatabase.getInstance().reference
    private val gradesMap = mutableMapOf<String, String>() // Descripción -> ID de la nota

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_grade)

        val gradeSpinner: Spinner = findViewById(R.id.gradeSpinner)
        val newGradeEditText: EditText = findViewById(R.id.newGradeEditText)
        val updateButton: Button = findViewById(R.id.updateGradeButton)
        val deleteButton: Button = findViewById(R.id.deleteGradeButton)

        // Cargar notas desde Firebase
        database.child("grades").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val gradeDescs = mutableListOf<String>()
                gradesMap.clear()
                gradeDescs.add("Selecciona Nota")
                for (child in snapshot.children) {
                    val student = child.child("student").value.toString()
                    val subject = child.child("subject").value.toString()
                    val grade = child.child("grade").value.toString()
                    val desc = "$student - $subject: $grade"
                    gradeDescs.add(desc)
                    gradesMap[desc] = child.key ?: ""
                }
                val adapter = ArrayAdapter(this@UpdateGradeActivity, android.R.layout.simple_spinner_item, gradeDescs)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                gradeSpinner.adapter = adapter
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@UpdateGradeActivity, "Error al cargar notas", Toast.LENGTH_SHORT).show()
            }
        })

        updateButton.setOnClickListener {
            val selectedDesc = gradeSpinner.selectedItem.toString()
            if (selectedDesc != "Selecciona Nota") {
                val newGrade = newGradeEditText.text.toString().toDoubleOrNull() ?: return@setOnClickListener
                if (newGrade < 0 || newGrade > 10) {
                    Toast.makeText(this, "Nota inválida (0-10)", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val id = gradesMap[selectedDesc] ?: return@setOnClickListener

                database.child("grades").child(id).child("grade").setValue(newGrade).addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(this, getString(R.string.toast_success), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, getString(R.string.toast_error, it.exception?.message), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Selecciona una nota", Toast.LENGTH_SHORT).show()
            }
        }

        deleteButton.setOnClickListener {
            val selectedDesc = gradeSpinner.selectedItem.toString()
            if (selectedDesc != "Selecciona Nota") {
                val id = gradesMap[selectedDesc] ?: return@setOnClickListener

                database.child("grades").child(id).removeValue().addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(this, getString(R.string.toast_success), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, getString(R.string.toast_error, it.exception?.message), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Selecciona una nota", Toast.LENGTH_SHORT).show()
            }
        }
    }
}