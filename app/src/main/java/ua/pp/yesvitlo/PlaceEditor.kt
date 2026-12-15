package ua.pp.yesvitlo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun PlaceEditor(place: Place, regions: List<Region>, repository: ScheduleRepository,
                         onClose: () -> Unit, onSave: (Place) -> Unit, onDelete: (() -> Unit)?) {
    var draft by rememberSaveable(place) { mutableStateOf(place) }
    var menu by remember { mutableStateOf("") }
    var queues by remember { mutableStateOf(emptyList<String>()) }
    var districts by remember(draft.region) { mutableStateOf(emptyList<String>()) }
    var loading by remember { mutableStateOf(true) }
    var outage by rememberSaveable(place) { mutableStateOf(place.outageMinutes?.reminderSettingText().orEmpty()) }
    var restoration by rememberSaveable(place) { mutableStateOf(place.restorationMinutes?.reminderSettingText().orEmpty()) }
    LaunchedEffect(draft.region) {
        loading = true
        val schedule = withContext(Dispatchers.IO) { repository.schedule(draft.region).schedule }
        queues = schedule.groups
        districts = schedule.noticeDistricts.distinctBy(::districtKey)
        loading = false
    }
    AlertDialog(onDismissRequest = onClose, title = { Text("Локація") }, text = {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            OutlinedTextField(draft.name, { draft = draft.copy(name = it.take(40)) }, label = { Text("Назва") }, singleLine = true)
            Box {
                TextButton(onClick = { menu = "region" }) { Text(regions.find { it.code == draft.region }?.name ?: draft.region) }
                DropdownMenu(menu == "region", { menu = "" }) {
                    for (region in regions) DropdownMenuItem(text = { Text(region.name) }, onClick = {
                        if (region.code != draft.region) draft = draft.copy(region = region.code, queue = null, noticeDistrict = null)
                        menu = ""
                    })
                }
            }
            Box {
                TextButton(onClick = { menu = "queue" }, enabled = !loading && queues.isNotEmpty()) {
                    Text(draft.queue?.let { "Черга $it" } ?: if (loading) "Завантажуємо черги…" else if (queues.isEmpty()) "Черги недоступні" else "Обрати чергу")
                }
                DropdownMenu(menu == "queue", { menu = "" }) {
                    for (queue in queues) DropdownMenuItem(text = { Text(queue) }, onClick = {
                        draft = draft.copy(queue = queue)
                        menu = ""
                    })
                }
            }
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(draft.alerts, role = Role.Switch,
                onValueChange = { draft = draft.copy(alerts = it) }), verticalAlignment = Alignment.CenterVertically) {
                Text("Сповіщення", Modifier.weight(1f))
                Switch(draft.alerts, onCheckedChange = null)
            }
            OutlinedTextField(draft.noticeDistrict.orEmpty(), { draft = draft.copy(noticeDistrict = it.take(60)) },
                label = { Text("Район для аварійних та екстрених сповіщень") },
                supportingText = { Text("Порожнє поле — усі райони. Оголошення без району надходять усім.") },
                singleLine = true, modifier = Modifier.fillMaxWidth())
            if (districts.isNotEmpty()) Box {
                TextButton(onClick = { menu = "district" }) { Text("Обрати район з оголошення") }
                DropdownMenu(menu == "district", { menu = "" }) {
                    DropdownMenuItem(text = { Text("Усі райони") }, onClick = {
                        draft = draft.copy(noticeDistrict = null)
                        menu = ""
                    })
                    for (district in districts) DropdownMenuItem(text = { Text(district) }, onClick = {
                        draft = draft.copy(noticeDistrict = district)
                        menu = ""
                    })
                }
            }
            Spacer(Modifier.height(8.dp))
            ReminderMinutesField(outage, { outage = it }, "До відключення, хв")
            Spacer(Modifier.height(8.dp))
            ReminderMinutesField(restoration, { restoration = it }, "До відновлення, хв")
            Text("Наприклад, 60, 15. Порожньо — як для всіх, 0 — вимкнено.", style = MaterialTheme.typography.bodySmall)
            if (onDelete != null) TextButton(onClick = onDelete) { Text("Видалити локацію") }
        }
    }, confirmButton = {
        TextButton(onClick = { onSave(draft.copy(name = draft.name.trim(), outageMinutes = parseReminderMinutes(outage),
            restorationMinutes = parseReminderMinutes(restoration),
            noticeDistrict = draft.noticeDistrict?.trim()?.takeIf(String::isNotBlank))) },
            enabled = draft.name.isNotBlank() && validReminderMinutes(outage) && validReminderMinutes(restoration) &&
                (draft.queue != null || !loading && queues.isEmpty())) { Text("Зберегти") }
    }, dismissButton = { TextButton(onClick = onClose) { Text("Скасувати") } })
}

@Composable
internal fun ReminderMinutesField(value: String, onChange: (String) -> Unit, label: String) {
    val invalid = !validReminderMinutes(value)
    OutlinedTextField(value, { onChange(it.take(60)) }, modifier = Modifier.fillMaxWidth(),
        label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        isError = invalid, supportingText = if (invalid) { { Text("До 10 чисел від 1 до 180 через кому.") } } else null)
}

internal fun validReminderMinutes(value: String) = value.isBlank() || parseReminderMinutes(value) != null
