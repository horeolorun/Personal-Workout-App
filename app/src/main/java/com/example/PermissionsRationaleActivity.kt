package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.AtmosphericBackground
import com.example.ui.components.FrostedGlassCard
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.SoftSlate
import com.example.ui.theme.Stride200Theme

class PermissionsRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Stride200Theme {
                AtmosphericBackground(hourOfDay = 19, isRestDay = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Health Connect Privacy",
                            style = MaterialTheme.typography.displayMedium,
                            color = FrostWhite
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FrostedGlassCard(cornerRadius = 24.dp, emphasized = true) {
                            Text(
                                text = "Read-Only Local Sync",
                                style = MaterialTheme.typography.titleMedium,
                                color = AmberGlow
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "• Steps & Active Calories: Displayed on Today's strip.\n" +
                                    "• Total Calories & Heart Rate: Tracked on rest & workout days.\n" +
                                    "• On-Device Only: Never uploaded or shared externally.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = SoftSlate
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { finish() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGlow,
                                contentColor = Color(0xFF1A1000)
                            )
                        ) {
                            Text(
                                text = "Done",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
