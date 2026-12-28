package app.vivy.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

class StudioActivity: ComponentActivity() {
    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        val store=GameStore(this)
        setContent { Studio(store::names,store::read,store::save,store::play,::finish,intent.getStringExtra("project")) }
    }
}

@Composable
internal fun Studio(names:()->List<String>,read:(String)->String?,save:(String,String)->Unit,
                    play:(String,String)->Unit,exit:()->Unit,initial:String?) {
    fun t(en:String,zh:String)=if(Locale.getDefault().language=="zh") zh else en
    var name by rememberSaveable { mutableStateOf(initial?.takeIf { it in names() } ?: demoName) }
    var saved by rememberSaveable { mutableStateOf(read(name).orEmpty()) }
    var text by rememberSaveable { mutableStateOf(saved) }
    var menu by remember { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf(if(initial=="") "new" else "") }
    var next by rememberSaveable { mutableStateOf("") }
    val dirty=text!=saved
    fun open(target:String) {
        if(target.isEmpty()) { exit(); return }
        name=target; saved=read(name).orEmpty(); text=saved
    }
    fun switch(target:String) {
        if(dirty) { next=target; dialog="discard" } else open(target)
    }
    BackHandler { switch("") }
    val accent=Color(0xff6ae2bc)
    MaterialTheme(colorScheme=darkColorScheme(primary=accent)) {
        Column(Modifier.fillMaxSize().background(Color(0xff14191f)).safeDrawingPadding().imePadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    TextButton({menu=true}) {
                        Text(name,maxLines=1,modifier=Modifier.weight(1f,false))
                        Icon(Icons.Default.ArrowDropDown,t("Projects","工程"))
                    }
                    DropdownMenu(menu,{menu=false}) {
                        names().forEach { item -> DropdownMenuItem({Text(item)}, {menu=false; switch(item)}) }
                        DropdownMenuItem({Text(t("Engine license","引擎许可"))},{menu=false;dialog="license"})
                    }
                }
                IconButton({next="";dialog="new"}) { Icon(Icons.Default.Add,t("New project","新建工程"),tint=Color.White) }
                TextButton({if(read(name)!=saved) dialog="conflict" else {save(name,text); saved=text}},
                    enabled=dirty && validGame(name,text)) { Text(t("Save","保存")) }
                FilledIconButton({dialog="play"},enabled=validGame(name,text)) { Icon(Icons.Default.PlayArrow,t("Run","运行")) }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xff222b35)).padding(14.dp)) {
                Text(if(dirty) "Main.gd  •" else "Main.gd",color=Color.White,modifier=Modifier.weight(1f))
                Text("Godot 4.4.1",color=Color(0xffa5bad0))
            }
            BasicTextField(text,{if(it.length<=32000) text=it},Modifier.fillMaxWidth().weight(1f).padding(14.dp),
                textStyle=TextStyle(color=Color(0xffdeebf6),fontFamily=FontFamily.Monospace,fontSize=14.sp,lineHeight=21.sp),
                cursorBrush=SolidColor(accent))
        }
        if(dialog!="") {
            val create=dialog=="new"
            val title=when(dialog) {
                "new" -> t("New project","新建工程")
                "discard" -> t("Discard unsaved changes?","放弃未保存的修改？")
                "play" -> t("Run trusted code with Vivy permissions?","以 Vivy 权限运行可信代码？")
                "conflict" -> t("Project changed. Overwrite?","工程已变更，确认覆盖？")
                else -> "Godot Engine · MIT"
            }
            AlertDialog(onDismissRequest={dialog=""},title={Text(title)},text={
                if(create) OutlinedTextField(next,{next=it},singleLine=true,label={Text(t("Project name","工程名称"))})
                if(dialog=="license") Text(engineLicense,Modifier.verticalScroll(rememberScrollState()),fontSize=11.sp,lineHeight=14.sp)
            },confirmButton={TextButton({
                val action=dialog;dialog=""
                when(action) {
                    "new" -> {save(next,orbitScript);switch(next)}
                    "discard" -> open(next)
                    "play" -> play(name,text)
                    "conflict" -> {save(name,text);saved=text}
                }
            },enabled=!create || (validGame(next,orbitScript) && read(next)==null)) {Text(t("OK","确定"))}},
                dismissButton={TextButton({dialog=""}) {Text(t("Cancel","取消"))}})
        }
    }
}

private const val engineLicense="""Copyright (c) 2014-present Godot Engine contributors (see AUTHORS.md).
Copyright (c) 2007-2014 Juan Linietsky, Ariel Manzur.

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."""
