package app.vivy.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONObject

@Composable internal fun godotOverviewTest(data:JSONObject) {
    val svg=remember { data.getString("icon").also { check(SkillSvg.valid(it,true)) } }
    var selected by remember { mutableStateOf<String?>(null) }
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal=22.dp,vertical=12.dp),
                verticalArrangement=Arrangement.spacedBy(16.dp)) {
                if(selected==null) GodotOverview(data.optBoolean("zh"),svg,listOf(demoName,"Sky Garden")) { selected=it }
                else Text(if(selected=="") "Create" else "Edit $selected")
            }
        }
    }
}
