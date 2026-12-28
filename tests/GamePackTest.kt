package app.vivy.android

import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

internal fun verifyGamePack():Boolean {
    val out=ByteArrayOutputStream()
    packGame(out,"轨道 1",orbitScript)
    val files=mutableMapOf<String,String>()
    ZipInputStream(out.toByteArray().inputStream()).use { zip ->
        while(true) {
            val entry=zip.nextEntry ?: break
            files[entry.name]=zip.readBytes().decodeToString()
        }
    }
    return files.size==3 && files["Main.gd"]==orbitScript &&
        files.getValue("Main.tscn").contains("res://Main.gd") &&
        files.getValue("project.godot").contains("res://Main.tscn") &&
        !validGame("../escape",orbitScript) && !validGame("test"," ") &&
        !validGame("test","x".repeat(32001))
}
