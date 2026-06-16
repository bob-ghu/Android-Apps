package com.example.app8_recyclerview

import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class customViewHolder(view: View): RecyclerView.ViewHolder(view) {
    val txt_name = view.findViewById<TextView>(R.id.txt_name)
    val txt_desc = view.findViewById<TextView>(R.id.txt_desc)
    val imageView = view.findViewById<ImageView>(R.id.imageView)

    init {
        itemView.setOnClickListener {
            val position: Int = adapterPosition
            val intent = Intent(itemView.context, Page2::class.java)
            intent.putExtra("KEY_Name", txt_name.text)
            itemView.context.startActivity(intent)
            Toast.makeText(itemView.context, "you clicked on ${position + 1}", Toast.LENGTH_SHORT).show()
        }
    }
}