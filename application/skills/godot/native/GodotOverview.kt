package app.vivy.android

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun GodotOverview(zh:Boolean,art:String?,projects:List<String>,select:(String)->Unit) {
    fun t(en:String,cn:String)=if(zh) cn else en
    val muted=MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        LevelArt(art)
        Text(t("Build a 2D game","创作你的 2D 游戏"),Modifier.padding(top=10.dp).semantics { heading() },
            fontWeight=FontWeight.Bold,fontSize=24.sp,lineHeight=32.sp)
        Text(t("Write GDScript with Vivy and play your project on this device with Godot 4.4.1.",
            "和 Vivy 一起写 GDScript，用 Godot 4.4.1 在本机试玩。"),color=muted,fontSize=16.sp,lineHeight=24.sp)
    }
    Button({select("")},Modifier.fillMaxWidth().heightIn(min=50.dp),
        colors=ButtonDefaults.buttonColors(containerColor=Color(0xff17639a),contentColor=Color.White)) {
        Icon(Icons.Default.Add,null,Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(t("New project","新建工程"),fontSize=16.sp)
    }
    Column(Modifier.fillMaxWidth().padding(top=6.dp)) {
        Text(t("On this device","本机工程"),Modifier.semantics { heading() }.padding(bottom=10.dp),
            fontSize=18.sp,fontWeight=FontWeight.SemiBold)
        for(name in projects) {
            HorizontalDivider(color=muted.copy(alpha=.16f))
            Row(Modifier.fillMaxWidth().clickable(role=Role.Button) {select(name)}.padding(vertical=14.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                Canvas(Modifier.size(42.dp)) {
                    val r=size.width
                    drawRoundRect(Color(0xff152940),cornerRadius=androidx.compose.ui.geometry.CornerRadius(r*.18f))
                    if(name==demoName) {
                        for(i in 1..2) drawCircle(Color(0xff7294aa),r*.18f*i,style=androidx.compose.ui.graphics.drawscope.Stroke(r*.023f))
                        drawCircle(Color(0xffffbd5b),r*.094f)
                        drawCircle(Color(0xff62e4cb),r*.062f,Offset(r*.75f,r*.24f))
                        drawCircle(Color.White,r*.045f,Offset(r*.32f,r*.5f))
                    } else {
                        val points=listOf(Offset(.29f*r,.32f*r),Offset(.68f*r,.49f*r),Offset(.37f*r,.72f*r))
                        points.zipWithNext { a,b -> drawLine(Color.White,a,b,r*.04f) }
                        points.forEach { drawCircle(Color(0xff62e4cb),r*.08f,it) }
                    }
                }
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)) {
                    Text(name,fontSize=17.sp,lineHeight=23.sp,fontWeight=FontWeight.Medium)
                    Text(if(name==demoName) t("Starter project · Main.gd","起始工程 · Main.gd") else "Main.gd",
                        fontSize=14.sp,lineHeight=20.sp,color=muted)
                }
                Icon(Icons.Default.KeyboardArrowRight,null,tint=muted)
            }
        }
    }
}

// One logical pixel grid keeps the platform, skyline and Studio mark aligned.
@Composable private fun LevelArt(art:String?) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(2.4f)) {
        Canvas(Modifier.fillMaxSize().clipToBounds()) {
            val u=size.width/144f
            fun block(x:Int,y:Int,w:Int,h:Int,c:Long) = drawRect(Color(c),Offset(x*u,y*u),Size(w*u+.3f,h*u+.3f))
            block(0,0,144,60,0xffbfeaff)
            block(0,28,144,32,0xffdef6fa)
            block(0,36,144,24,0xffffedca)
            fun cloud(x:Int,y:Int) {
                block(x,y,25,3,0xffffffff);block(x+5,y-3,16,4,0xffffffff);block(x+9,y-6,8,3,0xffffffff)
            }
            cloud(6,17);cloud(99,12);cloud(119,25);cloud(35,28)
            for((x,h) in listOf(0 to 9,12 to 16,32 to 8,45 to 11,83 to 9,102 to 16,124 to 10)) {
                for(i in 0..h) block(x+i,48-i,2*(h-i)+3,2,0xff83c5c9)
            }
            block(0,49,144,11,0xff83c5c9)
            fun ledge(x:Int,y:Int,w:Int) {
                block(x,y,w,60-y,0xff304969);block(x,y,w,3,0xff87df86);block(x,y+3,w,3,0xff319674)
                for(i in 1 until w-3 step 6) {
                    block(x+i,y+6,3,if(i%4==1) 3 else 1,0xff25655c)
                    block(x+i,y+11+i%5,3,2,0xff456384)
                }
            }
            ledge(0,39,26);ledge(46,41,52);ledge(118,36,26)
            for(x in listOf(7,17,51,88,127,136)) {
                val y=when {x<26 -> 39; x<98 -> 41; else -> 36}
                block(x,y-4,1,4,0xff16796d);block(x-1,y-5,3,2,0xffff7062);block(x,y-6,1,4,0xffffdb66)
            }
            for(x in listOf(31,104,113)) {
                val y=if(x==113) 19 else 23
                block(x,y,4,7,0xffdc7f27);block(x-1,y+1,6,5,0xffffba38);block(x+1,y+1,1,4,0xfffff6bc)
            }
            block(62,41,20,2,0xff47b477)
        }
        SkillIcon(art,"Godot Studio",Modifier.align(Alignment.TopCenter).offset(y=maxWidth*10/144).size(maxWidth*32/144))
    }
}
