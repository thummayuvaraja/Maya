package com.maya.companion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.maya.companion.ui.theme.MayaColors

private data class FlowchartLayer(
    val number: String,
    val title: String,
    val simpleNote: String
)

private val osiLayers = listOf(
    FlowchartLayer("7", "Application", "Apps you actually touch — Chrome, WhatsApp, YouTube."),
    FlowchartLayer("6", "Presentation", "Translates & encrypts data (HTTPS, video, images)."),
    FlowchartLayer("5", "Session", "Starts, keeps open, and closes the conversation."),
    FlowchartLayer("4", "Transport", "Splits messages into pieces & checks nothing is lost (TCP/UDP)."),
    FlowchartLayer("3", "Network", "Finds the best path using IP addresses (Routers)."),
    FlowchartLayer("2", "Data Link", "Local delivery using MAC addresses (Wi-Fi / Switches)."),
    FlowchartLayer("1", "Physical", "Raw 0s and 1s traveling as radio waves or cables.")
)

@Composable
fun TeacherBoardScreen(
    assistantName: String,
    onAskDoubt: (String) -> Unit
) {
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Teacher Board",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Visual flowcharts & line-by-line notes (live AI lessons connect in v1.1)",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Sample Lesson Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MayaColors.GlassCard)
                .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Column {
                Text(
                    text = "Sample Flowchart: OSI Model (7 Layers)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MayaColors.PrimaryCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Think of sending a WhatsApp message like mailing a letter through 7 stations:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(14.dp))

                osiLayers.forEachIndexed { index, layer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MayaColors.GlassSurface)
                            .border(1.dp, MayaColors.GlassBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MayaColors.PrimaryViolet.copy(alpha = 0.35f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "L${layer.number}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MayaColors.PrimaryCyan
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = layer.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = layer.simpleNote,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (index < osiLayers.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↓",
                                color = MayaColors.PrimaryCyan,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MayaColors.PrimaryCyan)
                        .clickable { onAskDoubt("Explain Layer 4 TCP vs UDP with a simple example!") }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ask $assistantName a Doubt in Chat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MayaColors.Background
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(96.dp))
    }
}
