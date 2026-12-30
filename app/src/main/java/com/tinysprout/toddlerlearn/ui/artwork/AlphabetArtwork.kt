package com.tinysprout.toddlerlearn.ui.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

private val ALPHABET_SPECIFIC_IDS = setOf(
    "grapes", "hat", "igloo", "juice", "kite", "leaf", "nest", "octopus",
    "queen", "rainbow", "umbrella", "van", "watermelon", "xray", "yoyo", "zebra",
)

@Composable
fun AlphabetIllustration(id: String, modifier: Modifier = Modifier) {
    if (id !in ALPHABET_SPECIFIC_IDS) {
        WordIllustration(id = id, modifier = modifier)
        return
    }
    Canvas(modifier = modifier) {
        withViewBox(120f, 120f) {
            when (id) {
                "grapes" -> drawGrapes()
                "hat" -> drawHat()
                "igloo" -> drawIgloo()
                "juice" -> drawJuice()
                "kite" -> drawKite()
                "leaf" -> drawLeaf()
                "nest" -> drawNest()
                "octopus" -> drawOctopus()
                "queen" -> drawQueen()
                "rainbow" -> drawRainbow()
                "umbrella" -> drawUmbrella()
                "van" -> drawVan()
                "watermelon" -> drawWatermelon()
                "xray" -> drawXray()
                "yoyo" -> drawYoyo()
                "zebra" -> drawZebra()
            }
        }
    }
}

private fun DrawScope.drawGrapes() {
    val stem = Path().apply { moveTo(60f, 32f); cubicTo(60f, 22f, 70f, 18f, 76f, 18f) }
    drawPath(stem, Color(0xFF6B4E37), style = Stroke(5f, cap = StrokeCap.Round))
    rotate(-24f, pivot = Offset(48f, 24f)) {
        drawOval(Color(0xFF6B9E78), Offset(35f, 17f), Size(26f, 14f))
    }
    listOf(
        Triple(44f, 44f, 0xFF8B6DA8),
        Triple(60f, 44f, 0xFF7B5D99),
        Triple(76f, 44f, 0xFF8B6DA8),
        Triple(51f, 60f, 0xFF7B5D99),
        Triple(69f, 60f, 0xFF8B6DA8),
        Triple(60f, 76f, 0xFF7B5D99),
    ).forEach { (cx, cy, col) -> drawCircle(Color(col), 12f, Offset(cx, cy)) }
    drawCircle(Color(0xFF8B6DA8), 10.5f, Offset(60f, 91f))
    listOf(40f to 40f, 72f to 40f).forEach { (cx, cy) -> drawCircle(Color(0xFFB9A2CF), 3f, Offset(cx, cy)) }
    listOf(47f to 56f, 65f to 56f).forEach { (cx, cy) -> drawCircle(Color(0xFFB9A2CF), 2.6f, Offset(cx, cy)) }
}

private fun DrawScope.drawHat() {
    drawOval(Color(0xFFD9A05B), Offset(14f, 63f), Size(92f, 30f))
    val dome = Path().apply {
        moveTo(30f, 76f)
        cubicTo(30f, 42f, 42f, 32f, 60f, 32f)
        cubicTo(78f, 32f, 90f, 42f, 90f, 76f)
        close()
    }
    drawPath(dome, Color(0xFFE6B87A))
    val band = Path().apply {
        moveTo(31f, 64f)
        cubicTo(44f, 70f, 76f, 70f, 89f, 64f)
        lineTo(90f, 74f)
        cubicTo(76f, 80f, 44f, 80f, 30f, 74f)
        close()
    }
    drawPath(band, Color(0xFFB64F3E))
    drawCircle(Color(0xFFFAF3DC), 6f, Offset(60f, 30f))
}

private fun DrawScope.drawIgloo() {
    drawOval(Color(0xFFDCE8EE), Offset(12f, 74f), Size(96f, 24f))
    val dome = Path().apply {
        moveTo(20f, 86f)
        arcTo(Rect(20f, 44f, 100f, 128f), 180f, 180f, false)
        close()
    }
    drawPath(dome, Color(0xFFF7FBFC))
    drawPath(dome, Color(0xFFB7CEDB), style = Stroke(3f))
    drawLine(Color(0xFFCFE0E9), Offset(25f, 68f), Offset(95f, 68f), 2.5f)
    drawLine(Color(0xFFCFE0E9), Offset(36f, 53f), Offset(84f, 53f), 2.5f)
    drawLine(Color(0xFFCFE0E9), Offset(60f, 44f), Offset(60f, 68f), 2.5f)
    val outerDoor = Path().apply {
        moveTo(46f, 86f)
        arcTo(Rect(46f, 68f, 74f, 104f), 180f, 180f, false)
        close()
    }
    val innerDoor = Path().apply {
        moveTo(50f, 86f)
        arcTo(Rect(50f, 72f, 70f, 100f), 180f, 180f, false)
        close()
    }
    drawPath(outerDoor, Color(0xFF7FA4B8))
    drawPath(innerDoor, Color(0xFF46687A))
}

