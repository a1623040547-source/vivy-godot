package app.vivy.android

import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject

internal class GameStore(private val host: Context) {
    private val prefs = SkillUserSpace(host,"godot").data
    fun names() = (prefs.all.keys + demoName).sorted()
    fun read(name:String) = prefs.getString(name,if(name==demoName) orbitScript else null)
    fun save(name:String, script:String) {
        require(validGame(name,script))
        prefs.edit().putString(name,script).apply()
    }
    fun play(name:String,script:String) {
        require(validGame(name,script))
        host.startActivity(Intent(host,GamePreviewActivity::class.java)
            .putExtra("name",name).putExtra("script",script))
    }
}

internal class GodotModule : SkillModule, SkillPages {
    override val id = "godot"
    override val routes = setOf("overview","studio")
    @androidx.compose.runtime.Composable
    override fun Page(host:Main,route:String,zh:Boolean,open:(String)->Unit) {
        val store=androidx.compose.runtime.remember(host) { GameStore(host) }
        val projects=androidx.compose.runtime.remember(store) { androidx.compose.runtime.mutableStateOf(store.names()) }
        androidx.compose.runtime.DisposableEffect(host) {
            val observer=androidx.lifecycle.LifecycleEventObserver { _,event ->
                if(event==androidx.lifecycle.Lifecycle.Event.ON_RESUME) projects.value=store.names()
            }
            host.lifecycle.addObserver(observer)
            onDispose { host.lifecycle.removeObserver(observer) }
        }
        GodotOverview(zh,host.skills.artwork(id,"icon"),projects.value) { name ->
            host.startActivity(Intent(host,StudioActivity::class.java).putExtra("project",name))
        }
    }
    override val actions = setOf("status","read","save","play")
    override fun launchActivity(host:Main,route:String):Boolean {
        if(route!="studio") return false
        host.startActivity(Intent(host,StudioActivity::class.java))
        return true
    }
    private fun result(data:JSONObject) = JSONObject().put("ok",true).put("data",data)
    override fun status(host:Main) = result(JSONObject()
        .put("projects",JSONArray(GameStore(host).names()))
        .put("nativeFiles",godotLibrariesPresent(host.applicationInfo.nativeLibraryDir)))
    override fun execute(guide:SkillGuide,request:JSONObject) {
        val store=GameStore(guide.host)
        val action=request.optString("action")
        if(action=="status") return guide.finish(status(guide.host))
        val name=request.optString("name")
        val previous=store.read(name)
        val source=if(action=="save") request.optString("script") else previous ?: return guide.fail("not_found")
        if(!validGame(name,source)) return guide.fail("invalid")
        val data=JSONObject().put("name",name)
        if(action=="read") return guide.finish(result(data.put("script",source)))
        if(action!="save" && action!="play") return guide.fail("invalid")
        val play=action=="play"
        guide.ask("Godot Studio · $name",if(play) guide.t("Run trusted code with Vivy permissions?","以 Vivy 权限运行可信脚本？")
            else guide.t("Save and replace Main.gd?","保存并替换 Main.gd？"),
            if(play) guide.t("Run","运行") else guide.t("Save","保存")) {
            if(store.read(name)!=previous) return@ask guide.fail("changed")
            try {
                if(play) store.play(name,source) else store.save(name,source)
                guide.finish(result(data.put(if(play) "launchRequested" else "saved",true)))
            } catch(_:RuntimeException) { guide.fail("unavailable") }
        }
    }
}
