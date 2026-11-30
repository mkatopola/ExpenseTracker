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
            "1" -> addExpense(expenses)
            "2" -> listExpenses(expenses)
            "3" -> filterByCategory(expenses)
            "4" -> showTotals(expenses)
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

// Adds a new expense after basic validation
fun addExpense(expenses: MutableList<Expense>) {
    print("Enter description: ")
    val description = readln().trim()

    print("Enter amount: ")
    val amountText = readln().trim()
    val amount = amountText.toDoubleOrNull()

    print("Enter category (Food, Transport, Entertainment, Other): ")
    val category = readln().trim()

    if (description.isEmpty() || amount == null || amount <= 0.0 || category.isEmpty()) {
        println("Invalid input. Description and category are required, and amount must be a positive number.\n")
        return
    }

    expenses.add(Expense(description, amount, category))
    println("Expense added successfully!\n")
}

// Shows only the expenses that match a category
fun filterByCategory(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        println("No expenses yet.\n")
        return
    }

    print("Enter category to filter: ")
    val category = readln().trim()

    val matches = expenses.filter { it.category.equals(category, ignoreCase = true) }

    if (matches.isEmpty()) {
        println("No expenses found in category \"$category\".\n")
        return
    }

    println("\n----- Expenses in $category -----")
    for ((index, expense) in matches.withIndex()) {
        println("${index + 1}. ${expense.description} - $${"%.2f".format(expense.amount)}")
    }
    println()
}

// Shows the overall total and a total for each category
fun showTotals(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        println("No expenses yet.\n")
        return
    }

    var total = 0.0
    for (expense in expenses) {
        total += expense.amount
    }
    println("\nOverall total: $${"%.2f".format(total)}")

    // Group by category and sum each group
    val byCategory = expenses.groupBy { it.category.lowercase() }
    println("\n----- Totals by Category -----")
    for ((category, items) in byCategory) {
        var categoryTotal = 0.0
        for (item in items) {
            categoryTotal += item.amount
        }
        println("${items.first().category}: $${"%.2f".format(categoryTotal)}")
    }
    println()
}