package app.vivy.godot

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID

private const val HOST = "app.vivy.android.dev"
private const val PIN = "b3e4551bee3a815fee6ccde8167b6058df6d8c27d78d7604ea32de6cede1ee9c"
private fun sha(bytes:ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
    .joinToString("") { "%02x".format(it) }

private data class Request(val id:String, val op:String, val project:String,
                           val text:String?, val expected:String?) {
    companion object {
        fun parse(intent:Intent):Request {
            val id=requireNotNull(intent.getStringExtra("requestId"))
            require(id.length==36 && UUID.fromString(id).toString()==id)
            val op=requireNotNull(intent.getStringExtra("op"))
            require(op in setOf("status","read","save","play"))
            val project=intent.getStringExtra("project").orEmpty()
            if(op=="status") require(project.isEmpty()) else require(validName(project))
            val text=intent.getStringExtra("text")
            val expected=intent.getStringExtra("expectedSha256")
            if(op=="save") {
                require(text!=null && validGame(project,text))
                text.encodeToByteArray(throwOnInvalidSequence=true)
                require(expected!=null && (expected.isEmpty() || expected.matches(Regex("[0-9a-f]{64}"))))
            } else require(!intent.hasExtra("text") && !intent.hasExtra("expectedSha256"))
            return Request(id,op,project,text,expected)
        }
    }
    fun receipt() = Intent().putExtra("requestId",id).putExtra("op",op)
}

/** Public development signing identity is an admission check, never user consent. */
class ProjectActivity:ComponentActivity() {
    private var consumed=false
    private fun trusted() = runCatching {
        if(callingActivity?.packageName!=HOST || intent.action!="app.vivy.action.PROJECT_V1") return false
        val info=packageManager.getPackageInfo(HOST,PackageManager.GET_SIGNING_CERTIFICATES)
        sha(requireNotNull(info.signingInfo).apkContentsSigners.single().toByteArray())==PIN
    }.getOrDefault(false)

    override fun dispatchTouchEvent(ev:MotionEvent):Boolean {
        if(ev.flags and (MotionEvent.FLAG_WINDOW_IS_OBSCURED or MotionEvent.FLAG_WINDOW_IS_PARTIALLY_OBSCURED)!=0)
            return true
        return super.dispatchTouchEvent(ev)
    }

    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        if(!trusted()) { finish(); return }
        val request=runCatching { Request.parse(intent) }.getOrNull()
        if(request==null) { finish(); return }
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val p=request.project
        fun t(en:String,zh:String)=if(Locale.getDefault().language=="zh") zh else en
        val (title,detail,action)=when(request.op) {
            "status" -> Triple(t("Share project names?","共享工程名称？"),
                t("Vivy will receive the names of all your local projects.","Vivy 将收到本机全部工程的名称。"),t("Share","共享"))
            "read" -> Triple(t("Share Main.gd?","共享 Main.gd？"),
                t("Vivy will receive this project's entire script. Your configured model may see it.",
                    "Vivy 将收到此工程的完整脚本。你使用的模型可能会看到这些代码。"),t("Share script","共享脚本"))
            "save" -> Triple(if(request.expected=="") t("Create project?","创建工程？") else t("Replace Main.gd?","替换 Main.gd？"),
                t("Review the full script from Vivy. Saving does not run it.",
                    "请核对来自 Vivy 的完整脚本。保存后不会自动运行。"),t("Save","保存"))
            else -> Triple(t("Run trusted code?","运行可信代码？"),
                t("Vivy requests a native preview. This code can access all your Studio projects.",
                    "Vivy 请求启动原生预览。脚本可以访问此应用中的所有工程。"),t("Run","运行"))
        }
        setContent {
            MaterialTheme(colorScheme=darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.safeDrawingPadding().padding(22.dp),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                        Text("Godot Studio   /   Vivy",style=MaterialTheme.typography.labelLarge)
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                            Text(title,style=MaterialTheme.typography.headlineMedium)
                            if(p.isNotEmpty()) Text(p,style=MaterialTheme.typography.titleLarge)
                            Text(detail)
                            request.text?.let { Text(it,fontFamily=FontFamily.Monospace,style=MaterialTheme.typography.bodySmall) }
                        }
                        Row(Modifier.align(Alignment.End),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick={finish()}) { Text(t("Cancel","取消")) }
                            Button(onClick={approve(request)}) { Text(action) }
                        }
                    }
                }
            }
        }
    }

    private fun approve(request:Request) {
        if(consumed || isFinishing || !hasWindowFocus() || !trusted())return
        consumed=true
        val result=runCatching { execute(request) }.getOrElse { request.receipt().putExtra("error","unavailable") }
        setResult(RESULT_OK,result)
        finish()
    }

    // All editor writes and the compare-and-save step run on the same main looper.
    private fun execute(r:Request):Intent {
        fun fail(code:String)=r.receipt().putExtra("error",code)
        val store=GameStore(this)
        if(r.op=="status") {
            val projects=store.names()
            if(projects.size>256) return fail("too_large")
            if(!projects.all(::validName)) return fail("invalid")
            return r.receipt().putStringArrayListExtra("projects",ArrayList(projects))
        }
        val current=store.read(r.project)
        val ok=r.receipt().putExtra("project",r.project)
        if(r.op=="save") {
            val digest=current?.let { sha(it.encodeToByteArray(throwOnInvalidSequence=true)) }.orEmpty()
            if(digest!=r.expected)return fail("changed")
            store.save(r.project,requireNotNull(r.text))
            return ok
        }
        if(current==null)return fail("not_found")
        if(!validGame(r.project,current))return fail("invalid")
        if(r.op=="read")return ok.putExtra("text",current)
        check(r.op=="play")
        store.play(r.project,current)
        return ok.putExtra("launchRequested",true)
    }
}
