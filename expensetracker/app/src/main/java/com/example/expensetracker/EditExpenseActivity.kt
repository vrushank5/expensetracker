package com.example.expensetracker

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.os.Bundle
import android.preference.PreferenceManager
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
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
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.datepicker.MaterialPickerOnPositiveButtonClickListener
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditExpenseActivity : AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private var selectedCurrentDate : String = ""
    private lateinit var txtCategory : TextView
    private lateinit var ivImage : ImageView
    private lateinit var edtType : EditText
    private var expense : Expense? = null

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = ContextCompat.getColor(this, R.color.appColor)
        setContentView(R.layout.activity_edit_expense)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btnCancel = findViewById<TextView>(R.id.btn_cancel)
        val layoutDate = findViewById<LinearLayout>(R.id.layoutDate)
        val btnSave = findViewById<TextView>(R.id.btnSave)
        val edtDate = findViewById<TextView>(R.id.edtDate)
        val edtAmount = findViewById<EditText>(R.id.edtAmount)
        edtType = findViewById<EditText>(R.id.edt_type)
        val edtNotes = findViewById<EditText>(R.id.edt_note)
        txtCategory = findViewById<TextView>(R.id.txt_name)
        ivImage = findViewById<ImageView>(R.id.iv_image)

        ivImage.setOnClickListener {
            showCustomDialog()
        }

        txtCategory.setOnClickListener {
            showCustomDialog()
        }

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)


        var expenseId = intent.getIntExtra("id", -1)



        CoroutineScope(Dispatchers.IO).launch {

            var databaseutils = DatabaseUtils()
            expense = databaseutils.getExpenseById(this@EditExpenseActivity,expenseId)
            var icon = DataUtils.getExpenseIcon(expense?.category?:"")
            ivImage.setImageResource(icon)
            edtType.setText(expense?.type)
            edtNotes.setText(expense?.notes)
            edtAmount.setText("₹"+expense?.amount.toString())
            selectedCurrentDate = expense?.date?:""

            txtCategory.setText(expense?.category)

            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            val formater = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val d = formater.format(parser.parse(expense?.date))
            edtDate.setText(d)
        }




        btnSave.setOnClickListener {

            var type = edtType.text.toString()
            var notes = edtNotes.text.toString()
            var amount = edtAmount.text.toString().replace("₹","")
            var category = txtCategory.text.toString()

            if(type.isEmpty() || notes.isEmpty() || amount.isEmpty() || selectedCurrentDate.isEmpty() || category.isEmpty())
            {
                Toast.makeText(this, "Please fill all the fields", Toast.LENGTH_SHORT).show()
            }
            else
            {
                CoroutineScope(Dispatchers.IO).launch {

                    var databaseUtils = DatabaseUtils()
                    var expense = databaseUtils.updateExpense(this@EditExpenseActivity,expenseId, type, category, selectedCurrentDate, notes, amount.toDouble())

                    withContext(Dispatchers.Main)
                    {
                        Toast.makeText(this@EditExpenseActivity, "Data Updated", Toast.LENGTH_SHORT).show()
                        finish()
                    }

                }
            }


        }


        edtAmount.addTextChangedListener(object : TextWatcher {
            private var currentText: String = ""

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != currentText) {
                    edtAmount.removeTextChangedListener(this)

                    val cleanString = s.toString().replace("₹", "").trim()
                    currentText = "₹$cleanString"

                    edtAmount.setText(currentText)
                    edtAmount.setSelection(currentText.length) // Move cursor to the end

                    edtAmount.addTextChangedListener(this)
                }
            }
        })

        btnCancel.setOnClickListener {
            finish()
        }

        layoutDate.setOnClickListener {
            openDatePicker() { formatedDate, date ->
                // Handle selected month and year
               edtDate.setText(date)

            }
        }

        edtDate.setOnClickListener {
            openDatePicker() { formatedDate, date ->
                // Handle selected month and year
                edtDate.setText(date)

            }
        }
    }

    private fun openDatePicker(onDateSelected: (String, String) -> Unit) {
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

                val monthFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                val date = monthFormat.format(selectedDate.time)

                val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                selectedCurrentDate = dateFormat.format(selectedDate.time)


                onDateSelected(selectedCurrentDate, date)
            }
        })

        picker.show(supportFragmentManager, picker.toString())
    }

    fun showCustomDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dailog_update_expense_category, null)

        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnAdd = dialogView.findViewById<MaterialButton>(R.id.btnAdd)

        val recyclerView = dialogView.findViewById<RecyclerView>(R.id.rv_list)
        val tabLayout = dialogView.findViewById<TabLayout>(R.id.tabLayout)

        recyclerView.layoutManager = GridLayoutManager(this,4)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()



        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.setCanceledOnTouchOutside(false)



        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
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


                    recyclerView.adapter = ExpenseRecylerAdapter(this@EditExpenseActivity,dashBoardList,"Expenses",true)
                }
                else
                {
                    var dashBoardList : MutableList<DashboardItem> = mutableListOf()
                    dashBoardList.add(DashboardItem(0,"Salary",R.drawable.ic_salary,"40,880"))
                    dashBoardList.add(DashboardItem(1,"Investment",R.drawable.ic_investment,"40,880"))
                    dashBoardList.add(DashboardItem(2,"Part-time",R.drawable.ic_part_time,"40,880"))
                    dashBoardList.add(DashboardItem(3,"Awards",R.drawable.ic_award,"-1,000"))
                    dashBoardList.add(DashboardItem(4,"Others",R.drawable.ic_menu,"-1,000"))

                    recyclerView.adapter = ExpenseRecylerAdapter(this@EditExpenseActivity,dashBoardList,"Income",true)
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


        recyclerView.adapter = ExpenseRecylerAdapter(this,dashBoardList,"Expenses",true)



        btnAdd.setOnClickListener {

            dialog.dismiss()
        }

        btnCancel.setOnClickListener {

            setCategoryAndType(expense?.category?:"", expense?.type?:"")
            dialog.dismiss()
        }

        dialog.show()
    }

    fun setCategoryAndType(category : String, type : String)
    {
        txtCategory.setText(category)
        edtType.setText(type)
        var icon = DataUtils.getExpenseIcon(category)
        ivImage.setImageResource(icon)
    }
}