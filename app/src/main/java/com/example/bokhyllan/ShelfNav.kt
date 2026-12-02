package com.example.bokhyllan

import kotlinx.serialization.Serializable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.navigation.toRoute
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.bokhyllan.ui.theme.ForestGreen


// Rutt till bokhyllans huvudskärm.
@Serializable
object ShelfRoute
// Rutt till bokskärmen som innehåller den valda bokens id.
@Serializable
data class BookRoute(val bookId: Int)
// Bestämmer vad som visas på bokskärmen.
// Rutt till skärmen som visar information om appen.
@Serializable
object AboutRoute
// Visar information om den valda boken.
@Composable
fun BookDetailScreen(
    book: Book?,
    onToggleRead: (Int) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        // Knapp för att gå tillbaka till bokhyllan.
        TextButton(onClick = onBack) {
            Text("Tillbaka")
        }

        // Kontrollerar om boken saknas.
        if (book == null) {
            Text("Boken finns inte på hyllan")
        } else {

            // Visar bokens information om boken finns.
            Text(book.title)
            Text("Författare: ${book.author}")
            // Visar en kryssruta för att markera boken som läst.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = book.read,
                    onCheckedChange = { onToggleRead(book.id) }
                )
                Text("Läst")
            }
            // Anropar funktionen för att ta bort boken.
            Button(onClick = onDelete) {
                Text("Ta bort")
            }
        }
    }

}
// Bestämmer vad som visas på skärmen Om appen.
@Composable
fun AboutScreen(onBack: () -> Unit) {

    // Placerar innehållet under varandra.
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        // Anropar funktionen för att gå tillbaka.
        TextButton(onClick = onBack) {
            Text("Tillbaka")
        }

        // Visar information om appen.
        Text("Bokhyllan, version 1")
    }
}
    // Bestämmer vad som visas på bokhyllans huvudskärm.
    @Composable
    fun ShelfScreen(
        state: ShelfUiState,
        onNewTitleChange: (String) -> Unit,
        onAdd: () -> Unit,
        onBookClick: (Int) -> Unit,
        onAboutClick: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            // Visar en välkomstrubrik högst upp på skärmen.
            Text(
                text = "Välkommen till Bokhyllan",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

// Visar en mindre välkomsttext under rubriken.
            Text(
                text = "En plats för dina berättelser",
                fontSize = 16.sp,
                color = ForestGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            )

            // Textfält där användaren skriver bokens titel.
            OutlinedTextField(
                value = state.newTitle,
                onValueChange = onNewTitleChange,
                label = { Text("Ny bok") },

                // Bestämmer textfältets färger.
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            // Knapp som anropar funktionen för att lägga till en bok.
            Button(onClick = onAdd) {
                Text("Lägg till")

            }
// Anropar onAboutClick när användaren trycker på knappen.
            Button(onClick = onAboutClick) {
                Text("Om appen")
            }
            // Visar böckerna i en scrollbar lista.
            LazyColumn {

                // Går igenom böckerna och använder deras id som nyckel.
                items(state.books, key = { it.id }) { book ->

                    // Visar bokens titel och gör raden klickbar.
                    Text(
                        text = (if (book.read) "✓ " else "") + book.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBookClick(book.id) }
                            .padding(16.dp)
                    )
                }
            }
        }
    }

    // Hanterar navigationen mellan appens skärmar.
    @Composable
    fun ShelfNav() {

        // Skapar en NavController som hanterar navigationen.
        val navController = rememberNavController()

        // Skapar en gemensam ViewModel för skärmarna.
        val viewModel: ShelfViewModel = viewModel()

        // Bestämmer vilka skärmar som finns och vilken som visas först.
        NavHost(
            navController = navController,
            startDestination = ShelfRoute
        ) {

            // Kopplar ShelfRoute till bokhyllans huvudskärm.
            composable<ShelfRoute> {
                ShelfScreen(
                    state = viewModel.uiState,
                    onNewTitleChange = { viewModel.onNewTitleChange(it) },
                    onAdd = { viewModel.addBook() },
                    // Navigerar till bokskärmen och skickar med bokens id.
                    onBookClick = { id -> navController.navigate(BookRoute(bookId = id)) },
                    onAboutClick = { navController.navigate(AboutRoute) }
                )
            }

            composable<BookRoute> { entry ->

                // Läser rutten som innehåller bokens id.
                val route = entry.toRoute<BookRoute>()

                // Letar efter rätt bok i ViewModel.
                val book = viewModel.findBook(route.bookId)

                // Skickar den valda boken till detaljskärmen.
                BookDetailScreen(
                    book = book,
                    onToggleRead = { viewModel.toggleRead(it) },

                    onDelete = {
                        // Tar bort den valda boken från listan.
                        viewModel.removeBook(route.bookId)

                        // Navigerar tillbaka till bokhyllan.
                        navController.popBackStack()
                    },

                    onBack = { navController.popBackStack() }
                )
        }

    }
    }
