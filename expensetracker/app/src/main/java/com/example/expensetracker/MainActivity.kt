package com.example.expensetracker

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.data.Expense
import com.example.expensetracker.database.DatabaseUtils
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private var userId : Int = 0
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var expenseList: MutableList<Expense>
    private var currentSelectedDate = ""
    private var currentSelectedMonth = ""
    private var currentSelectedYear = ""
    private var txtYear : TextView? = null
    private var txtMonth : TextView? = null
    private var txtDay : TextView? = null
    private var txtDate : TextView? = null

    private var txtTotalIncome : TextView? = null
    private var txtTotalExpense : TextView? = null
    private var txtTotalBalance : TextView? = null
    private var txtPlaceholder : TextView? = null

    private var txtDateIncome : TextView? = null
    private var txtDateExpense : TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.appColor)
        setContentView(R.layout.activity_main)

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)

        userId = sharedPreferences.getInt("userId", 0)

        recyclerView = findViewById<RecyclerView>(R.id.rv_list)
        val btnFab = findViewById<FloatingActionButton>(R.id.fab)
        txtPlaceholder = findViewById<TextView>(R.id.txt_placeholder)




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }




        var ivBack = findViewById<ImageView>(R.id.iv_back)
        ivBack.setOnClickListener {
            finish()
        }

        var ivlogout = findViewById<ImageView>(R.id.iv_logout)
        ivlogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }


        btnFab.setOnClickListener {
            var intent = Intent(this,AddExpenseActivity::class.java)
            intent.putExtra("selectedDate",currentSelectedDate)
            startActivity(intent)
        }

        val layoutDate = findViewById<LinearLayout>(R.id.layout_date)
        txtYear = findViewById<TextView>(R.id.txtYear)
        txtMonth = findViewById<TextView>(R.id.txtMonth)
        txtDate = findViewById<TextView>(R.id.txt_date)

        txtTotalIncome = findViewById<TextView>(R.id.txt_total_income)
        txtTotalExpense = findViewById<TextView>(R.id.txt_total_expense)
        txtTotalBalance = findViewById<TextView>(R.id.txt_total_balance)

        txtDateIncome = findViewById<TextView>(R.id.txt_income)
        txtDateExpense = findViewById<TextView>(R.id.txt_expense)

        layoutDate.setOnClickListener {
            openMonthPicker { month, year , date, day ->
                // Handle selected month and year
                txtYear?.setText(year)
                txtMonth?.setText(month)
                txtDate?.setText(date+" "+month)
                txtDay?.setText(day)

            }
        }
    }


    private fun openMonthPicker(onDateSelected: (String, String, String, String) -> Unit) {
        val calendar = Calendar.getInstance()

        // Get the current date for constraints
        val constraintsBuilder = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now()) // Prevent future dates
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setCalendarConstraints(constraintsBuilder)
            .setTitleText("Select Month and Year")
            .setSelection(calendar.timeInMillis)
            .build()

        picker.addOnPositiveButtonClickListener(MaterialPickerOnPositiveButtonClickListener {
            val selectedDate = Calendar.getInstance()
            selectedDate.timeInMillis = it

            // Validate to ensure no future date is selected
            if (selectedDate.after(Calendar.getInstance())) {
                // Notify the user or handle the invalid selection
                println("Future dates are not allowed.")
            } else {

                val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
                val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
                val dateFormat = SimpleDateFormat("dd", Locale.getDefault())
                val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
                val month = monthFormat.format(selectedDate.time)
                val year = yearFormat.format(selectedDate.time)
                val date = dateFormat.format(selectedDate.time)
                val day = dayFormat.format(selectedDate.time)

                currentSelectedMonth = month
                currentSelectedYear = year

                val formater = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val d = formater.format(selectedDate.time)
                setDateWiseData(expenseList, d)

                val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                currentSelectedDate = f.format(selectedDate.time)

                onDateSelected(month, year, date, day)
            }
        })

        picker.show(supportFragmentManager, picker.toString())
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    fun refreshData()
    {
        CoroutineScope(Dispatchers.IO).launch {
            val databaseUtils = DatabaseUtils()
            expenseList = databaseUtils.getAllExpense(this@MainActivity,userId)
            if(currentSelectedDate.isEmpty())
            {
                currentSelectedDate = getCurrentDate()
            }


            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")

            val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
            val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
            val dateFormat = SimpleDateFormat("dd", Locale.getDefault())
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())

            val month = monthFormat.format(parser.parse(currentSelectedDate))
            val year = yearFormat.format(parser.parse(currentSelectedDate))
            val date = dateFormat.format(parser.parse(currentSelectedDate))
            val day = dayFormat.format(parser.parse(currentSelectedDate))


            currentSelectedMonth = month
            currentSelectedYear = year

            withContext(Dispatchers.Main) {

                txtYear?.setText(year)
                txtMonth?.setText(month)
                txtDate?.setText(date+" "+month)
                txtDay?.setText(day)

                val formater = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val d = formater.format(parser.parse(currentSelectedDate))

                setDateWiseData(expenseList, d)
//                recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
//                recyclerView.adapter = DashboardRecylerAdapter(this@MainActivity,expenseList)
            }
        }
    }

    fun setDateWiseData(expenseList : List<Expense>,selectedDate : String)
    {
        var totalExpense : Double = 0.0
        var totalIncome : Double = 0.0
        var totalBalance : Double = 0.0

        var dateExpense : Double = 0.0
        var dateIncome : Double = 0.0


        var filterExpenseList : MutableList<Expense> = mutableListOf()
        expenseList.forEach {

            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")

            val formater = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date : String = formater.format(parser.parse(it.date))
            if(date.equals(selectedDate))
            {
                filterExpenseList.add(it)
                if(it.type.equals("Income"))
                {
                    dateIncome += it.amount
                }
                else
                {
                    dateExpense += it.amount
                }
            }

            val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
            val month : String = monthFormat.format(parser.parse(it.date))

            val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
            val year : String = yearFormat.format(parser.parse(it.date))

            if(currentSelectedMonth.equals(month) && currentSelectedYear.equals(year))
            {
                if(it.type.equals("Income"))
                {
                    totalIncome += it.amount
                }
                else
                {
                    totalExpense += it.amount
                }
            }
        }

        totalBalance = totalIncome - totalExpense
        txtTotalIncome?.setText(totalIncome.toString())
        txtTotalExpense?.setText(totalExpense.toString())
        txtTotalBalance?.setText(totalBalance.toString())

        txtDateIncome?.setText("Income : "+dateIncome)
        txtDateExpense?.setText("Expenses : "+dateExpense)

        recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
        recyclerView.adapter = DashboardRecylerAdapter(this@MainActivity,filterExpenseList)
        if(filterExpenseList.isEmpty())
        {
            txtPlaceholder?.visibility = View.VISIBLE
        }
        else
        {
            txtPlaceholder?.visibility = View.GONE
        }
    }

    fun getCurrentDate():String{
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
        return sdf.format(Date())
    }

    fun showDeleteConfirmationDialog(expense: Expense) {
        AlertDialog.Builder(this).apply {
            setTitle("Delete Expense")
            setMessage("Are you sure you want to delete this item?")
            setPositiveButton("Yes") { dialog, _ ->
                CoroutineScope(Dispatchers.IO).launch {
                    var databaseUtils = DatabaseUtils()
                    var response = databaseUtils.deleteExpense(this@MainActivity,expense.id)
                    withContext(Dispatchers.Main)
                    {
                        Toast.makeText(this@MainActivity,"Expense Deleted", Toast.LENGTH_SHORT).show()
                        refreshData()
                    }
                }
                dialog.dismiss()
            }
            setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            create()
            show()
        }
    }


    fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this).apply {
            setTitle("Logout")
            setMessage("Are you sure you want to logout from these account?")
            setPositiveButton("Yes") { dialog, _ ->
                val editor = sharedPreferences.edit()
                editor.putBoolean("isLoggedIn", false)
                editor.putString("email", "")
                editor.putInt("userId", 0)
                editor.apply()
                startActivity(Intent(this@MainActivity,LoginActivity::class.java))
                finish()
                dialog.dismiss()
            }
            setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            create()
            show()
        }
    }
}