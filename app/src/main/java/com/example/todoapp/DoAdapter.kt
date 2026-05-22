package com.example.todoapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DoAdapter(val taskList: ArrayList<Task>, val  onItemChecked:(Int, Boolean)-> Unit) : RecyclerView.Adapter<DoAdapter.MyclassViewHolder>() {

    class MyclassViewHolder (itemView: View): RecyclerView.ViewHolder(itemView){
        val addTask: TextView =itemView.findViewById(R.id.text_task)

        val isChecked : CheckBox=itemView.findViewById(R.id.checkbox)
    }
    override fun onCreateViewHolder(
        p0: ViewGroup,
        p1: Int
    ): DoAdapter.MyclassViewHolder {
        val view= LayoutInflater.from(p0.context).inflate(R.layout.item_list,p0,false)
        return MyclassViewHolder(view)
    }

    override fun onBindViewHolder(p0: DoAdapter.MyclassViewHolder, p1: Int) {
        val task=taskList[p1]
        p0.addTask.text=task.taskName
        p0.isChecked.isChecked=task.isChecked
        p0.isChecked.setOnCheckedChangeListener { _, isChecked ->
            onItemChecked(p1,isChecked)
        }
    }

    override fun getItemCount(): Int {
       return taskList.size
    }
}