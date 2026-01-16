package com.example.expensetracker

import android.content.Intent
import android.provider.ContactsContract.Data
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.data.Expense

class DashboardRecylerAdapter(val context: MainActivity, private val itemList: List<Expense>) :
    RecyclerView.Adapter<DashboardRecylerAdapter.MyViewHolder>() {

    // ViewHolder class to hold the item views
    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemImage: ImageView = itemView.findViewById(R.id.iv_image)
        val itemName : TextView = itemView.findViewById(R.id.txt_name)
        val itemAmount : TextView = itemView.findViewById(R.id.txt_amount)
        val layoutMain : RelativeLayout = itemView.findViewById(R.id.layoutMain)
    }

    // Inflate the item layout and create the ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dashboard, parent, false)
        return MyViewHolder(view)
    }

    // Bind data to the views in each item
    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = itemList[position]
        holder.itemName.text = currentItem.notes

        var minus = ""
        if(currentItem.type == "Expenses")
        {
            minus = "-"
        }
        else
        {
            minus = "+"
        }

        holder.itemAmount.text = minus+""+currentItem.amount.toString()
        var icon = R.drawable.ic_calendar
        icon = DataUtils.getExpenseIcon(currentItem.category)
        holder.itemImage.setImageResource(icon)

        holder.layoutMain.setOnClickListener {
            var intent = Intent(context,EditExpenseActivity::class.java)
            intent.putExtra("id",currentItem.id)
            context.startActivity(intent)
        }

        holder.layoutMain.setOnLongClickListener {
            (context as MainActivity).showDeleteConfirmationDialog(currentItem)
            return@setOnLongClickListener true
        }
    }

    // Return the total number of items
    override fun getItemCount() = itemList.size
}
