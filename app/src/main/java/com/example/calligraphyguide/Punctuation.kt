package com.sidineyr.callguide

import kotlin.math.hypot

/** Original, ordered pen paths matching the authored letters' baseline and slant. */
object Punctuation {
    private fun line(x1:Float,y1:Float,x2:Float,y2:Float) = (0..32).map {
        val t=it/32f; floatArrayOf(x1+(x2-x1)*t,y1+(y2-y1)*t)
    }
    private fun curve(x0:Float,y0:Float,x1:Float,y1:Float,x2:Float,y2:Float,x3:Float,y3:Float) = (0..48).map {
        val t=it/48f; val s=1f-t
        floatArrayOf(s*s*s*x0+3*s*s*t*x1+3*s*t*t*x2+t*t*t*x3,
            s*s*s*y0+3*s*s*t*y1+3*s*t*t*y2+t*t*t*y3)
    }
    private fun stroke(points:List<FloatArray>):List<FloatArray> {
        var distance=0f
        var previous:FloatArray?=null
        return points.mapIndexed { index,p ->
            val before=points[(index-1).coerceAtLeast(0)]
            val after=points[(index+1).coerceAtMost(points.lastIndex)]
            val dx=after[0]-before[0]; val dy=after[1]-before[1]
            val length=hypot(dx,dy).coerceAtLeast(.001f)
            val nx=-dy/length*9f; val ny=dx/length*9f
            val center=floatArrayOf(p[0]-.67f*p[1],p[1])
            previous?.let { distance+=hypot(center[0]-it[0],center[1]-it[1]) }
            previous=center
            floatArrayOf(center[0],center[1],p[0]+nx-.67f*(p[1]+ny),p[1]+ny,
                p[0]-nx-.67f*(p[1]-ny),p[1]-ny,18f,distance)
        }
    }
    val glyphs = mapOf(
        "!" to PenGlyph(260f,listOf(stroke(line(100f,-650f,90f,-120f)),stroke(line(88f,-22f,89f,-32f)))),
        "?" to PenGlyph(360f,listOf(stroke(
            curve(50f,-540f,30f,-720f,250f,-760f,260f,-590f)+
                curve(260f,-590f,260f,-440f,110f,-390f,115f,-190f).drop(1)),
            stroke(line(115f,-22f,116f,-32f))))
    )
}
