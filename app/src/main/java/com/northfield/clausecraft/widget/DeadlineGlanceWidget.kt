package com.northfield.clausecraft.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.clausecraft.MainActivity
import com.northfield.clausecraft.R
import com.northfield.clausecraft.data.local.ClauseCraftDatabase
import com.northfield.clausecraft.data.local.ContractWithFindings

class DeadlineGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val contracts: List<ContractWithFindings> = runCatching {
            ClauseCraftDatabase.getInstance(context).contractDao().getAllContractsOnce()
        }.getOrDefault(emptyList())

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.surface)
                        .padding(14.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = context.getString(R.string.widget_title),
                        style = TextStyle(
                            color = GlanceTheme.colors.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    if (contracts.isEmpty()) {
                        Text(
                            text = context.getString(R.string.widget_empty),
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp,
                            ),
                        )
                    } else {
                        contracts.take(2).forEach { row ->
                            val item = row.contract
                            Row(
                                modifier = GlanceModifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = GlanceModifier.defaultWeight()) {
                                    Text(
                                        text = item.title,
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSurface,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        maxLines = 1,
                                    )
                                        val netText = context.getString(
                                            R.string.widget_net_days,
                                            item.paymentDueDays,
                                        )
                                        val killText = context.getString(
                                            R.string.widget_kill_fee,
                                            item.killFeePercent,
                                        )
                                        Text(
                                            text = "$netText · $killText",
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSurfaceVariant,
                                            fontSize = 11.sp,
                                        ),
                                        maxLines = 1,
                                    )
                                }
                                Text(
                                    text = context.getString(R.string.widget_score_badge, item.dealSafetyScore),
                                    style = TextStyle(
                                        color = GlanceTheme.colors.secondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
