package com.example.expensetracker.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // Create table SQL query
        val createUserTable = "CREATE TABLE $TABLE_USER (" +
                "$USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$USER_NAME TEXT, " +
                "$USER_MOBILE TEXT, " +
                "$USER_PASSWORD TEXT)"

        // Execute the SQL query
        db.execSQL(createUserTable)

        val createExpenseTable = "CREATE TABLE $TABLE_EXPENSE (" +
                "$EXPENSE_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$EXPENSE_USER_ID INTEGER, " +
                "$EXPENSE_TYPE TEXT, " +
                "$EXPENSE_DATE TEXT, " +
                "$EXPENSE_NOTE TEXT, " +
                "$EXPENSE_CATEGORY TEXT, " +
                "$EXPENSE_AMOUNT REAL)"

        // Execute the SQL query
        db.execSQL(createExpenseTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Drop the old table if it exists
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSE")
        // Recreate the table
        onCreate(db)

    }

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "SampleDatabase.db"
        const val TABLE_USER = "User"
        const val TABLE_EXPENSE = "Expense"
        const val USER_ID = "id"
        const val USER_NAME = "username"
        const val USER_MOBILE = "mobile"
        const val USER_PASSWORD = "password"

        const val EXPENSE_ID = "id"
        const val EXPENSE_USER_ID = "userId"
        const val EXPENSE_TYPE = "type"
        const val EXPENSE_DATE = "date"
        const val EXPENSE_NOTE = "note"
        const val EXPENSE_AMOUNT = "amount"
        const val EXPENSE_CATEGORY = "category"
    }
}