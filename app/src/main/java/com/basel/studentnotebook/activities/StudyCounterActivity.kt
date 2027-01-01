package com.basel.studentnotebook.activities

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.basel.studentnotebook.R

class StudyCounterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPreferences = getSharedPreferences("user", Context.MODE_PRIVATE)
        val name: String? = sharedPreferences.getString("username", null)

        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                StudyCounterScreen(
                    name = name ?: stringResource(R.string.student),
                    firstCount = sharedPreferences.getInt("sessions", 0),
                    onCountChange = { sharedPreferences.edit().putInt("sessions", it).apply() },
                    onBack = { finish() }
                )
            }
        }
    }
}

@Composable
fun StudyCounterScreen(name: String, firstCount: Int, onCountChange: (Int) -> Unit, onBack: () -> Unit) {
    var count by remember { mutableStateOf(firstCount) }
    val primary = colorResource(R.color.primary)
    val textColor = colorResource(R.color.text_primary)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.background))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.study_counter), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = primary)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.study_counter_hint, name), fontSize = 16.sp, color = textColor)
        Spacer(Modifier.height(32.dp))
        Text("$count", fontSize = 88.sp, fontWeight = FontWeight.Bold, color = primary)
        Text(stringResource(R.string.sessions), fontSize = 16.sp, color = textColor)
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                count++
                onCountChange(count)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primary)
        ) {
            Text(stringResource(R.string.add_session), fontSize = 16.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    count = 0
                    onCountChange(count)
                },
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text(stringResource(R.string.reset), color = primary)
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(50.dp)) {
                Text(stringResource(R.string.back), color = primary)
            }
        }
    }
}
