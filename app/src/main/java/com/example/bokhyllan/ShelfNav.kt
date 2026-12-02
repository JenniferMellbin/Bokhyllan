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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.bokhyllan.ui.theme.Cream
import androidx.compose.foundation.layout.Arrangement
import com.example.bokhyllan.ui.theme.Sand
import com.example.bokhyllan.ui.theme.LightSage
import com.example.bokhyllan.ui.theme.WarmWhite
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.SnackbarResult
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.bokhyllan.ui.theme.Terracotta
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip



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
    onSaveNotes: (String) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .fillMaxSize()
            .background(Cream)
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
// Kommer ihåg anteckningen medan användaren skriver.
            var notes by rememberSaveable(book.id) {
                mutableStateOf(book.notes)
            }
            // Visar en tillfällig plats för bokens omslagsbild.
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(220.dp)
                    .background(
                        color = LightSage,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📖",
                    fontSize = 64.sp
                )
            }
            // Visar bokens information om boken finns.
            // Visar bokens titel.
            Text(
                text = book.title,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

// Visar bokens författare.
            Text(
                text = "Författare: ${book.author}",
                fontSize = 18.sp,
                color = ForestGreen,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            // Visar bokens lässtatus i ett kort.
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (book.read) LightSage else WarmWhite
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ändrar bokens lässtatus.
                    Checkbox(
                        checked = book.read,
                        onCheckedChange = { onToggleRead(book.id) }
                    )

                    Column {
                        Text(
                            text = if (book.read) "Boken är läst"
                            else "Inte läst ännu",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen
                        )

                        Text(
                            text = if (book.read) "Du har läst den här boken."
                            else "Markera boken när du har läst klart.",
                            fontSize = 13.sp,
                            color = ForestGreen
                        )
                    }
                }
            }
            // Visar rubriken för anteckningar.
            Text(
                text = "Mina anteckningar",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp, bottom = 8.dp)
            )

// Textfält där användaren kan skriva sina tankar.
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = {
                    Text("Skriv dina tankar om boken...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite,
                    focusedTextColor = ForestGreen,
                    unfocusedTextColor = ForestGreen,
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = Sand
                )
            )

// Sparar anteckningen för den valda boken.
            Button(
                onClick = { onSaveNotes(notes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Spara anteckning")
            }
            // Knapp för att ta bort den valda boken.
            Button(
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    contentColor = ForestGreen
                )
            ) {
                Text("Ta bort boken")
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
// Skapar ett återanvändbart statistikkort.
@Composable
fun StatCard(
    title: String,
    count: Int,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )

            Text(
                text = title,
                fontSize = 14.sp,
                color = ForestGreen
            )
        }
    }
}
    // Bestämmer vad som visas på bokhyllans huvudskärm.
    @Composable
    fun ShelfScreen(
        state: ShelfUiState,
        onNewTitleChange: (String) -> Unit,
        onAdd: () -> Unit,
        onBookClick: (Int) -> Unit,
        onAboutClick: () -> Unit,
        onApiBookClick: (ApiBook) -> Unit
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
            // Visar statistik över antal böcker och lästa böcker.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Antal böcker",
                    count = state.books.size,
                    backgroundColor = Sand,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    title = "Lästa böcker",
                    count = state.books.count { it.read },
                    backgroundColor = LightSage,
                    modifier = Modifier.weight(1f)
                )
            }

            // Sökfält där användaren skriver bokens titel.
            OutlinedTextField(
                value = state.newTitle,
                onValueChange = onNewTitleChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Sök efter en bok") },
                placeholder = { Text("Titel eller författare...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ForestGreen,
                    unfocusedTextColor = ForestGreen,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite,
                    focusedBorderColor = ForestGreen,
                    unfocusedBorderColor = Sand
                )
            )
            // Visar en laddningssymbol medan böcker hämtas.
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(24.dp),
                    color = ForestGreen
                )
            }

// Visar ett felmeddelande om sökningen misslyckas.
            state.errorMessage?.let { message ->
                Text(
                    text = message,
                    color = Color.Red,
                    fontSize = 14.sp
                )
            }

// Visar bokförslag från Open Library.
            if (state.searchResults.isNotEmpty()) {

                Text(
                    text = "Sökförslag",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.searchResults) { apiBook ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onApiBookClick(apiBook)
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = WarmWhite
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                // Visar bokens titel.
                                Text(
                                    text = apiBook.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ForestGreen
                                )

                                // Visar bokens författare.
                                Text(
                                    text = apiBook.authors.joinToString(", ")
                                        .ifBlank { "Okänd författare" },
                                    fontSize = 14.sp,
                                    color = ForestGreen
                                )
                            }
                        }
                    }
                }
            }

            // Knapp som anropar funktionen för att lägga till en bok.
            Button(onClick = onAdd) {
                Text("Lägg till")

            }
