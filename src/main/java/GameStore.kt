package app.vivy.godot

import android.content.Context
import android.content.Intent
import android.util.Base64

internal class GameStore(private val host: Context) {
    private val prefs = host.getSharedPreferences("games",Context.MODE_PRIVATE)
    // Some Android XML serializers append indentation when a string ends in LF.
    // The colon cannot occur in legacy project names. Never trim old data.
    private val prefix = "utf8:"
    fun names() = (prefs.all.keys.map { it.removePrefix(prefix) } + demoName).distinct().sorted()
    fun read(name:String):String? {
        val encoded = prefs.getString(prefix+name,null)
            ?: return prefs.getString(name,if(name==demoName) orbitScript else null)
        return Base64.decode(encoded,Base64.NO_WRAP).decodeToString(throwOnInvalidSequence=true)
    }
    fun save(name:String, script:String) {
        require(validGame(name,script))
        val bytes = script.encodeToByteArray(throwOnInvalidSequence=true)
        prefs.edit().putString(prefix+name,Base64.encodeToString(bytes, Base64.NO_WRAP)).apply()
    }
    fun importCopy(name:String, script:String):Boolean = synchronized(GameStore::class.java) {
        if (!validGame(name,script) || read(name)!=null) return@synchronized false
        save(name,script)
        true
    }
    fun play(name:String,script:String) {
        require(validGame(name,script))
        host.startActivity(Intent(host,GamePreviewActivity::class.java)
            .putExtra("name",name).putExtra("script",script))
    }
}
