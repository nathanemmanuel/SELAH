package com.selah.prayer.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class SelahWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { WidgetContent(context) }
    }

    @Composable
    private fun WidgetContent(context: Context) {
        val prefs = context.getSharedPreferences("selah", Context.MODE_PRIVATE)
        val interval = prefs.getInt("interval", 5)
        Column(
            modifier = GlanceModifier.fillMaxSize().background(ColorProvider(Color(0xFF17251C))).cornerRadius(24.dp).padding(16.dp),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically
        ) {
            Text("SELAH", style = TextStyle(color = ColorProvider(Color(0xFFCFAE72)), fontSize = 11.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.padding(top = 6.dp))
            Text("Next prayer", style = TextStyle(color = ColorProvider(Color(0xFFE8EEE8)), fontSize = 13.sp))
            Text("${interval}:00", style = TextStyle(color = ColorProvider(Color.White), fontSize = 34.sp, fontWeight = FontWeight.Medium))
        }
    }
}

class SelahWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SelahWidget()
}
