package com.example.expensetracker.database

import android.content.ContentValues
import android.content.Context
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseUtils {

    suspend fun insertUserAsync(context: Context, user: User): Long {
        return withContext(Dispatchers.IO) {
            insertUser(context,user)
        }
    }

    private fun insertUser(context: Context,user: User): Long {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.USER_NAME, user.username)
            put(DatabaseHelper.USER_MOBILE, user.mobile)
            put(DatabaseHelper.USER_PASSWORD, user.password)
        }

        // Insert the new row and return the ID of the new row
        return db.insert(DatabaseHelper.TABLE_USER, null, values)
    }

    fun getUserByUsernameAndPassword(context: Context, username: String, password: String): User? {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val projection = arrayOf(DatabaseHelper.USER_ID,DatabaseHelper.USER_NAME,DatabaseHelper.USER_PASSWORD,DatabaseHelper.USER_MOBILE)
        val selection = "${DatabaseHelper.USER_NAME} = ? AND ${DatabaseHelper.USER_PASSWORD} = ?"
        val selectionArgs = arrayOf(username, password)

        val cursor = db.query(
            DatabaseHelper.TABLE_USER, // The table to query
            projection, // The columns to return
            selection, // The columns for the WHERE clause
            selectionArgs, // The values for the WHERE clause
            null, // Don't group the rows
            null, // Don't filter by row groups
            null // The sort order
        )

        var user: User? = null
        with(cursor) {
            if (moveToFirst()) {
                val name = getString(getColumnIndexOrThrow(DatabaseHelper.USER_NAME))
                val password = getString(getColumnIndexOrThrow(DatabaseHelper.USER_PASSWORD))
                val mobile = getString(getColumnIndexOrThrow(DatabaseHelper.USER_MOBILE))
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.USER_ID))
                user = User(id,name,mobile,password)
            }
        }
        cursor.close()

        return user
    }

    fun insertExpense(context: Context,expense: Expense): Long {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.EXPENSE_USER_ID, expense.userId)
            put(DatabaseHelper.EXPENSE_TYPE, expense.type)
            put(DatabaseHelper.EXPENSE_DATE, expense.date)
            put(DatabaseHelper.EXPENSE_NOTE, expense.notes)
            put(DatabaseHelper.EXPENSE_CATEGORY, expense.category)
            put(DatabaseHelper.EXPENSE_AMOUNT, expense.amount)
        }

        // Insert the new row and return the ID of the new row
        return db.insert(DatabaseHelper.TABLE_EXPENSE, null, values)
    }

    fun getExpenseById(context: Context, id: Int): Expense? {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val projection = arrayOf(DatabaseHelper.EXPENSE_ID,DatabaseHelper.EXPENSE_USER_ID,DatabaseHelper.EXPENSE_TYPE,DatabaseHelper.EXPENSE_AMOUNT,DatabaseHelper.EXPENSE_DATE, DatabaseHelper.EXPENSE_CATEGORY,DatabaseHelper.EXPENSE_NOTE)
        val selection = "${DatabaseHelper.EXPENSE_ID} = ?"
        val selectionArgs = arrayOf(id.toString())

        val cursor = db.query(
            DatabaseHelper.TABLE_EXPENSE, // The table to query
            projection, // The columns to return
            selection, // The columns for the WHERE clause
            selectionArgs, // The values for the WHERE clause
            null, // Don't group the rows
            null, // Don't filter by row groups
            null // The sort order
        )

        var expense : Expense? = null
        with(cursor) {
            if (moveToFirst()) {
                val type = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_TYPE))
                val amount = getDouble(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_AMOUNT))
                val date = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_DATE))
                val note = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_NOTE))
                val category = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_CATEGORY))
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_ID))
                val userId = getInt(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_USER_ID))
                expense = Expense(id,userId,type,date,note,amount, category)
            }
        }
        cursor.close()

        return expense
    }

    fun deleteExpense(context: Context, id: Int): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val selection = "${DatabaseHelper.EXPENSE_ID} = ?"
        val selectionArgs = arrayOf(id.toString())

        // Delete the selected row(s)
        return db.delete(DatabaseHelper.TABLE_EXPENSE, selection, selectionArgs)
    }

    fun getAllExpense(context: Context,userId : Int): MutableList<Expense> {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase

        val projection = arrayOf(DatabaseHelper.EXPENSE_ID,DatabaseHelper.EXPENSE_USER_ID,DatabaseHelper.EXPENSE_TYPE,DatabaseHelper.EXPENSE_AMOUNT,DatabaseHelper.EXPENSE_DATE, DatabaseHelper.EXPENSE_CATEGORY,DatabaseHelper.EXPENSE_NOTE)
        val selection = "${DatabaseHelper.EXPENSE_USER_ID} = ?"
        val selectionArgs = arrayOf(userId.toString())
        val cursor = db.query(
            DatabaseHelper.TABLE_EXPENSE,
            projection, // The columns to return
            selection, // The columns for the WHERE clause
            selectionArgs, // The values for the WHERE clause
            null, // Don't group the rows
            null, // Don't filter by row groups
            null // The sort order
        )

        val expenseList = mutableListOf<Expense>()
        with(cursor) {
            while (moveToNext()) {
                val type = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_TYPE))
                val amount = getDouble(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_AMOUNT))
                val date = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_DATE))
                val note = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_NOTE))
                val category = getString(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_CATEGORY))
                val id = getInt(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_ID))
                val userId = getInt(getColumnIndexOrThrow(DatabaseHelper.EXPENSE_USER_ID))
                expenseList.add(Expense(id,userId,type,date,note,amount, category))
            }
        }
        cursor.close()

        return expenseList
    }


    fun updateExpense(
        context: Context, id: Int, type: String, category: String, date: String, note: String, amount: Double
    ): Int {
        val dbHelper = DatabaseHelper(context)
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put(DatabaseHelper.EXPENSE_TYPE, type)
            put(DatabaseHelper.EXPENSE_CATEGORY, category)
            put(DatabaseHelper.EXPENSE_DATE, date)
            put(DatabaseHelper.EXPENSE_NOTE, note)
            put(DatabaseHelper.EXPENSE_AMOUNT, amount)  // Update the Double value
        }

        val selection = "${DatabaseHelper.EXPENSE_ID} = ?"
        val selectionArgs = arrayOf(id.toString())

        // Update the selected row(s)
        return db.update(DatabaseHelper.TABLE_EXPENSE, values, selection, selectionArgs)
    }
}