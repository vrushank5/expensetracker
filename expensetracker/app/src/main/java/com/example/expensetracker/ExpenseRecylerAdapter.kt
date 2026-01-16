package com.example.expensetracker

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ExpenseRecylerAdapter(val context : Context ,private val itemList: List<DashboardItem>,private val type : String,private val isFromDialog : Boolean) :
    RecyclerView.Adapter<ExpenseRecylerAdapter.MyViewHolder>() {
        var selectedItem : Int = -1
    // ViewHolder class to hold the item views
    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemImage: ImageView = itemView.findViewById(R.id.iv_image)
        val itemName : TextView = itemView.findViewById(R.id.txt_name)
        val layoutMain : RelativeLayout = itemView.findViewById(R.id.layout_image)
        val layoutBackground : LinearLayout = itemView.findViewById(R.id.layout_main)
    }

    // Inflate the item layout and create the ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_add_expense, parent, false)
        return MyViewHolder(view)
    }

    // Bind data to the views in each item
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = itemList[position]
        holder.itemName.text = currentItem.name
        holder.itemImage.setImageResource(currentItem.icon)

        if(isFromDialog)
        {
            if(position == selectedItem)
            {
                holder.layoutBackground.setBackgroundColor(context.resources.getColor(com.google.android.material.R.color.material_grey_100))
            }
            else{
                holder.layoutBackground.setBackgroundColor(context.resources.getColor(R.color.white))
            }
            holder.layoutBackground.setOnClickListener {
                (context as EditExpenseActivity).setCategoryAndType(currentItem.name,type)
                selectedItem = position
                notifyDataSetChanged()
            }
        }
        else
        {
            holder.layoutMain.setOnClickListener {
                var layoutAmount = (context as AddExpenseActivity).findViewById<LinearLayout>(R.id.layout_amount)
                (context as AddExpenseActivity).showCustomDialog(type,currentItem.name)
            }
        }

    }

    // Return the total number of items
    override fun getItemCount() = itemList.size
}