// Anropar onAboutClick när användaren trycker på knappen.
            Button(onClick = onAboutClick) {
                Text("Om appen")
            }
            // Visar rubriken och antalet böcker i listan.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mina böcker",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )

                Text(
                    text = "${state.books.size} böcker",
                    fontSize = 14.sp,
                    color = ForestGreen
                )
            }

// Visar ett meddelande om bokhyllan är tom.
            if (state.books.isEmpty()) {
                Text(
                    text = "Din bokhylla är tom. Lägg till din första bok!",
                    color = ForestGreen,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            // Visar böckerna som individuella bokkort.
            // Visar böckerna som individuella bokkort.
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.books, key = { it.id }) { book ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBookClick(book.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = WarmWhite
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Visar bokens omslagsbild.
                            BookCover(
                                coverId = book.coverId,
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(96.dp)
                            )

                            // Visar information om boken.
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = book.title,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )

                                Text(
                                    text = "Författare: ${book.author}",
                                    fontSize = 14.sp,
                                    color = ForestGreen
                                )

                                // Visar bokens lässtatus.
                                Text(
                                    text = if (book.read) "✓ Läst"
                                    else "Inte läst ännu",
                                    fontSize = 12.sp,
                                    color = ForestGreen,
                                    modifier = Modifier.padding(top = 8.dp)
                                )

                                // Visar anteckningen om det finns en.
                                if (book.notes.isNotBlank()) {
                                    Text(
                                        text = "📝 ${book.notes}",
                                        fontSize = 13.sp,
                                        color = ForestGreen,
                                        maxLines = 2,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                            }
                        }
                    }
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

                // Hanterar appens Snackbar-meddelanden.
                val snackbarHostState = remember { SnackbarHostState() }

// Gör det möjligt att starta en coroutine.
                val scope = rememberCoroutineScope()

                // Skapar en layout som kan visa Snackbar.
                Scaffold(
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState)
                    },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->

                    // Bestämmer vilka skärmar som finns och vilken som visas först.
                    NavHost(
                        navController = navController,
                        startDestination = ShelfRoute,
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        // Kopplar ShelfRoute till bokhyllans huvudskärm.
                        composable<ShelfRoute> {
                            ShelfScreen(
                                state = viewModel.uiState,
                                onNewTitleChange = { viewModel.onNewTitleChange(it) },
                                onAdd = { viewModel.addBook() },
                                // Navigerar till bokskärmen och skickar med bokens id.
                                onBookClick = { id -> navController.navigate(BookRoute(bookId = id)) },
                                onAboutClick = { navController.navigate(AboutRoute) },

// Lägger till boken som användaren valt.
                                onApiBookClick = { apiBook ->
                                    viewModel.addBookFromApi(apiBook)
                                }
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
                                // Sparar anteckningen för den valda boken.
                                onSaveNotes = { notes ->
                                    viewModel.updateNotes(route.bookId, notes)

                                    // Visar en bekräftelse när anteckningen sparats.
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Anteckningen har sparats"
                                        )
                                    }
                                },

                                onDelete = {
                                    // Hämtar boken som ska tas bort.
                                    val deletedBook = viewModel.findBook(route.bookId)

                                    if (deletedBook != null) {

                                        // Sparar bokens placering i listan.
                                        val index = viewModel.uiState.books.indexOfFirst {
                                            it.id == deletedBook.id
                                        }

                                        // Tar bort boken och navigerar tillbaka.
                                        viewModel.removeBook(deletedBook.id)
                                        navController.popBackStack()

                                        // Visar ett meddelande med möjlighet att ångra.
                                        scope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Boken har tagits bort",
                                                actionLabel = "Ångra",
                                                withDismissAction = true
                                            )

                                            // Återställer boken om användaren trycker på Ångra.
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.restoreBook(deletedBook, index)
                                            }
                                        }
                                    }
                                },

                                onBack = { navController.popBackStack() }
                            )
                        }

                    }
                }
            }

// Visar bokens omslagsbild eller en bokikon.
@Composable
fun BookCover(
    coverId: Int?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LightSage),
        contentAlignment = Alignment.Center
    ) {

        // Visar en bokikon som reserv.
        Text(
            text = "📖",
            fontSize = 30.sp
        )

        // Hämtar omslagsbilden om ett omslagsid finns.
        if (coverId != null) {
            AsyncImage(
                model = "https://covers.openlibrary.org/b/id/$coverId-M.jpg?default=false",
                contentDescription = "Bokens omslag",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}