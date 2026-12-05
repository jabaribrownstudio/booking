package com.jabaribrownstudio.admin

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

private val FILTERS = listOf("Upcoming", "Pending", "Past", "Cancelled")

private fun filtered(all: List<Booking>, f: String): List<Booking> {
    val now = LocalDateTime.now()
    fun over(b: Booking) = (b.endDateTime ?: b.startDateTime)?.isBefore(now) == true
    return when (f) {
        "Upcoming" -> all.filter { it.isActive && !over(it) }.sortedBy { it.startDateTime }
        "Pending" -> all.filter { it.status == "Pending" && !over(it) }.sortedBy { it.startDateTime }
        "Past" -> all.filter { it.isActive && over(it) }.sortedByDescending { it.startDateTime }
        else -> all.filter { !it.isActive }.sortedByDescending { it.startDateTime }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsTab(vm: MainViewModel, pad: PaddingValues) {
    val d = vm.data
    var showAdd by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf<Booking?>(null) }
    var pickedDay by remember { mutableStateOf<LocalDate?>(null) }
    Box(Modifier.fillMaxSize().padding(pad)) {
        PullToRefreshBox(isRefreshing = vm.loading, onRefresh = { vm.load() }, modifier = Modifier.fillMaxSize()) {
            val all = d?.bookings ?: emptyList()
            // Sorting, grouping and counting only re-run when the data or filter changes, not on every redraw.
            val list by produceState(emptyList<Booking>(), all, vm.filter) { value = withContext(Dispatchers.Default) { filtered(all, vm.filter) } }
            val shown = remember(list, pickedDay) { if (pickedDay == null) list else list.filter { it.localDate == pickedDay } }
            val hero = if (vm.filter == "Upcoming" && pickedDay == null) shown.firstOrNull() else null
            val groups = remember(shown, hero) { (if (hero != null) shown.drop(1) else shown).groupBy { it.date } }
            val stats by produceState(Triple(0, 0, 0), all) {
                value = withContext(Dispatchers.Default) {
                    val today = LocalDate.now(); val now = LocalDateTime.now()
                    Triple(
                        all.count { it.isActive && it.localDate == today && (it.endDateTime ?: it.startDateTime)?.isAfter(now) == true },
                        all.count { b -> b.isActive && b.localDate.let { it != null && !it.isBefore(today) && !it.isAfter(today.plusDays(29)) } },
                        filtered(all, "Pending").size
                    )
                }
            }
            val (todayN, weekN, pendN) = stats
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                        Avatar(d?.me?.avatar ?: "", d?.me?.name ?: "", 48.dp)
                        Column(Modifier.weight(1f)) {
                            Text("Welcome back,", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(d?.me?.name?.ifBlank { null } ?: AppConfig.BUSINESS, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        }
                    }
                    Text("Bookings", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 14.dp, bottom = 14.dp))
                    // Pill switcher for the filters
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.surface).padding(4.dp)) {
                        FILTERS.forEach { f ->
                            val on = vm.filter == f
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(50))
                                    .background(if (on) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { vm.filter = f; vm.openRow = -1; pickedDay = null }.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(f, style = MaterialTheme.typography.labelLarge, maxLines = 1,
                                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    // One soft card with the three counts
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surface).padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Stat("Today", todayN, Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Stat("Next 30 days", weekN, Modifier.weight(1f))
                        Box(Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outlineVariant))
                        Stat("Pending", pendN, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    // Date strip: tap a day to see just that day, tap again to clear
                    val days = remember { (0 until 21).map { LocalDate.now().plusDays(it.toLong()) } }
                    val perDay = remember(all) { all.filter { it.isActive }.mapNotNull { it.localDate }.groupingBy { it }.eachCount() }
                    val cs = MaterialTheme.colorScheme
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(days) { day ->
                            val picked = pickedDay == day
                            val isToday = day == LocalDate.now()
                            // Today is inverted (dark chip in light mode, light chip in dark mode). The chosen day gets an outline.
                            val bgc = if (isToday) cs.primary else cs.surface
                            val fg = if (isToday) cs.onPrimary else cs.onSurface
                            val n = perDay[day] ?: 0
                            Column(
                                Modifier.width(54.dp).clip(RoundedCornerShape(20.dp)).background(bgc)
                                    .then(if (picked) Modifier.border(2.dp, if (isToday) cs.outline else cs.primary, RoundedCornerShape(20.dp)) else Modifier)
                                    .clickable { pickedDay = if (picked) null else day; vm.openRow = -1 }.padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleMedium, color = fg)
                                Text(day.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.getDefault()), style = MaterialTheme.typography.labelMedium, color = fg.copy(alpha = 0.7f))
                                // A bar on days with bookings (longer when there are two or more)
                                Box(Modifier.padding(top = 7.dp).width(if (n >= 2) 30.dp else 18.dp).height(5.dp).clip(RoundedCornerShape(50)).background(if (n > 0) fg else androidx.compose.ui.graphics.Color.Transparent))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (d == null) {
                    item { Text(if (vm.loading) "Loading…" else "Pull down to load your bookings.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp)) }
                } else if (shown.isEmpty()) {
                    item { Text("Nothing here.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp)) }
                } else {
                    if (hero != null) item(key = "hero") {
                        Text("Next up", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 10.dp, bottom = 10.dp))
                        HeroCard(hero) { vm.focusRow = hero.row }
                    }
                    groups.forEach { (date, bs) ->
                        item(key = "h$date") {
                            Text(
                                Fmt.longDay(bs.first().localDate), style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp)
                            )
                        }
                        items(bs, key = { it.row }) { b ->
                            BookingCard(b, expanded = vm.openRow == b.row, onToggle = { vm.openRow = if (vm.openRow == b.row) -1 else b.row }, onStatus = { s, note -> if (s == "Confirmed" && d?.me?.isManager == true) confirming = b else vm.setStatus(b.row, s, comment = note) }, onRemind = { vm.remindBooking(b.row) })
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    if (d.truncated && !vm.showingAll && vm.filter == "Past") item(key = "older") {
                        androidx.compose.material3.TextButton(onClick = { vm.loadOlder() }, modifier = Modifier.fillMaxWidth()) { Text("Load older bookings") }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { showAdd = true },
            icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Booking") },
            containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp)
        )
    }
    if (showAdd) AddBookingSheet(vm, onClose = { showAdd = false })
    confirming?.let { ConfirmBookingDialog(vm, it) { confirming = null } }
    LaunchedEffect(vm.openAdd) { if (vm.openAdd) { showAdd = true; vm.openAdd = false } }
    val focus = d?.bookings?.firstOrNull { it.row == vm.focusRow }
    if (focus != null) {
        ModalBottomSheet(onDismissRequest = { vm.focusRow = -1 }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.background) {
            Column(Modifier.navigationBarsPadding().padding(horizontal = 16.dp).padding(bottom = 20.dp)) {
                Text(Fmt.longDay(focus.localDate), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
                BookingCard(focus, expanded = true, onToggle = { }, onStatus = { s, note ->
                    vm.focusRow = -1
                    if (s == "Confirmed" && d?.me?.isManager == true) confirming = focus else vm.setStatus(focus.row, s, comment = note)
                }, onRemind = { vm.remindBooking(focus.row) })
            }
        }
    }
}

@Composable
private fun Stat(label: String, n: Int, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(n.toString(), style = MaterialTheme.typography.headlineMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** The next booking, as one dark card. Tap for the full details and actions. */
@Composable
private fun HeroCard(b: Booking, onClick: () -> Unit) {
    val dark = isSystemInDarkTheme()
    val bg = if (dark) androidx.compose.ui.graphics.Color(0xFF262626) else androidx.compose.ui.graphics.Color(0xFF0A0A0A)
    val fg = androidx.compose.ui.graphics.Color.White
    val soft = fg.copy(alpha = 0.6f)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(bg).clickable { onClick() }.padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(b.name, style = MaterialTheme.typography.titleMedium, color = fg, maxLines = 1, modifier = Modifier.weight(1f))
            Text(b.status, style = MaterialTheme.typography.labelMedium, color = fg, modifier = Modifier.clip(RoundedCornerShape(50)).background(fg.copy(alpha = 0.16f)).padding(horizontal = 10.dp, vertical = 4.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row {
            Column(Modifier.weight(1f)) {
                Text(Fmt.time(b.start), style = MaterialTheme.typography.headlineMedium, color = fg)
                Text(Fmt.longDay(b.localDate), style = MaterialTheme.typography.bodyMedium, color = soft)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(Fmt.time(b.end), style = MaterialTheme.typography.headlineMedium, color = fg)
                if (b.duration > 0) Text("${b.duration} min", style = MaterialTheme.typography.bodyMedium, color = soft)
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(fg.copy(alpha = 0.10f)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(b.pkg.ifBlank { "Session" }, style = MaterialTheme.typography.titleMedium, color = fg, maxLines = 1)
                if (b.location.isNotBlank()) Text(b.location, style = MaterialTheme.typography.bodyMedium, color = soft, maxLines = 1)
            }
            if (b.price.isNotBlank()) Text(Fmt.money(b.price), style = MaterialTheme.typography.titleMedium, color = fg)
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val dark = isSystemInDarkTheme()
    Text(
        status, style = MaterialTheme.typography.labelMedium, color = StatusColors.fg(status, dark),
        modifier = Modifier.clip(RoundedCornerShape(50)).background(StatusColors.bg(status, dark)).padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
private fun BookingCard(b: Booking, expanded: Boolean, onToggle: () -> Unit, onStatus: (String, String) -> Unit, onRemind: () -> Unit = {}) {
    val ctx = LocalContext.current
    var confirmCancel by remember { mutableStateOf(false) }
    var cancelNote by remember { mutableStateOf("") }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().animateContentSize().clickable { onToggle() }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(78.dp)) {
                    Text(Fmt.time(b.start), style = MaterialTheme.typography.titleMedium)
                    Text(Fmt.time(b.end), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(Modifier.weight(1f)) {
                    Text(b.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        listOf(b.pkg, if (b.duration > 0) "${b.duration} min" else "").filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
                    )
                }
                StatusPill(b.status)
            }
            if (expanded) {
                Spacer(Modifier.height(14.dp))
                Detail("Price", Fmt.money(b.price))
                Detail("Phone", b.phone)
                Detail("Email", b.email)
                Detail("Instagram", b.instagram)
                Detail("Location", b.location)
                Detail("Notes", b.notes)
                Detail("Handled by", b.handledBy)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (b.phone.isNotBlank()) {
                        item { Contact("Call", Icons.Outlined.Call) { open(ctx, Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + b.phone.filter { c -> c.isDigit() || c == '+' }))) } }
                        item { Contact("WhatsApp", Icons.Outlined.Chat) { open(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/" + waNumber(b.phone)))) } }
                    }
                    if (b.email.isNotBlank()) item { Contact("Email", Icons.Outlined.Email) { open(ctx, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + b.email))) } }
                    if (b.instagram.isNotBlank()) item { Contact("Instagram", Icons.Outlined.PhotoCamera) { open(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/" + b.instagram.trim().trimStart('@').substringAfterLast('/')))) } }
                }
                if (b.isActive && b.email.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onRemind, modifier = Modifier.fillMaxWidth()) { Text("Send reminder to client") }
                    if (b.status == "Confirmed") Text("The client is also reminded automatically the day before.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (b.status != "Confirmed") Button(onClick = { onStatus("Confirmed", "") }, modifier = Modifier.weight(1f)) { Text("Confirm") }
                    if (b.status != "Pending") OutlinedButton(onClick = { onStatus("Pending", "") }, modifier = Modifier.weight(1f)) { Text("Set pending") }
                    if (b.status != "Cancelled") OutlinedButton(
                        onClick = { confirmCancel = true }, modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) { Text("Cancel") }
                }
            }
        }
    }
    if (confirmCancel) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmCancel = false },
        title = { Text("Cancel this booking?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${b.name}'s time will open up again for other clients.")
                androidx.compose.material3.OutlinedTextField(
                    cancelNote, { cancelNote = it }, label = { Text("Comment (optional)") },
                    supportingText = { Text(if (b.email.isNotBlank()) "Included in the cancellation email to the client." else "Saved in the booking's notes.") },
                    modifier = Modifier.fillMaxWidth(), minLines = 2
                )
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { confirmCancel = false; onStatus("Cancelled", cancelNote); cancelNote = "" }) { Text("Cancel booking") } },
        dismissButton = { androidx.compose.material3.TextButton(onClick = { confirmCancel = false }) { Text("Keep it") } }
    )
}

@Composable
private fun Detail(label: String, value: String) {
    if (value.isBlank()) return
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(92.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun Contact(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
        Icon(icon, null, Modifier.width(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label)
    }
}

private fun waNumber(p: String): String {
    val d = p.filter { it.isDigit() }
    return when {
        d.length == 7 -> "1876$d"
        d.length == 10 -> "1$d"
        else -> d
    }
}

private fun open(ctx: Context, i: Intent) {
    try { ctx.startActivity(i) } catch (e: Exception) { }
}
