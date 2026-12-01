import java.io.File

// ============================================================
//  Personal Expense Tracker
//  CSE 310 - Applied Programming (Module 3: Kotlin)
//  Author: Moffat Katopola
// ============================================================
//  This program demonstrates:
//  - val and var (immutable and mutable variables)
//  - Expressions, conditionals, and loops
//  - Functions and a data class
//  - Collections (mutableListOf, filter, groupBy)
//  - The when expression
//  - Reading from and writing to a file
// ============================================================

// Represents one expense
data class Expense(
    val description: String,
    val amount: Double,
    val category: String
) {
    // Format used in the file: description|amount|category
    fun toFileString(): String = "$description|$amount|$category"

    companion object {
        // Builds an Expense from one file line, or returns null if the line is bad
        fun fromFileString(line: String): Expense? {
            val parts = line.split("|")
            if (parts.size != 3) return null

            val amount = parts[1].toDoubleOrNull() ?: return null
            if (parts[0].isBlank() || parts[2].isBlank() || amount <= 0.0) return null

            return Expense(parts[0], amount, parts[2])
        }
    }
}

fun main() {
    val expenses = mutableListOf<Expense>()

    // Main program loop
    while (true) {
        showMenu()
        print("Enter your choice: ")
        val choice = readln().trim()

        when (choice) {
            "1" -> loadFromFile(expenses)
            "2" -> addExpense(expenses)
            "3" -> listExpenses(expenses)
            "4" -> filterByCategory(expenses)
            "5" -> showTotals(expenses)
            "6" -> saveToFile(expenses)
            "7" -> {
                println("Goodbye!")
                break
            }
            else -> println("Invalid choice. Please try again.\n")
        }
    }
}

// ------------------------------------------------------------
// Displays the main menu
// ------------------------------------------------------------
fun showMenu() {
    println("===== Expense Tracker =====")
    println("1. Load from File")
    println("2. Add Expense")
    println("3. List All Expenses")
    println("4. Filter by Category")
    println("5. Show Totals")
    println("6. Save to File")
    println("7. Exit")
}

// ------------------------------------------------------------
// Lists every expense
// ------------------------------------------------------------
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

// ------------------------------------------------------------
// Adds a new expense after basic validation
// ------------------------------------------------------------
fun addExpense(expenses: MutableList<Expense>) {
    print("Enter description: ")
    val description = readln().trim()

    print("Enter amount: ")
    val amount = readln().trim().toDoubleOrNull()

    print("Enter category (Food, Transport, Entertainment, Other): ")
    val category = readln().trim()

    if (description.isEmpty() || amount == null || amount <= 0.0 || category.isEmpty()) {
        println("Invalid input. Description and category are required, and amount must be a positive number.\n")
        return
    }

    expenses.add(Expense(description, amount, category))
    println("Expense added successfully!\n")
}

// ------------------------------------------------------------
// Lists existing categories, then shows expenses for the one selected
// ------------------------------------------------------------
fun filterByCategory(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        println("No expenses yet.\n")
        return
    }

    // Keep the first spelling of each category and ignore duplicates
    val categories = mutableListOf<String>()
    for (expense in expenses) {
        val alreadyListed = categories.any { it.equals(expense.category, ignoreCase = true) }
        if (!alreadyListed) {
            categories.add(expense.category)
        }
    }

    println("\n----- Categories -----")
    for ((index, category) in categories.withIndex()) {
        println("${index + 1}. $category")
    }

    print("\nEnter the number of the category: ")
    val choice = readln().trim().toIntOrNull()

    if (choice == null || choice < 1 || choice > categories.size) {
        println("Invalid selection.\n")
        return
    }

    val selected = categories[choice - 1]
    val matches = expenses.filter { it.category.equals(selected, ignoreCase = true) }

    println("\n----- Expenses in $selected -----")
    for ((index, expense) in matches.withIndex()) {
        println("${index + 1}. ${expense.description} - $${"%.2f".format(expense.amount)}")
    }
    println()
}

// ------------------------------------------------------------
// Shows the overall total and a total for each category
// ------------------------------------------------------------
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

    val byCategory = expenses.groupBy { it.category.lowercase() }
    println("\n----- Totals by Category -----")
    for ((_, items) in byCategory) {
        var categoryTotal = 0.0
        for (item in items) {
            categoryTotal += item.amount
        }
        println("${items.first().category}: $${"%.2f".format(categoryTotal)}")
    }
    println()
}

// ------------------------------------------------------------
// Saves all expenses. The user chooses the file name.
// Asks before overwriting an existing file.
// ------------------------------------------------------------
fun saveToFile(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        println("No expenses to save.\n")
        return
    }

    print("Enter filename (without extension): ")
    var filename = readln().trim()

    if (filename.isEmpty()) {
        println("Filename cannot be empty.\n")
        return
    }

    if (!filename.endsWith(".txt", ignoreCase = true)) {
        filename += ".txt"
    }

    val file = File(filename)
    if (file.exists()) {
        print("File \"$filename\" already exists. Overwrite? (y/n): ")
        val answer = readln().trim()
        if (!answer.equals("y", ignoreCase = true)) {
            println("Save cancelled.\n")
            return
        }
    }

    file.writeText(expenses.joinToString("\n") { it.toFileString() })
    println("Saved ${expenses.size} expense(s) to \"$filename\".\n")
}

// ------------------------------------------------------------
// Lists .txt files and loads the one the user picks.
// Current expenses stay unchanged if the file has no valid lines.
// ------------------------------------------------------------
fun loadFromFile(expenses: MutableList<Expense>) {
    val folder = File(".")
    val files = folder.listFiles { file ->
        file.isFile && file.name.endsWith(".txt", ignoreCase = true)
    }?.sortedBy { it.name.lowercase() } ?: emptyList()

    if (files.isEmpty()) {
        println("No .txt files found in the current directory.\n")
        return
    }

    println("\n----- Available Files -----")
    for ((index, file) in files.withIndex()) {
        println("${index + 1}. ${file.name}")
    }

    print("\nEnter the number of the file to load: ")
    val choice = readln().trim().toIntOrNull()

    if (choice == null || choice < 1 || choice > files.size) {
        println("Invalid selection.\n")
        return
    }

    val selected = files[choice - 1]
    val loaded = mutableListOf<Expense>()

    for (line in selected.readLines()) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) continue
        val expense = Expense.fromFileString(trimmed)
        if (expense != null) {
            loaded.add(expense)
        }
    }

    if (loaded.isEmpty()) {
        println("No valid expenses found in \"${selected.name}\". Current list was not changed.\n")
        return
    }

    expenses.clear()
    expenses.addAll(loaded)
    println("Loaded ${expenses.size} expense(s) from \"${selected.name}\".\n")
}