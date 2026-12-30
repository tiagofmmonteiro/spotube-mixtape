package org.spotube.spotube.modules.concerts

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.spotube.core.network.HttpClientFactory
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.core.ui.theming.appBackground
import org.spotube.spotube.core.ui.component.ApplicationMainBar
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.concerts_empty
import spotube.composeapp.generated.resources.concerts_loading
import spotube.composeapp.generated.resources.concerts_offline
import spotube.composeapp.generated.resources.concerts_retry
import spotube.composeapp.generated.resources.concerts_tickets
import spotube.composeapp.generated.resources.concerts_title
import spotube.composeapp.generated.resources.nav_concerts
import spotube.composeapp.generated.resources.mixtape91_cassette
import kotlin.time.Clock

private const val ConcertFeed =
    "https://raw.githubusercontent.com/mixtape91pt-sys/spotube-mt91/master/concerts.json"

@Serializable
private data class Concert(
    val date: LocalDate,
    val venue: String,
    val city: String,
    val tickets: String? = null,
)

@Composable
fun ConcertsScreen() {
    val client = koinInject<HttpClientFactory>()
    val uriHandler = LocalUriHandler.current
    var concerts by remember { mutableStateOf<List<Concert>?>(null) }
    var failed by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }

    LaunchedEffect(attempt) {
        try {
            val response = client.default.get(ConcertFeed)
            if (response.status == HttpStatusCode.NotFound) {
                concerts = emptyList()
                return@LaunchedEffect
            }
            check(response.status.isSuccess())
            val today = Clock.System.todayIn(TimeZone.of("Europe/Lisbon"))
            concerts = Json.decodeFromString<List<Concert>>(response.bodyAsText())
                .filter { it.date >= today }
                .sortedBy { it.date }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    Column(Modifier.fillMaxSize().appBackground(), horizontalAlignment = Alignment.CenterHorizontally) {
        ApplicationMainBar(backButton = false, title = { Text(stringResource(Res.string.nav_concerts)) })
        ConcertAgenda(concerts, failed, onRetry = {
            failed = false
            attempt++
        }, onTickets = { uriHandler.openUri(it) })
    }
}

@Composable
private fun ConcertAgenda(
    concerts: List<Concert>?,
    failed: Boolean,
    onRetry: () -> Unit,
    onTickets: (String) -> Unit,
) {
    val colors = AppTheme.colors
    val typography = AppTheme.typography
    val shape = RoundedCornerShape(12.dp)
    LazyColumn(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(colors.surfaceContainerHigh, shape)
                    .border(1.dp, colors.outlineVariant, shape)
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painterResource(Res.drawable.mixtape91_cassette),
                    contentDescription = null,
                    modifier = Modifier.size(width = 70.dp, height = 46.dp),
                )
                Text(
                    text = stringResource(Res.string.concerts_title),
                    style = typography.headlineSmall,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        val dates = concerts.orEmpty()
        if (failed || dates.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(colors.surface, shape)
                        .border(1.dp, colors.outlineVariant, shape)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(
                            when {
                                failed -> Res.string.concerts_offline
                                concerts == null -> Res.string.concerts_loading
                                else -> Res.string.concerts_empty
                            }
                        ),
                        style = typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    if (failed) {
                        MillenniumButton(onClick = onRetry) {
                            Text(stringResource(Res.string.concerts_retry))
                        }
                    }
                }
            }
        }
        items(dates) { concert ->
            val date = concert.date
            val day = date.day.toString().padStart(2, '0')
            val month = date.month.ordinal.plus(1).toString().padStart(2, '0')
            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(colors.surfaceContainer, shape)
                    .border(1.dp, colors.outlineVariant, shape)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    modifier = Modifier.background(colors.primary, RoundedCornerShape(8.dp)).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("$day/$month", style = typography.titleMedium, color = colors.onPrimary)
                    Text(date.year.toString(), style = typography.labelMedium, color = colors.onPrimary)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(concert.venue, style = typography.titleLarge, color = colors.onSurface)
                    Text(concert.city, style = typography.bodyMedium, color = colors.onSurfaceVariant)
                    concert.tickets?.takeIf { it.startsWith("https://") }?.let { tickets ->
                        MillenniumButton(onClick = { onTickets(tickets) }) {
                            Text(stringResource(Res.string.concerts_tickets))
                        }
                    }
                }
            }
        }
    }
}
