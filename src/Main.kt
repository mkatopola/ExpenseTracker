import kotlin.system.exitProcess

// Data class that represents one expense
data class Expense(
    val description: String,
    val amount: Double,
    val category: String
)

fun main() {
    val expenses = mutableListOf<Expense>()

    while (true) {
        showMenu()
        print("Enter your choice: ")
        val choice = readln().trim()

        when (choice) {
            "1" -> println("Add expense coming soon...\n")
            "2" -> listExpenses(expenses)
            "3" -> println("Filter by category coming soon...\n")
            "4" -> println("Show totals coming soon...\n")
            "5" -> {
                println("Goodbye!")
                break
            }
            else -> println("Invalid choice. Please try again.\n")
        }
    }
}

// Displays the main menu
fun showMenu() {
    println("===== Expense Tracker =====")
    println("1. Add Expense")
    println("2. List All Expenses")
    println("3. Filter by Category")
    println("4. Show Totals")
    println("5. Exit")
}

// Lists every expense
fun listExpenses(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        println("No expenses yet.\n")
        return
    }

    println("\n----- All Expenses -----")
    for ((index, expense) in expenses.withIndex()) {
        println("${index + 1}. ${expense.description} - $${"%.2f".format(expense.amount)} (${expense.category})")
    }
    println()
}