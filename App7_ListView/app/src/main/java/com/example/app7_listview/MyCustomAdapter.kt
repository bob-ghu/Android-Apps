package com.example.app7_listview

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.view.LayoutInflaterCompat

class MyCustomAdapter : BaseAdapter() {
    val itemNames = arrayOf (
        "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL",
        "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL",
        "Kotlin", "PHP", "ASP.NET", "Python", "Visual Basic", "Javascript", "SQL"
    )

    override fun getCount(): Int {
        return itemNames.size
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View? {
//        val textView = TextView(parent?.context)
//        textView.text = "Items ${position}"
//        return textView
//        ---------------------------------------------------------
//        val layoutInflater = LayoutInflater.from(parent?.context)
//        val rowLayout = layoutInflater.inflate(R.layout.row_layout, parent, false)
//        val itemName = rowLayout.findViewById<TextView>(R.id.textName)
//        val itemDesc = rowLayout.findViewById<TextView>(R.id.textBottom)
//        itemName.text = itemNames[position]
//        itemDesc.text = "This is item: $position. Description: ${itemNames[position]}"
//        Log.i("msg", "View: $position created")
//        return rowLayout

        val rowLayout: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            rowLayout = LayoutInflater.from(parent?.context).inflate(R.layout.row_layout, parent, false)
            Log.i("msg", "findViewById Item Number: $position")
            val itemName = rowLayout.findViewById<TextView>(R.id.textName)
            val itemNum = rowLayout.findViewById<TextView>(R.id.textBottom)
            viewHolder = ViewHolder(itemName, itemNum)

            // Attach the ViewHolder to the rowLayout using tag so you don't have to call findViewById() again later.
            rowLayout.tag = viewHolder
            Log.i("msg", "Construct View: $position")
        }
        else {
            rowLayout = convertView

            // Retrieve the ViewHolder from tag to access its TextViews without calling findViewById() again.
            viewHolder = rowLayout.tag as ViewHolder
            Log.i("msg", "Re-use View: $position")
        }

        viewHolder.nameTextView.text = itemNames.get(position)
        viewHolder.numberTextView.text = "Item number: ${position}"
        return rowLayout
    }

    override fun getItem(position: Int): Any? {
        return 0
    }

    override fun getItemId(position: Int): Long {
        return 0
    }
}