package app.vivy.android

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.os.Bundle
import android.os.Process
import java.io.File
import org.godotengine.godot.Godot
import org.godotengine.godot.GodotHost

class GamePreviewActivity : Activity(), GodotHost {
    private lateinit var engine:Godot
    private val archive by lazy { File(cacheDir,"godot-preview-${Process.myPid()}.zip") }
    private var ready=false
    override fun getActivity() = this
    override fun getGodot() = engine
    override fun getCommandLine() = mutableListOf("--main-pack",archive.absolutePath,
        "--rendering-method","gl_compatibility","--rendering-driver","opengl3")

    override fun onCreate(state:Bundle?) {
        super.onCreate(state)
        try {
            archive.outputStream().use { packGame(it,intent.getStringExtra("name").orEmpty(),
                intent.getStringExtra("script").orEmpty()) }
            engine=Godot(this)
            engine.onCreate(this)
            check(engine.onInitNativeLayer(this)) { "Godot initialization failed" }
            setContentView(checkNotNull(engine.onInitRenderView(this)))
            ready=true
        } catch(e:Exception) { errorDialog(e) }
          catch(e:LinkageError) { errorDialog(e) }
    }
    private fun errorDialog(e:Throwable) {
        AlertDialog.Builder(this).setTitle("Godot 4.4.1").setMessage(e.message ?: e.javaClass.simpleName)
            .setPositiveButton(android.R.string.ok,null).setOnDismissListener { finish() }.show()
    }
    override fun onStart() { super.onStart(); if(ready) engine.onStart(this) }
    override fun onResume() { super.onResume(); if(ready) engine.onResume(this) }
    override fun onPause() { if(ready) engine.onPause(this); super.onPause() }
    override fun onStop() { if(ready) engine.onStop(this); super.onStop() }
    override fun onConfigurationChanged(config:Configuration) {
        super.onConfigurationChanged(config)
        if(ready) engine.onConfigurationChanged(config)
    }
    override fun onGodotForceQuit(instance:Godot) { runOnUiThread { finish() } }
    override fun onGodotRestartRequested(instance:Godot) { runOnUiThread { finish() } }
    override fun onDestroy() {
        archive.delete()
        if(ready) engine.onDestroy(this)
        super.onDestroy()
        // Native engine state cannot be reinitialized in the same process.
        if(android.app.Application.getProcessName()=="$packageName:godot") Process.killProcess(Process.myPid())
    }
}
