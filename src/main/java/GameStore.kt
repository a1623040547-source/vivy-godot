package app.vivy.godot

import android.content.Context
import android.content.Intent

internal class GameStore(private val host: Context) {
    private val prefs = host.getSharedPreferences("games",Context.MODE_PRIVATE)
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
