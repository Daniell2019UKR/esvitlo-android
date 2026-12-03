package ua.pp.yesvitlo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal enum class SettingsPage(val label: String, val summary: String, val icon: Int) {
    LOCATIONS("Локації", "Мої локації, нагадування та синхронізація", R.drawable.ic_settings_location),
    NOTIFICATIONS("Сповіщення", "Типи сповіщень і звук", R.drawable.ic_settings_notification),
    ABOUT("Про застосунок", "Тема, версія та посилання", R.drawable.ic_settings_info)
}

internal val notificationSections = listOf(
    "Графік і попередження" to listOf(NotificationType.SCHEDULE, NotificationType.PUBLICATION,
        NotificationType.UNPLANNED, NotificationType.EMERGENCY, NotificationType.CLEARANCE),
    "Нагадування" to listOf(NotificationType.REMINDER, NotificationType.RESTORATION),
    "Застосунок" to listOf(NotificationType.APP_UPDATE)
)

@Composable
internal fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(20.dp)
    ) { Column(content = content) }
}

@Composable
internal fun SettingsRow(
    title: String, summary: String? = null, icon: Int? = null, trailing: Int? = null,
    enabled: Boolean = true, edit: (() -> Unit)? = null, onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        headlineContent = { Text(title) },
        modifier = Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        supportingContent = summary?.let { { Text(it) } },
        leadingContent = icon?.let { { Icon(painterResource(it), null, tint = colors.primary) } },
        trailingContent = trailing?.let { drawable ->
            {
                if (edit == null) Icon(painterResource(drawable), null)
                else IconButton(onClick = edit) { Icon(painterResource(drawable), "Редагувати $title") }
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = colors.surfaceContainer,
            headlineColor = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
        )
    )
}
