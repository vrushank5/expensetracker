package com.example.expensetracker

object DataUtils {

    fun getExpenseIcon(name : String) : Int
    {


        var icon = R.drawable.ic_calendar
        icon = when(name)
        {
            "Shopping" -> R.drawable.ic_shopping
            "Food" -> R.drawable.ic_food
            "Telephone" -> R.drawable.ic_telephone
            "Education" -> R.drawable.ic_education
            "Beauty" -> R.drawable.ic_beauty
            "Sport" -> R.drawable.ic_sports
            "Social" -> R.drawable.ic_social
            "Clothing" -> R.drawable.ic_clothing
            "Car" -> R.drawable.ic_car
            "Travel" -> R.drawable.ic_travel

            "Salary" -> R.drawable.ic_salary
            "Investment" -> R.drawable.ic_investment
            "Part-time" -> R.drawable.ic_part_time
            "Awards" -> R.drawable.ic_award
            "Others" -> R.drawable.ic_menu


            else -> R.drawable.ic_categories
        }

        return icon
    }
}