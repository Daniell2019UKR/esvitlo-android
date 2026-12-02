package ua.pp.yesvitlo

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class WidgetSetup : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(Activity.RESULT_CANCELED)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID ||
            AppWidgetManager.getInstance(this).getAppWidgetInfo(id)?.provider != ComponentName(this, NextWidget::class.java)) {
            finish()
            return
        }
        val prefs = getSharedPreferences("esvitlo", MODE_PRIVATE)
        val places = prefs.places()
        val regions = ScheduleRepository(prefs).cachedRegions().associate { it.code to it.name }
        val theme = ThemeMode.fromPreference(prefs.getString("theme", null))
        setContent {
            val dark = theme.isDark(isSystemInDarkTheme())
            LaunchedEffect(dark) {
                val style = SystemBarStyle.auto(0x00ffffff, 0x00000000) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            ExpressiveTheme(dark) {
                var selectedId by rememberSaveable(id) { mutableStateOf(prefs.widgetPlace(id)?.id) }
                val selected = places.find { it.id == selectedId }
                val colors = MaterialTheme.colorScheme
                Scaffold(containerColor = colors.surface) { insets ->
                    Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
                        Column(Modifier.widthIn(max = 640.dp).fillMaxSize().padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(painterResource(R.drawable.ic_svitlo_mark), null,
                                    Modifier.size(28.dp), tint = colors.primary)
                                Text("Локація віджета", style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(16.dp))
                            LazyColumn(
                                Modifier.weight(1f).selectableGroup(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (places.isEmpty()) item {
                                    Text("Додайте локацію в налаштуваннях єСвітло.",
                                        color = colors.onSurfaceVariant)
                                }
                                items(places, key = { it.id }) { place ->
                                    val checked = place.id == selectedId
                                    val region = regions[place.region]
                                        ?: if (place.region == "o") "Одеса та область" else place.region
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (checked) colors.secondaryContainer else colors.surfaceContainer,
                                        contentColor = if (checked) colors.onSecondaryContainer else colors.onSurface
                                    ) {
                                        Row(
                                            Modifier.fillMaxWidth().heightIn(min = 64.dp)
                                                .selectable(checked, role = Role.RadioButton) { selectedId = place.id }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Column(Modifier.weight(1f)) {
                                                Text(place.name, style = MaterialTheme.typography.titleMedium)
                                                val queue = place.queue?.let { "Черга $it" } ?: "Чергу не вибрано"
                                                Text("$region · $queue", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            RadioButton(checked, onClick = null)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = {
                                val place = selected ?: return@Button
                                prefs.edit().putString("widgetPlace:$id", place.id).apply()
                                updateWidgets(this@WidgetSetup)
                                syncBackground(this@WidgetSetup, refresh = true)
                                setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                                finish()
                            }, enabled = selected != null, modifier = Modifier.fillMaxWidth()) { Text("Зберегти") }
                            TextButton(onClick = { finish() }, modifier = Modifier.fillMaxWidth()) { Text("Скасувати") }
                        }
                    }
                }
            }
        }
    }
}
