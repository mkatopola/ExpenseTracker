import java.io.File
import java.io.IOException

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

// True when the amount is a real, positive number (rejects NaN and Infinity)
fun isValidAmount(amount: Double): Boolean =
    amount.isFinite() && amount > 0.0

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

            val description = parts[0].trim()
            val amount = parts[1].trim().toDoubleOrNull() ?: return null
            val category = parts[2].trim()

            if (description.isBlank() || category.isBlank() || !isValidAmount(amount)) return null

            return Expense(description, amount, category)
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

    if (description.isEmpty() || description.contains('|') ||
        amount == null || !isValidAmount(amount) ||
        category.isEmpty() || category.contains('|')
    ) {
        println(
            "Invalid input. Description and category are required and cannot contain '|'. " +
                "Amount must be a finite positive number.\n"
        )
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

    try {
        file.writeText(expenses.joinToString("\n") { it.toFileString() })
        println("Saved ${expenses.size} expense(s) to \"$filename\".\n")
    } catch (e: IOException) {
        println("Error saving expenses: ${e.message}\n")
    }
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
    var skippedLines = 0

    try {
        for (line in selected.readLines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val expense = Expense.fromFileString(trimmed)
            if (expense != null) {
                loaded.add(expense)
            } else {
                skippedLines++
            }
        }
    } catch (e: IOException) {
        println("Error loading expenses: ${e.message}\n")
        return
    }

    if (loaded.isEmpty()) {
        println("No valid expenses found in \"${selected.name}\". Current list was not changed.\n")
        return
    }

    expenses.clear()
    expenses.addAll(loaded)
    print("Loaded ${expenses.size} expense(s) from \"${selected.name}\".")
    if (skippedLines > 0) {
        print(" Skipped $skippedLines invalid line(s).")
    }
    println("\n")
}
