package com.example.bokhyllan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException


// Bestämmer vilken information varje bok innehåller.
// Bestämmer vilken information varje bok innehåller.
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val read: Boolean = false,
    val notes: String = "",
    val coverId: Int? = null
)


// Innehåller informationen som visas på bokhyllans skärm.
data class ShelfUiState(
    val newTitle: String = "",
    val books: List<Book> = emptyList(),

    // Innehåller böckerna som hittades via API:t.
    val searchResults: List<ApiBook> = emptyList(),

    // Bestämmer om en sökning pågår.
    val isLoading: Boolean = false,

    // Innehåller ett eventuellt felmeddelande.
    val errorMessage: String? = null
)


// Hanterar bokhyllans information och funktioner.
class ShelfViewModel : ViewModel() {

    // Compose kan upptäcka när informationen förändras.
    var uiState by mutableStateOf(ShelfUiState())
        private set

    // Bestämmer vilket id nästa bok ska få.
    private var nextId = 1

    // Håller reda på den pågående boksökningen.
    private var searchJob: Job? = null


    // Uppdaterar söktexten och söker efter böcker.
    fun onNewTitleChange(text: String) {

        // Avbryter föregående sökning.
        searchJob?.cancel()

        // Uppdaterar textfältet och tömmer gamla sökresultat.
        uiState = uiState.copy(
            newTitle = text,
            searchResults = emptyList(),
            isLoading = false,
            errorMessage = null
        )

        // Avbryter om sökfältet är tomt.
        if (text.isBlank()) return

        // Startar en ny sökning.
        searchJob = viewModelScope.launch {

            // Väntar tills användaren har slutat skriva en stund.
            delay(1000)

            // Visar att en sökning pågår.
            uiState = uiState.copy(isLoading = true)

            try {

                // Hämtar böcker från API:t.
                val response =
                    OpenLibraryClient.api.searchBooks(text.trim())

                // Sparar sökresultatet i uiState.
                uiState = uiState.copy(
                    searchResults = response.docs,
                    isLoading = false
                )

            } catch (e: CancellationException) {

                // Låter en avbruten sökning avslutas korrekt.
                throw e

            } catch (e: Exception) {

                // Visar ett felmeddelande om sökningen misslyckas.
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = "Kunde inte hämta böcker."
                )
            }
        }
    }


    // Lägger till en ny bok manuellt i listan.
    fun addBook() {

        val title = uiState.newTitle.trim()

        // Förhindrar att en bok utan titel läggs till.
        if (title.isEmpty()) return

        // Avbryter eventuell pågående sökning.
        searchJob?.cancel()

        // Skapar ett nytt bokobjekt.
        val book = Book(
            id = nextId,
            title = title,
            author = "Okänd"
        )

        // Ökar id inför nästa bok.
        nextId = nextId + 1

        // Lägger till boken och tömmer sökfältet.
        uiState = uiState.copy(
            newTitle = "",
            books = uiState.books + book,
            searchResults = emptyList(),
            isLoading = false,
            errorMessage = null
        )
    }


    // Lägger till en bok som användaren valt från API:t.
    fun addBookFromApi(apiBook: ApiBook) {

        // Avbryter eventuell pågående sökning.
        searchJob?.cancel()

        // Skapar ett nytt bokobjekt med information från API:t.
        // Skapar ett nytt bokobjekt med information från API:t.
        val book = Book(
            id = nextId,
            title = apiBook.title,
            author = apiBook.authors.joinToString(", ")
                .ifBlank { "Okänd" },
            coverId = apiBook.coverId
        )

        // Ökar id så att nästa bok får ett unikt id.
        nextId = nextId + 1

        // Lägger till boken och tömmer sökfältet.
        uiState = uiState.copy(
            books = uiState.books + book,
            newTitle = "",
            searchResults = emptyList(),
            isLoading = false,
            errorMessage = null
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

        books.add(
            index.coerceIn(0, books.size),
            book
        )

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