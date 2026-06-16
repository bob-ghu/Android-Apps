package com.example.app8_recyclerview

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class MyAdapter: RecyclerView.Adapter<customViewHolder>() {
    val catName = arrayListOf<String>("Cat 1", "Cat 2", "Cat 3", "Cat 4")
    val catImg = arrayListOf<Int>(R.drawable.cat1,R.drawable.cat2, R.drawable.cat3, R.drawable.cat4 )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): customViewHolder {
        val cellForRow = LayoutInflater.from(parent.context).inflate(R.layout.row_layout, parent, false)
        return customViewHolder(cellForRow)
    }

    override fun onBindViewHolder(holder: customViewHolder, position: Int) {
        //------------ force repeat 20 items to be shown ----------------
        val actualPos = position % catName.size //ensures the index stays within 0..3
        holder.txt_name.text = "Cat ${position+1}"
        holder.txt_desc.text = "Cat candidate ${actualPos + 1}"
        holder.imageView.setImageResource(catImg[actualPos])
        //------------- normal show of 4 items ---------------------------
//        holder.txt_name.text = catName[position]
//        holder.txt_desc.text = "Cat candidate ${position + 1}"
//        holder.imageView.setImageResource(catImg[position])
    }

    override fun getItemCount(): Int {
        return 20  // --- force to show 20 items ---
//        return catName.size
    }
}