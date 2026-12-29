package app.vivy.godot

import java.io.OutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

internal const val demoName = "Orbit"
internal fun godotLibrariesPresent(dir:String) = listOf("libgodot_android.so","libc++_shared.so").all {
    File(dir,it).isFile
}
internal val orbitScript = """extends Node2D

var center := Vector2.ZERO
var phase := 0.0

func _ready():
    center = get_viewport_rect().size / 2

func _input(event):
    if event is InputEventScreenTouch or event is InputEventScreenDrag:
        center = event.position

func _process(delta):
    phase += delta
    queue_redraw()

func _draw():
    var size = get_viewport_rect().size
    var radius = min(size.x, size.y) * 0.12
    draw_rect(Rect2(Vector2.ZERO, size), Color("101930"))
    draw_circle(center, radius * 0.48, Color("ffbd5b"))
    for i in range(1, 4):
        draw_arc(center, radius * i, 0, TAU, 128, Color("456180"), 3.0, true)
        var point = center + Vector2.RIGHT.rotated(phase * 3 / i + i) * radius * i
        draw_circle(point, radius * 0.15, Color("62e4cb"))
"""

internal fun validName(name:String) =
    name.matches(Regex("[\\p{L}\\p{N}_-][\\p{L}\\p{N}_ -]{0,39}")) && name == name.trim()

internal fun validGame(name:String, script:String) =
    validName(name) && script.isNotBlank() && script.length <= 32000 && '\u0000' !in script

internal fun packGame(out: OutputStream, name:String, script:String) {
    require(validGame(name,script))
    ZipOutputStream(out).use { zip ->
        fun entry(path:String, text:String) {
            zip.putNextEntry(ZipEntry(path))
            zip.write(text.toByteArray())
            zip.closeEntry()
        }
        entry("project.godot", """config_version=5
[application]
config/name="$name"
run/main_scene="res://Main.tscn"
[rendering]
renderer/rendering_method="gl_compatibility"
renderer/rendering_method.mobile="gl_compatibility"
""")
        entry("Main.tscn", """[gd_scene load_steps=2 format=3]

[ext_resource type="Script" path="res://Main.gd" id="1"]

[node name="Main" type="Node2D"]
script = ExtResource("1")
""")
        entry("Main.gd",script)
    }
}
