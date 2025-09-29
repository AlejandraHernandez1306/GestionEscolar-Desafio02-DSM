package com.example.colegioapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

class ListStudentsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_students)

        val recyclerView: RecyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val studentList = mutableListOf<Map<String, Any>>()
        val adapter = object : RecyclerView.Adapter<ListStudentsActivity.StudentViewHolder>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
                return StudentViewHolder(view)
            }

            override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
                val student = studentList[position]
                holder.nameTextView.text = student["name"] as? String ?: "Sin nombre"
                holder.ageTextView.text = student["age"]?.toString() ?: "Sin edad"
            }

            override fun getItemCount(): Int = studentList.size
        }
        recyclerView.adapter = adapter

        val database = FirebaseDatabase.getInstance().getReference("students")
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                studentList.clear()
                for (child in snapshot.children) {
                    val student = child.value as? Map<String, Any> ?: emptyMap()
                    studentList.add(student)
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ListStudentsActivity, "Error al cargar estudiantes", Toast.LENGTH_SHORT).show()
            }
        })
    }

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.studentNameTextView)
        val ageTextView: TextView = itemView.findViewById(R.id.studentAgeTextView)
    }
}