private fun DrawScope.drawJuice() {
    val straw = Path().apply { moveTo(68f, 42f); lineTo(80f, 20f); lineTo(92f, 22f) }
    drawPath(straw, Color(0xFFD97254), style = Stroke(5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val glass = Path().apply {
        moveTo(36f, 42f); lineTo(84f, 42f); lineTo(78f, 96f)
        cubicTo(77f, 100f, 74f, 102f, 70f, 102f)
        lineTo(50f, 102f)
        cubicTo(46f, 102f, 43f, 100f, 42f, 96f)
        close()
    }
    drawPath(glass, Color(0xFFEAF2F6))
    drawPath(glass, Color(0xFFC0D3DC), style = Stroke(3f))
    val liquid = Path().apply {
        moveTo(40f, 56f); lineTo(80f, 56f); lineTo(76f, 94f)
        cubicTo(75.5f, 97f, 73f, 99f, 70f, 99f)
        lineTo(50f, 99f)
        cubicTo(47f, 99f, 44.5f, 97f, 44f, 94f)
        close()
    }
    drawPath(liquid, Color(0xFFE8923A))
    drawCircle(Color(0xFFF6C37B).copy(alpha = 0.8f), 3f, Offset(52f, 70f))
    drawCircle(Color(0xFFF6C37B).copy(alpha = 0.8f), 2.5f, Offset(67f, 80f))
    drawCircle(Color(0xFFF29F3D), 14f, Offset(44f, 40f))
    drawCircle(Color(0xFFF8CB7E), 9.5f, Offset(44f, 40f))
}

private fun DrawScope.drawKite() {
    val tail = Path().apply { moveTo(60f, 80f); cubicTo(52f, 94f, 74f, 96f, 66f, 108f) }
    drawPath(tail, Color(0xFF8A7A68), style = Stroke(3f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(60f, 16f); lineTo(90f, 48f); lineTo(60f, 82f); lineTo(30f, 48f); close() }, Color(0xFFE07A5F))
    drawPath(Path().apply { moveTo(60f, 16f); lineTo(90f, 48f); lineTo(60f, 48f); close() }, Color(0xFFF2C14E))
    drawPath(Path().apply { moveTo(30f, 48f); lineTo(60f, 48f); lineTo(60f, 82f); close() }, Color(0xFF6894A8))
    drawLine(Color(0xFFFAF7F2), Offset(60f, 16f), Offset(60f, 82f), 2.5f)
    drawLine(Color(0xFFFAF7F2), Offset(30f, 48f), Offset(90f, 48f), 2.5f)
    drawPath(Path().apply { moveTo(56f, 92f); lineTo(64f, 90f); lineTo(64f, 96f); lineTo(56f, 94f); close() }, Color(0xFF81B29A))
    drawPath(Path().apply { moveTo(64f, 100f); lineTo(72f, 98f); lineTo(72f, 104f); lineTo(64f, 102f); close() }, Color(0xFFE07A5F))
}

private fun DrawScope.drawLeaf() {
    val body = Path().apply {
        moveTo(30f, 92f)
        cubicTo(24f, 48f, 56f, 22f, 94f, 24f)
        cubicTo(96f, 64f, 70f, 94f, 30f, 92f)
        close()
    }
    drawPath(body, Color(0xFF6B9E78))
    val vein = Path().apply { moveTo(26f, 96f); cubicTo(44f, 74f, 66f, 52f, 84f, 34f) }
    drawPath(vein, Color(0xFF3F6E5B), style = Stroke(4.5f, cap = StrokeCap.Round))
    drawLine(Color(0xFF3F6E5B), Offset(52f, 68f), Offset(48f, 52f), 3f, StrokeCap.Round)
    drawLine(Color(0xFF3F6E5B), Offset(62f, 58f), Offset(76f, 62f), 3f, StrokeCap.Round)
    drawLine(Color(0xFF3F6E5B), Offset(66f, 48f), Offset(64f, 38f), 2.5f, StrokeCap.Round)
}

private fun DrawScope.drawNest() {
    rotate(-12f, pivot = Offset(48f, 54f)) { drawOval(Color(0xFF89B6CB), Offset(37f, 40f), Size(22f, 28f)) }
    rotate(10f, pivot = Offset(66f, 52f)) { drawOval(Color(0xFFA8CCE0), Offset(55f, 38f), Size(22f, 28f)) }
    drawOval(Color(0xFF78A6BD), Offset(47f, 47f), Size(22f, 26f))
    val bowl = Path().apply {
        moveTo(18f, 62f)
        cubicTo(22f, 92f, 98f, 92f, 102f, 62f)
        cubicTo(88f, 70f, 32f, 70f, 18f, 62f)
        close()
    }
    drawPath(bowl, Color(0xFF9C6B43))
    drawPath(Path().apply { moveTo(24f, 68f); cubicTo(42f, 78f, 78f, 78f, 96f, 68f) }, Color(0xFF7A4F2F), style = Stroke(4f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(30f, 78f); cubicTo(48f, 86f, 72f, 86f, 90f, 78f) }, Color(0xFFB6875B), style = Stroke(3.5f, cap = StrokeCap.Round))
    drawLine(Color(0xFF6B4426), Offset(20f, 62f), Offset(100f, 62f), 3.5f, StrokeCap.Round)
}

private fun DrawScope.drawOctopus() {
    listOf(
        Path().apply { moveTo(34f, 72f); cubicTo(24f, 80f, 20f, 94f, 28f, 98f) },
        Path().apply { moveTo(46f, 76f); cubicTo(40f, 88f, 38f, 100f, 44f, 102f) },
        Path().apply { moveTo(60f, 76f); cubicTo(60f, 88f, 60f, 100f, 60f, 102f) },
        Path().apply { moveTo(74f, 76f); cubicTo(80f, 88f, 82f, 100f, 76f, 102f) },
        Path().apply { moveTo(86f, 72f); cubicTo(96f, 80f, 100f, 94f, 92f, 98f) },
    ).forEach { arm ->
        drawPath(arm, Color(0xFFD97B66), style = Stroke(10f, cap = StrokeCap.Round))
    }
    drawCircle(Color(0xFFE38A75), 30f, Offset(60f, 52f))
    drawCircle(Color(0xFFF0AA99).copy(alpha = 0.7f), 5f, Offset(48f, 38f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(49f, 54f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(71f, 54f))
    drawCircle(Color.White, 1.4f, Offset(50.5f, 52.5f))
    drawCircle(Color.White, 1.4f, Offset(72.5f, 52.5f))
    drawPath(Path().apply { moveTo(52f, 64f); quadraticTo(60f, 71f, 68f, 64f) }, Color(0xFF7A3628), style = Stroke(3.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawQueen() {
    val crown = Path().apply {
        moveTo(22f, 86f); lineTo(26f, 42f); lineTo(46f, 60f); lineTo(60f, 32f)
        lineTo(74f, 60f); lineTo(94f, 42f); lineTo(98f, 86f); close()
    }
    drawPath(crown, Color(0xFFE8B949))
    drawPath(crown, Color(0xFFC69428), style = Stroke(2.5f, join = StrokeJoin.Round))
    drawRoundRect(Color(0xFFD9A331), Offset(22f, 80f), Size(76f, 12f), CornerRadius(6f, 6f))
    drawCircle(Color(0xFFF2CB6B), 6f, Offset(26f, 38f))
    drawCircle(Color(0xFFF2CB6B), 7f, Offset(60f, 27f))
    drawCircle(Color(0xFFF2CB6B), 6f, Offset(94f, 38f))
    drawCircle(Color(0xFFB64F3E), 6f, Offset(60f, 68f))
    drawCircle(Color(0xFF5D8FA8), 4.5f, Offset(40f, 70f))
    drawCircle(Color(0xFF5D8FA8), 4.5f, Offset(80f, 70f))
}

private fun DrawScope.drawRainbow() {
    listOf(
        42f to Color(0xFFD96857),
        32f to Color(0xFFEAB44A),
        22f to Color(0xFF6B9E78),
        12f to Color(0xFF6492AD),
    ).forEach { (r, col) ->
        drawArc(col, 180f, 180f, false, Offset(60f - r, 82f - r), Size(r * 2f, r * 2f), style = Stroke(10f, cap = StrokeCap.Round))
    }
    drawCircle(Color(0xFFFFFDF9), 12f, Offset(22f, 86f))
    drawCircle(Color(0xFFFFFDF9), 10f, Offset(34f, 88f))
    drawCircle(Color(0xFFFFFDF9), 12f, Offset(98f, 86f))
    drawCircle(Color(0xFFFFFDF9), 10f, Offset(86f, 88f))
}

private fun DrawScope.drawUmbrella() {
    val handle = Path().apply { moveTo(60f, 22f); lineTo(60f, 88f); cubicTo(60f, 98f, 46f, 98f, 46f, 88f) }
    drawPath(handle, Color(0xFF7A5638), style = Stroke(5.5f, cap = StrokeCap.Round))
    val canopy = Path().apply {
        moveTo(16f, 62f)
        arcTo(Rect(16f, 22f, 104f, 102f), 180f, 180f, false)
        quadraticTo(90f, 54f, 78f, 62f)
        quadraticTo(69f, 54f, 60f, 62f)
        quadraticTo(51f, 54f, 42f, 62f)
        quadraticTo(30f, 54f, 16f, 62f)
        close()
    }
    drawPath(canopy, Color(0xFF5D8FA8))
    val center = Path().apply {
        moveTo(38f, 62f)
        quadraticTo(49f, 26f, 60f, 24f)
        quadraticTo(71f, 26f, 82f, 62f)
        quadraticTo(71f, 54f, 60f, 62f)
        quadraticTo(49f, 54f, 38f, 62f)
        close()
    }
    drawPath(center, Color(0xFF89B4C9))
    drawCircle(Color(0xFF7A5638), 4f, Offset(60f, 21f))
}

private fun DrawScope.drawVan() {
    val body = Path().apply {
        moveTo(16f, 78f); lineTo(16f, 48f)
        cubicTo(16f, 40f, 22f, 34f, 30f, 34f)
        lineTo(72f, 34f)
        cubicTo(80f, 34f, 86f, 38f, 92f, 48f)
        lineTo(102f, 58f)
        cubicTo(105f, 61f, 106f, 64f, 106f, 68f)
        lineTo(106f, 78f)
        close()
    }
    drawPath(body, Color(0xFF7BA08C))
    drawRoundRect(Color(0xFFDCECF2), Offset(24f, 42f), Size(24f, 20f), CornerRadius(4f, 4f))
    val windshield = Path().apply {
        moveTo(54f, 42f); lineTo(74f, 42f)
        cubicTo(78f, 42f, 82f, 44f, 85f, 48f)
        lineTo(92f, 62f); lineTo(54f, 62f); close()
    }
    drawPath(windshield, Color(0xFFDCECF2))
    drawRoundRect(Color(0xFF577867), Offset(14f, 72f), Size(94f, 10f), CornerRadius(5f, 5f))
    listOf(34f, 84f).forEach { cx ->
        drawCircle(Color(0xFF3D3731), 12f, Offset(cx, 84f))
        drawCircle(Color(0xFFE8E1D5), 5f, Offset(cx, 84f))
    }
}

private fun DrawScope.drawWatermelon() {
    rotate(-8f, pivot = Offset(60f, 62f)) {
        drawArc(Color(0xFF3F6E5B), 0f, 180f, true, Offset(10f, -12f), Size(100f, 100f))
        drawArc(Color(0xFFEEF3EC), 0f, 180f, true, Offset(19f, -3f), Size(82f, 82f))
        drawArc(Color(0xFFDC6B63), 0f, 180f, true, Offset(24f, 2f), Size(72f, 72f))
        rotate(-14f, pivot = Offset(42f, 52f)) { drawOval(Color(0xFF3B2E26), Offset(39f, 47.4f), Size(6f, 9.2f)) }
        drawOval(Color(0xFF3B2E26), Offset(57f, 55.4f), Size(6f, 9.2f))
        rotate(14f, pivot = Offset(78f, 52f)) { drawOval(Color(0xFF3B2E26), Offset(75f, 47.4f), Size(6f, 9.2f)) }
        rotate(-8f, pivot = Offset(50f, 45f)) { drawOval(Color(0xFF3B2E26), Offset(47.4f, 41f), Size(5.2f, 8f)) }
        rotate(8f, pivot = Offset(70f, 45f)) { drawOval(Color(0xFF3B2E26), Offset(67.4f, 41f), Size(5.2f, 8f)) }
    }
}

private fun DrawScope.drawXray() {
    drawRoundRect(Color(0xFF2E3D47), Offset(24f, 18f), Size(72f, 84f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF3E5260), Offset(30f, 24f), Size(60f, 72f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xFFDCECF2), Offset(55f, 34f), Size(10f, 52f), CornerRadius(5f, 5f))
    drawPath(Path().apply { moveTo(39f, 46f); cubicTo(44f, 40f, 76f, 40f, 81f, 46f) }, Color(0xFFDCECF2), style = Stroke(6f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(37f, 59f); cubicTo(44f, 53f, 76f, 53f, 83f, 59f) }, Color(0xFFDCECF2), style = Stroke(6f, cap = StrokeCap.Round))
    drawPath(Path().apply { moveTo(40f, 72f); cubicTo(46f, 66f, 74f, 66f, 80f, 72f) }, Color(0xFFDCECF2), style = Stroke(5.5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawYoyo() {
    drawPath(Path().apply { moveTo(60f, 14f); cubicTo(60f, 28f, 74f, 34f, 74f, 48f) }, Color(0xFFA69580), style = Stroke(3.5f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFD96E5B), 32f, Offset(60f, 70f))
    drawCircle(Color(0xFFFAF3DC), 22f, Offset(60f, 70f))
    drawCircle(Color(0xFF5D8FA8), 11f, Offset(60f, 70f))
    drawCircle(Color(0xFFFAF3DC), 4f, Offset(60f, 70f))
}

private fun DrawScope.drawZebra() {
    rotate(-18f, pivot = Offset(40f, 34f)) {
        drawOval(Color(0xFFF7F5F0), Offset(31f, 19f), Size(18f, 30f))
        drawOval(Color(0xFF3B3530), Offset(31f, 19f), Size(18f, 30f), style = Stroke(3f))
    }
    rotate(18f, pivot = Offset(80f, 34f)) {
        drawOval(Color(0xFFF7F5F0), Offset(71f, 19f), Size(18f, 30f))
        drawOval(Color(0xFF3B3530), Offset(71f, 19f), Size(18f, 30f), style = Stroke(3f))
    }
    drawPath(Path().apply { moveTo(51f, 35f); lineTo(60f, 19f); lineTo(69f, 35f); close() }, Color(0xFF3B3530))
    drawOval(Color(0xFFF7F5F0), Offset(32f, 30f), Size(56f, 68f))
    drawOval(Color(0xFFD8D2C7), Offset(32f, 30f), Size(56f, 68f), style = Stroke(2.5f))
    drawPath(Path().apply { moveTo(50f, 36f); quadraticTo(60f, 32f, 70f, 36f) }, Color(0xFF3B3530), style = Stroke(4.5f, cap = StrokeCap.Round))
    drawLine(Color(0xFF3B3530), Offset(34f, 54f), Offset(42f, 54f), 4.5f, StrokeCap.Round)
    drawLine(Color(0xFF3B3530), Offset(86f, 54f), Offset(78f, 54f), 4.5f, StrokeCap.Round)
    drawLine(Color(0xFF3B3530), Offset(34f, 67f), Offset(45f, 66f), 4.5f, StrokeCap.Round)
    drawLine(Color(0xFF3B3530), Offset(86f, 67f), Offset(75f, 66f), 4.5f, StrokeCap.Round)
    drawCircle(Color(0xFF2D241E), 4.2f, Offset(49f, 59f))
    drawCircle(Color(0xFF2D241E), 4.2f, Offset(71f, 59f))
    drawCircle(Color.White, 1.4f, Offset(50.5f, 57.5f))
    drawCircle(Color.White, 1.4f, Offset(72.5f, 57.5f))
    drawOval(Color(0xFF5A5049), Offset(42f, 69f), Size(36f, 26f))
    drawCircle(Color(0xFF2A2420), 2.2f, Offset(53f, 80f))
    drawCircle(Color(0xFF2A2420), 2.2f, Offset(67f, 80f))
    drawPath(Path().apply { moveTo(53f, 87f); quadraticTo(60f, 92f, 67f, 87f) }, Color(0xFF2A2420), style = Stroke(2.4f, cap = StrokeCap.Round))
}
