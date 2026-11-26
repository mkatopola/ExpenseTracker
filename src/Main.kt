// Data class that represents one expense
data class Expense(
    val description: String,
    val amount: Double,
    val category: String
)

fun main() {
    // Mutable list that will hold all expenses
    val expenses = mutableListOf<Expense>()

    // Add some sample expenses
    expenses.add(Expense("Lunch at cafe", 12.50, "Food"))
    expenses.add(Expense("Uber ride", 8.75, "Transport"))
    expenses.add(Expense("Netflix subscription", 15.99, "Entertainment"))
    expenses.add(Expense("Groceries", 45.20, "Food"))

    // Display all expenses using a loop
    println("===== All Expenses =====")
    for ((index, expense) in expenses.withIndex()) {
        println("${index + 1}. ${expense.description} - $${expense.amount} (${expense.category})")
    }

    // Calculate total using a loop and an expression
    var total = 0.0
    for (expense in expenses) {
        total += expense.amount
    }
    println("\nTotal spent: $$total")
}