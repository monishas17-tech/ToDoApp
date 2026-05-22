package com.example.todoapp

import android.content.DialogInterface
import android.content.SharedPreferences
import android.graphics.Canvas
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.databinding.ActivityMainBinding
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.google.gson.JsonObject


class MainActivity : AppCompatActivity() {

    lateinit var taskList : ArrayList<Task>
    lateinit var adapter: DoAdapter

    lateinit var binding: ActivityMainBinding

    lateinit var sharedPreferences: SharedPreferences
    val gson =Gson()
    lateinit var json: String
    val TAG="TODOAPP----->"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences =getSharedPreferences("MyPrefs", MODE_PRIVATE)
        loadData()
        adapter = DoAdapter(taskList){position,isChecked->
            taskList[position].isChecked=isChecked
            saveData(taskList)

        }
        binding.recylerview.layoutManager = LinearLayoutManager(this)
        binding.recylerview.adapter = adapter
        swipeToDelete()
//        binding.addBtn.setOnClickListener{
//            alertDialogDisplay()
//        }
        binding.fabAdd.setOnClickListener {
            alertDialogDisplay()
        }

    }

    fun swipeToDelete(){
       ItemTouchHelper(
            object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT ) {

                override fun onMove(
                    p0: RecyclerView,
                    p1: RecyclerView.ViewHolder,
                    p2: RecyclerView.ViewHolder
                ): Boolean {
                    TODO("Not yet implemented")
                }

                override fun onSwiped(
                    p0: RecyclerView.ViewHolder,
                    p1: Int
                ) {
                    val position=p0.adapterPosition
                    taskList.removeAt(position)
                    saveData(taskList)
                    adapter.notifyItemRemoved(position)
                }

                override fun onChildDraw(
                    c: Canvas,
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    dX: Float,
                    dY: Float,
                    actionState: Int,
                    isCurrentlyActive: Boolean
                ) {

                    super.onChildDraw(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )

                }

            }
        ).attachToRecyclerView(binding.recylerview)

    }




            fun alertDialogDisplay() {
                val builder = AlertDialog.Builder(this)
                val customLayout = layoutInflater.inflate(R.layout.alert_dialog, null)
                val editText = customLayout.findViewById<EditText>(R.id.task_text)
                val cancel = customLayout.findViewById<Button>(R.id.cancel_button)
                val save = customLayout.findViewById<Button>(R.id.save_button)
                builder.setView(customLayout)
                val dialog = builder.create()
                dialog.show()
                save.setOnClickListener {
                    val text = editText.text.toString()
                    if (!text.isEmpty()) {
                        val task = Task(text, isChecked = false)
                        taskList.add(task)
                        dialog.dismiss()
                        adapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this, "Add a Task", Toast.LENGTH_SHORT).show()
                    }
                    saveData(taskList)
                }
                cancel.setOnClickListener {
                    dialog.dismiss()
                }
                dialog.window?.setBackgroundDrawableResource(R.color.white)

            }




            fun saveData(taskList: ArrayList<Task>) {

                val editor=sharedPreferences.edit()
                json = gson.toJson(taskList)
                editor.putString("user_data", json)
                editor.apply()
            }
            fun loadData() {

                json = sharedPreferences.getString("user_data", null).toString()
                Log.d(TAG, "loadData: $json")
                val type = object : TypeToken<ArrayList<Task>>() {}.type
                taskList = gson.fromJson(json, type) ?: ArrayList()
            }
}

