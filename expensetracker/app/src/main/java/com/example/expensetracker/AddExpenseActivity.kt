package com.example.expensetracker

import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.data.Expense
import com.example.expensetracker.database.DatabaseUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date

class AddExpenseActivity : AppCompatActivity() {


    private lateinit var sharedPreferences: SharedPreferences
    var selectedDate : String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.appColor)
        setContentView(R.layout.activity_add_expense)

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        selectedDate = intent.extras?.getString("selectedDate") ?: ""
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recyclerView = findViewById<RecyclerView>(R.id.rv_list)
        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)

        // Set up the RecyclerView with the adapter and layout manager
        recyclerView.layoutManager = GridLayoutManager(this,4)

        tabLayout.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                if(tab.position == 0)
                {
                    var dashBoardList : MutableList<DashboardItem> = mutableListOf()
                    dashBoardList.add(DashboardItem(0,"Shopping",R.drawable.ic_shopping,"40,880"))
                    dashBoardList.add(DashboardItem(1,"Food",R.drawable.ic_food,"40,880"))
                    dashBoardList.add(DashboardItem(2,"Telephone",R.drawable.ic_telephone,"40,880"))
                    dashBoardList.add(DashboardItem(3,"Education",R.drawable.ic_education,"-1,000"))
                    dashBoardList.add(DashboardItem(4,"Beauty",R.drawable.ic_beauty,"-1,000"))
                    dashBoardList.add(DashboardItem(5,"Sport",R.drawable.ic_sports,"-1,000"))
                    dashBoardList.add(DashboardItem(6,"Social",R.drawable.ic_social,"-1,000"))
                    dashBoardList.add(DashboardItem(7,"Clothing",R.drawable.ic_clothing,"-1,000"))
                    dashBoardList.add(DashboardItem(8,"Car",R.drawable.ic_car,"-1,000"))
                    dashBoardList.add(DashboardItem(9,"Travel",R.drawable.ic_travel,"-1,000"))


                    recyclerView.adapter = ExpenseRecylerAdapter(this@AddExpenseActivity,dashBoardList,"Expenses",false)
                }
                else
                {
                    var dashBoardList : MutableList<DashboardItem> = mutableListOf()
                    dashBoardList.add(DashboardItem(0,"Salary",R.drawable.ic_salary,"40,880"))
                    dashBoardList.add(DashboardItem(1,"Investment",R.drawable.ic_investment,"40,880"))
                    dashBoardList.add(DashboardItem(2,"Part-time",R.drawable.ic_part_time,"40,880"))
                    dashBoardList.add(DashboardItem(3,"Awards",R.drawable.ic_award,"-1,000"))
                    dashBoardList.add(DashboardItem(4,"Others",R.drawable.ic_menu,"-1,000"))

                    recyclerView.adapter = ExpenseRecylerAdapter(this@AddExpenseActivity,dashBoardList,"Income",false)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
            }
        })





        var dashBoardList : MutableList<DashboardItem> = mutableListOf()
        dashBoardList.add(DashboardItem(0,"Shopping",R.drawable.ic_shopping,"40,880"))
        dashBoardList.add(DashboardItem(1,"Food",R.drawable.ic_food,"40,880"))
        dashBoardList.add(DashboardItem(2,"Telephone",R.drawable.ic_telephone,"40,880"))
        dashBoardList.add(DashboardItem(3,"Education",R.drawable.ic_education,"-1,000"))
        dashBoardList.add(DashboardItem(4,"Beauty",R.drawable.ic_beauty,"-1,000"))
        dashBoardList.add(DashboardItem(5,"Sport",R.drawable.ic_sports,"-1,000"))
        dashBoardList.add(DashboardItem(6,"Social",R.drawable.ic_social,"-1,000"))
        dashBoardList.add(DashboardItem(7,"Clothing",R.drawable.ic_clothing,"-1,000"))
        dashBoardList.add(DashboardItem(8,"Car",R.drawable.ic_car,"-1,000"))
        dashBoardList.add(DashboardItem(9,"Travel",R.drawable.ic_travel,"-1,000"))


        recyclerView.adapter = ExpenseRecylerAdapter(this@AddExpenseActivity,dashBoardList,"Expenses",false)



        val btnCancel = findViewById<TextView>(R.id.btn_cancel)

        btnCancel.setOnClickListener {
            finish()
        }
    }

    fun showCustomDialog(type : String, category: String) {
        val dialogView = layoutInflater.inflate(R.layout.dailog_add_expense, null)

        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAdd)
        val edtAmount = dialogView.findViewById<EditText>(R.id.edt_amount)
        val edtNotes = dialogView.findViewById<EditText>(R.id.edt_note)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnAdd.setOnClickListener {

            var amount = edtAmount.text.toString()
            var notes = edtNotes.text.toString()

            if(amount.isEmpty() || notes.isEmpty())
            {
                Toast.makeText(this,"Please fill all details",Toast.LENGTH_SHORT).show()
            }
            else
            {
                val userId = sharedPreferences.getInt("userId", 0)

                var expense = Expense(userId = userId,amount = amount.toDouble(), category = category, notes = notes, date = selectedDate, type = type)
                CoroutineScope(Dispatchers.IO).launch {
                    val databaseUtils = DatabaseUtils()
                    var data = databaseUtils.insertExpense(this@AddExpenseActivity,expense)
                   // var data = database.userDao().addExpense(expense)
                    withContext(Dispatchers.Main) {

                        Toast.makeText(
                            this@AddExpenseActivity,
                            "Expense Added Successful",
                            Toast.LENGTH_SHORT
                        ).show()
                        dialog.dismiss()
                        finish()

                    }
                }

            }


            dialog.dismiss()
        }

        btnCancel.setOnClickListener {

            dialog.dismiss()
        }

        dialog.show()
    }



}