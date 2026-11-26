// Data class that represents one expense
data class Expense(
    val description: String,
    val amount: Double,
    val category: String
)

fun main() {
    // Create a few sample expenses
    val expense1 = Expense("Lunch at cafe", 12.50, "Food")
    val expense2 = Expense("Uber ride", 8.75, "Transport")
    val expense3 = Expense("Netflix subscription", 15.99, "Entertainment")

    // Print them
    println("===== Sample Expenses =====")
    println(expense1)
    println(expense2)
    println(expense3)

    // Access individual properties
    println("\nFirst expense amount: $${expense1.amount}")
    println("Category of second expense: ${expense2.category}")
}