package com.example.bokhyllan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// Bestämmer vilken information varje bok innehåller.
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val read: Boolean = false,
    val notes: String = ""
)

// Innehåller informationen som skärmen behöver.
data class ShelfUiState(
    val newTitle: String = "",
    val books: List<Book> = emptyList()
)

// Hanterar bokhyllans information och funktioner.
class ShelfViewModel : ViewModel() {

    // Compose kan upptäcka när informationen förändras.
    var uiState by mutableStateOf(ShelfUiState())
        private set

    // Bestämmer vilket id nästa bok ska få.
    private var nextId = 1

    // Uppdaterar texten när användaren skriver.
    fun onNewTitleChange(text: String) {
        uiState = uiState.copy(newTitle = text)
    }

    // Lägger till en ny bok i listan.
    fun addBook() {
        val title = uiState.newTitle.trim()

        // Förhindrar att en bok utan titel läggs till.
        if (title.isEmpty()) return

        // Skapar ett nytt bokobjekt.
        val book = Book(
            id = nextId,
            title = title,
            author = "Okänd"
        )

        // Ökar id inför nästa bok.
        nextId = nextId + 1

        // Lägger till boken och tömmer textfältet.
        uiState = uiState.copy(
            newTitle = "",
            books = uiState.books + book
        )
    }

    // Ändrar lässtatus på den valda boken.
    fun toggleRead(id: Int) {
        uiState = uiState.copy(
            books = uiState.books.map {
                if (it.id == id) {
                    it.copy(read = !it.read)
                } else {
                    it
                }
            }
        )
    }

    // Letar efter en bok med ett specifikt id.
    // Returnerar null om boken inte hittas.
    fun findBook(id: Int?): Book? =
        uiState.books.find { it.id == id }

    // Tar bort boken som har det angivna id:t.
    fun removeBook(id: Int) {
        uiState = uiState.copy(
            books = uiState.books.filter {
                it.id != id
            }
        )
    }

    // Återställer en borttagen bok på dess tidigare plats.
    fun restoreBook(book: Book, index: Int) {
        val books = uiState.books.toMutableList()

        books.add(index.coerceIn(0, books.size), book)

        uiState = uiState.copy(books = books)
    }

    // Uppdaterar anteckningen för den valda boken.
    fun updateNotes(id: Int, notes: String) {
        uiState = uiState.copy(
            books = uiState.books.map {
                if (it.id == id) {
                    it.copy(notes = notes)
                } else {
                    it
                }
            }
        )
    }
}