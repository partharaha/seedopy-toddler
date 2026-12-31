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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.tinysprout.toddlerlearn.model.CoverType
import com.tinysprout.toddlerlearn.model.ShapeKind

/**
 * Helper to draw inside a virtual SVG viewBox scaled cleanly to fit the Canvas.
 */
internal fun DrawScope.withViewBox(
    viewWidth: Float,
    viewHeight: Float,
    block: DrawScope.() -> Unit,
) {
    val s = minOf(size.width / viewWidth, size.height / viewHeight)
    val dx = (size.width - viewWidth * s) / 2f
    val dy = (size.height - viewHeight * s) / 2f
    translate(dx, dy) {
        scale(s, s, pivot = Offset.Zero) {
            block()
        }
    }
}

@Composable
fun WordIllustration(id: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        withViewBox(120f, 120f) {
            when (id) {
                "dog" -> drawDog()
                "cat" -> drawCat()
                "cow" -> drawCow()
                "duck" -> drawDuck()
                "elephant" -> drawElephant()
                "frog" -> drawFrog()
                "apple" -> drawApple()
                "banana" -> drawBanana()
                "orange" -> drawOrange()
                "bus" -> drawBus()
                "train" -> drawTrain()
                "boat" -> drawBoat()
                "sun" -> drawSun()
                "moon" -> drawMoon()
                else -> drawFlower()
            }
        }
    }
}

private fun DrawScope.drawDog() {
    rotate(14f, pivot = Offset(32f, 54f)) {
        drawOval(Color(0xFF8B5A3C), Offset(18f, 30f), Size(28f, 48f))
    }
    rotate(-14f, pivot = Offset(88f, 54f)) {
        drawOval(Color(0xFF8B5A3C), Offset(74f, 30f), Size(28f, 48f))
    }
    drawCircle(Color(0xFFC9966B), 32f, Offset(60f, 60f))
    drawOval(Color(0xFFF5E6D3), Offset(42f, 56f), Size(36f, 28f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(48f, 54f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(72f, 54f))
    drawCircle(Color.White, 1.4f, Offset(49.5f, 52.5f))
    drawCircle(Color.White, 1.4f, Offset(73.5f, 52.5f))
    drawOval(Color(0xFF3A2C23), Offset(53.5f, 60.2f), Size(13f, 9.6f))
    val smile = Path().apply {
        moveTo(53f, 74f)
        cubicTo(56.5f, 78.5f, 63.5f, 78.5f, 67f, 74f)
    }
    drawPath(smile, Color(0xFF3A2C23), style = Stroke(2.8f, cap = StrokeCap.Round))
    val tongue = Path().apply {
        moveTo(57f, 76f)
        cubicTo(57f, 81f, 63f, 81f, 63f, 76f)
        close()
    }
    drawPath(tongue, Color(0xFFD97B73))
}

private fun DrawScope.drawCat() {
    val leftEar = Path().apply { moveTo(31f, 48f); lineTo(28f, 20f); lineTo(52f, 36f); close() }
    val rightEar = Path().apply { moveTo(89f, 48f); lineTo(92f, 20f); lineTo(68f, 36f); close() }
    val leftInner = Path().apply { moveTo(34f, 44f); lineTo(33f, 27f); lineTo(47f, 37f); close() }
    val rightInner = Path().apply { moveTo(86f, 44f); lineTo(87f, 27f); lineTo(73f, 37f); close() }
    drawPath(leftEar, Color(0xFF8C837E))
    drawPath(rightEar, Color(0xFF8C837E))
    drawPath(leftInner, Color(0xFFE3B6B1))
    drawPath(rightInner, Color(0xFFE3B6B1))
    drawOval(Color(0xFFA59B95), Offset(26f, 34f), Size(68f, 58f))
    drawOval(Color(0xFFF1ECE8), Offset(46f, 61f), Size(28f, 22f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(47f, 58f))
    drawCircle(Color(0xFF2D241E), 4.5f, Offset(73f, 58f))
    drawCircle(Color.White, 1.4f, Offset(48.5f, 56.5f))
    drawCircle(Color.White, 1.4f, Offset(74.5f, 56.5f))
    val nose = Path().apply { moveTo(55f, 66f); lineTo(65f, 66f); lineTo(60f, 71f); close() }
    drawPath(nose, Color(0xFFD48B8B))
    val smile = Path().apply { moveTo(52f, 75f); cubicTo(56f, 78f, 64f, 78f, 68f, 75f) }
    drawPath(smile, Color(0xFF3B332F), style = Stroke(2.4f, cap = StrokeCap.Round))
    drawLine(Color(0xFF5A504B), Offset(24f, 63f), Offset(40f, 63f), 2f, StrokeCap.Round)
    drawLine(Color(0xFF5A504B), Offset(25f, 70f), Offset(40f, 70f), 2f, StrokeCap.Round)
    drawLine(Color(0xFF5A504B), Offset(80f, 63f), Offset(96f, 63f), 2f, StrokeCap.Round)
    drawLine(Color(0xFF5A504B), Offset(80f, 70f), Offset(95f, 70f), 2f, StrokeCap.Round)
}

private fun DrawScope.drawCow() {
    rotate(-15f, pivot = Offset(26f, 48f)) {
        drawOval(Color(0xFFE9E3DA), Offset(12f, 40f), Size(28f, 16f))
        drawOval(Color(0xFF6E655D), Offset(12f, 40f), Size(28f, 16f), style = Stroke(2f))
    }
    rotate(15f, pivot = Offset(94f, 48f)) {
        drawOval(Color(0xFFE9E3DA), Offset(80f, 40f), Size(28f, 16f))
        drawOval(Color(0xFF6E655D), Offset(80f, 40f), Size(28f, 16f), style = Stroke(2f))
    }
    val horns = Path().apply {
        moveTo(40f, 32f); cubicTo(38f, 22f, 44f, 18f, 46f, 24f)
        moveTo(80f, 32f); cubicTo(82f, 22f, 76f, 18f, 74f, 24f)
    }
    drawPath(horns, Color(0xFFC59B6D), style = Stroke(5f, cap = StrokeCap.Round))
    drawRoundRect(Color(0xFFF8F4EE), Offset(28f, 30f), Size(64f, 58f), CornerRadius(28f, 28f))
    drawRoundRect(Color(0xFFD8D0C6), Offset(28f, 30f), Size(64f, 58f), CornerRadius(28f, 28f), style = Stroke(2f))
    drawCircle(Color(0xFF4B4642), 12f, Offset(44f, 44f))
    drawCircle(Color(0xFF4B4642), 9f, Offset(76f, 49f))
    drawCircle(Color(0xFF2D241E), 4f, Offset(48f, 57f))
    drawCircle(Color(0xFF2D241E), 4f, Offset(72f, 57f))
    drawRoundRect(Color(0xFFE8B9B3), Offset(35f, 67f), Size(50f, 26f), CornerRadius(13f, 13f))
    drawCircle(Color(0xFF7D504B), 3.5f, Offset(49f, 79f))
    drawCircle(Color(0xFF7D504B), 3.5f, Offset(71f, 79f))
}

private fun DrawScope.drawDuck() {
    drawOval(Color(0xFFF0C75E), Offset(22f, 54f), Size(68f, 44f))
    drawCircle(Color(0xFFF0C75E), 21f, Offset(76f, 46f))
    drawOval(Color(0xFFD98245), Offset(84f, 42.5f), Size(24f, 13f))
    drawCircle(Color(0xFF2D241E), 3.8f, Offset(79f, 41f))
    drawCircle(Color.White, 1.2f, Offset(80.2f, 39.8f))
    val wing = Path().apply {
        moveTo(35f, 72f)
        cubicTo(47f, 62f, 61f, 68f, 65f, 78f)
        cubicTo(55f, 88f, 41f, 86f, 35f, 72f)
        close()
    }
    drawPath(wing, Color(0xFFDFB042))
    val tail = Path().apply { moveTo(30f, 68f); lineTo(20f, 60f); lineTo(24f, 74f); close() }
    drawPath(tail, Color(0xFFF0C75E))
    drawCircle(Color(0xFFE79B84).copy(alpha = 0.55f), 4f, Offset(73f, 50f))
}

private fun DrawScope.drawElephant() {
    drawOval(Color(0xFF9BB1BD), Offset(10f, 34f), Size(38f, 48f))
    drawOval(Color(0xFF9BB1BD), Offset(72f, 34f), Size(38f, 48f))
    drawOval(Color(0xFFDCC4C7), Offset(18f, 43f), Size(22f, 30f))
    drawOval(Color(0xFFDCC4C7), Offset(80f, 43f), Size(22f, 30f))
    drawCircle(Color(0xFFA9BECA), 30f, Offset(60f, 56f))
    val trunk = Path().apply {
        moveTo(52f, 64f)
        lineTo(68f, 64f)
        lineTo(68f, 86f)
        cubicTo(68f, 94f, 62f, 98f, 57f, 96f)
        cubicTo(54f, 95f, 53f, 92f, 55f, 89f)
        cubicTo(57f, 87f, 60f, 88f, 60f, 90f)
        lineTo(52f, 86f)
        close()
    }
    drawPath(trunk, Color(0xFFA9BECA))
    drawPath(trunk, Color(0xFF859BA8), style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color(0xFF2D241E), 4f, Offset(48f, 50f))
    drawCircle(Color(0xFF2D241E), 4f, Offset(72f, 50f))
    drawCircle(Color(0xFFE3B3B3).copy(alpha = 0.65f), 4.5f, Offset(42f, 60f))
    drawCircle(Color(0xFFE3B3B3).copy(alpha = 0.65f), 4.5f, Offset(78f, 60f))
}

private fun DrawScope.drawFrog() {
    drawCircle(Color(0xFF689B75), 14f, Offset(40f, 39f))
    drawCircle(Color(0xFF689B75), 14f, Offset(80f, 39f))
    drawCircle(Color.White, 8f, Offset(40f, 39f))
    drawCircle(Color.White, 8f, Offset(80f, 39f))
    drawCircle(Color(0xFF2D241E), 4f, Offset(40f, 39f))
    drawCircle(Color(0xFF2D241E), 4f, Offset(80f, 39f))
    drawOval(Color(0xFF689B75), Offset(23f, 41f), Size(74f, 54f))
    drawOval(Color(0xFFB9D7B2), Offset(38f, 66f), Size(44f, 26f))
    val smile = Path().apply { moveTo(40f, 65f); cubicTo(50f, 75f, 70f, 75f, 80f, 65f) }
    drawPath(smile, Color(0xFF2D4A35), style = Stroke(3f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFDF9993).copy(alpha = 0.6f), 5f, Offset(34f, 62f))
    drawCircle(Color(0xFFDF9993).copy(alpha = 0.6f), 5f, Offset(86f, 62f))
}

private fun DrawScope.drawApple() {
    val stem = Path().apply { moveTo(60f, 32f); cubicTo(60f, 22f, 64f, 18f, 68f, 15f) }
    drawPath(stem, Color(0xFF6E4F3A), style = Stroke(5f, cap = StrokeCap.Round))
    val leaf = Path().apply {
        moveTo(62f, 24f)
        cubicTo(74f, 14f, 86f, 20f, 84f, 32f)
        cubicTo(72f, 36f, 62f, 31f, 62f, 24f)
        close()
    }
    drawPath(leaf, Color(0xFF5D8C63))
    val body = Path().apply {
        moveTo(60f, 38f)
        cubicTo(48f, 28f, 28f, 34f, 26f, 58f)
        cubicTo(24f, 80f, 40f, 98f, 54f, 96f)
        cubicTo(58f, 95.5f, 59f, 94f, 60f, 94f)
        cubicTo(61f, 94f, 62f, 95.5f, 66f, 96f)
        cubicTo(80f, 98f, 96f, 80f, 94f, 58f)
        cubicTo(92f, 34f, 72f, 28f, 60f, 38f)
        close()
    }
    drawPath(body, Color(0xFFC9594A))
    rotate(20f, pivot = Offset(44f, 54f)) {
        drawOval(Color.White.copy(alpha = 0.32f), Offset(38.5f, 43f), Size(11f, 22f))
    }
}

private fun DrawScope.drawBanana() {
    val body = Path().apply {
        moveTo(84f, 26f)
        cubicTo(90f, 52f, 82f, 80f, 60f, 94f)
        cubicTo(46f, 103f, 30f, 103f, 22f, 96f)
        cubicTo(36f, 94f, 48f, 86f, 56f, 72f)
        cubicTo(65f, 58f, 70f, 41f, 71f, 24f)
        cubicTo(75f, 22f, 81f, 24f, 84f, 26f)
        close()
    }
    drawPath(body, Color(0xFFECC352))
    drawPath(body, Color(0xFFD2A634), style = Stroke(2.5f, join = StrokeJoin.Round))
    val tip = Path().apply { moveTo(77f, 23f); lineTo(85f, 26f); lineTo(83f, 33f); lineTo(75f, 31f); close() }
    drawPath(tip, Color(0xFF7D5E3C))
    drawCircle(Color(0xFF7D5E3C), 4f, Offset(24f, 94f))
}

private fun DrawScope.drawOrange() {
    val leaf = Path().apply {
        moveTo(60f, 28f)
        cubicTo(70f, 16f, 84f, 20f, 84f, 30f)
        cubicTo(74f, 38f, 64f, 34f, 60f, 28f)
        close()
    }
    drawPath(leaf, Color(0xFF5A8B61))
    drawCircle(Color(0xFFDC8345), 34f, Offset(60f, 64f))
    drawCircle(Color(0xFF6E5238), 3.5f, Offset(60f, 29f))
    drawCircle(Color.White.copy(alpha = 0.45f), 2f, Offset(48f, 52f))
    drawCircle(Color.White.copy(alpha = 0.4f), 1.5f, Offset(42f, 62f))
    drawCircle(Color(0xFFB86228).copy(alpha = 0.45f), 1.8f, Offset(72f, 70f))
    drawCircle(Color(0xFFB86228).copy(alpha = 0.45f), 1.6f, Offset(58f, 78f))
}

private fun DrawScope.drawBus() {
    drawRoundRect(Color(0xFFE8BD55), Offset(16f, 34f), Size(88f, 48f), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFCFE2EC), Offset(24f, 42f), Size(18f, 18f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFCFE2EC), Offset(46f, 42f), Size(18f, 18f), CornerRadius(4f, 4f))
    drawRoundRect(Color(0xFFCFE2EC), Offset(68f, 42f), Size(26f, 18f), CornerRadius(4f, 4f))
    drawRect(Color(0xFFCE9B34), Offset(16f, 66f), Size(88f, 6f))
    drawCircle(Color(0xFF3C3936), 11f, Offset(36f, 84f))
    drawCircle(Color(0xFFE8E3DB), 4.5f, Offset(36f, 84f))
    drawCircle(Color(0xFF3C3936), 11f, Offset(84f, 84f))
    drawCircle(Color(0xFFE8E3DB), 4.5f, Offset(84f, 84f))
}

private fun DrawScope.drawTrain() {
    drawCircle(Color(0xFFDCE4E8), 7f, Offset(38f, 24f))
    drawCircle(Color(0xFFE6ECF0), 5f, Offset(48f, 18f))
    drawRoundRect(Color(0xFF4A7C9B), Offset(30f, 30f), Size(12f, 22f), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFFC46652), Offset(58f, 32f), Size(38f, 48f), CornerRadius(7f, 7f))
    drawRoundRect(Color(0xFF4A7C9B), Offset(24f, 48f), Size(42f, 32f), CornerRadius(6f, 6f))
    drawRoundRect(Color(0xFFD9E7EE), Offset(66f, 40f), Size(22f, 18f), CornerRadius(4f, 4f))
    listOf(36f, 62f, 86f).forEach { cx ->
        drawCircle(Color(0xFF3B3936), 10f, Offset(cx, 84f))
        drawCircle(Color(0xFFE5DFD5), 4f, Offset(cx, 84f))
    }
}

private fun DrawScope.drawBoat() {
    drawRoundRect(Color(0xFF7D5A40), Offset(58f, 24f), Size(4f, 46f), CornerRadius(2f, 2f))
    val rightSail = Path().apply { moveTo(62f, 26f); lineTo(92f, 64f); lineTo(62f, 64f); close() }
    drawPath(rightSail, Color(0xFFFBF8F3))
    drawPath(rightSail, Color(0xFFD9D1C5), style = Stroke(2f))
    val leftSail = Path().apply { moveTo(58f, 34f); lineTo(36f, 64f); lineTo(58f, 64f); close() }
    drawPath(leftSail, Color(0xFFE7C26B))
    val hull = Path().apply { moveTo(18f, 70f); lineTo(102f, 70f); lineTo(90f, 90f); lineTo(30f, 90f); close() }
    drawPath(hull, Color(0xFFC46652))
    val wave = Path().apply {
        moveTo(14f, 96f)
        cubicTo(24f, 90f, 34f, 102f, 44f, 96f)
        cubicTo(54f, 90f, 64f, 102f, 74f, 96f)
        cubicTo(84f, 90f, 94f, 102f, 104f, 96f)
    }
    drawPath(wave, Color(0xFF5E8CA8), style = Stroke(5f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSun() {
    for (angle in 0 until 360 step 45) {
        rotate(angle.toFloat(), pivot = Offset(60f, 60f)) {
            drawRoundRect(Color(0xFFE5B14A), Offset(56f, 12f), Size(8f, 16f), CornerRadius(4f, 4f))
        }
    }
    drawCircle(Color(0xFFF1C962), 27f, Offset(60f, 60f))
    drawCircle(Color(0xFF3D3122), 3.4f, Offset(51f, 56f))
    drawCircle(Color(0xFF3D3122), 3.4f, Offset(69f, 56f))
    val smile = Path().apply { moveTo(50f, 66f); cubicTo(55f, 72f, 65f, 72f, 70f, 66f) }
    drawPath(smile, Color(0xFF3D3122), style = Stroke(2.8f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFE3976F).copy(alpha = 0.55f), 4f, Offset(44f, 64f))
    drawCircle(Color(0xFFE3976F).copy(alpha = 0.55f), 4f, Offset(76f, 64f))
}

private fun DrawScope.drawMoon() {
    val crescent = Path().apply {
        addOval(Rect(22f, 22f, 98f, 98f))
    }
    val cutout = Path().apply {
        addOval(Rect(44f, 16f, 104f, 76f))
    }
    val moon = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, crescent, cutout)
    drawPath(moon, Color(0xFFE8CF84))
    drawPath(moon, Color(0xFFD1B563), style = Stroke(2f))
    drawCircle(Color(0xFFD4C9E5), 4f, Offset(88f, 36f))
    drawCircle(Color(0xFFD4C9E5), 2.8f, Offset(96f, 52f))
    drawCircle(Color(0xFFD4C9E5), 2.2f, Offset(74f, 24f))
}

private fun DrawScope.drawFlower() {
    drawLine(Color(0xFF5A8A65), Offset(60f, 66f), Offset(60f, 102f), 6f, StrokeCap.Round)
    val leftLeaf = Path().apply {
        moveTo(60f, 88f)
        cubicTo(48f, 80f, 38f, 84f, 38f, 92f)
        cubicTo(48f, 98f, 58f, 94f, 60f, 88f)
        close()
    }
    val rightLeaf = Path().apply {
        moveTo(60f, 82f)
        cubicTo(72f, 74f, 82f, 78f, 82f, 86f)
        cubicTo(72f, 92f, 62f, 88f, 60f, 82f)
        close()
    }
    drawPath(leftLeaf, Color(0xFF6F9E78))
    drawPath(rightLeaf, Color(0xFF6F9E78))
    listOf(0f, 72f, 144f, 216f, 288f).forEach { deg ->
        rotate(deg, pivot = Offset(60f, 50f)) {
            drawOval(Color(0xFFD98B98), Offset(47f, 18f), Size(26f, 32f))
        }
    }
    drawCircle(Color(0xFFF0C862), 13f, Offset(60f, 50f))
}

@Composable
fun ShapeGraphic(shapeType: ShapeKind, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        withViewBox(100f, 100f) {
            when (shapeType) {
                ShapeKind.CIRCLE -> drawCircle(color, 38f, Offset(50f, 50f))
                ShapeKind.SQUARE -> drawRoundRect(color, Offset(14f, 14f), Size(72f, 72f), CornerRadius(14f, 14f))
                ShapeKind.TRIANGLE -> {
                    val p = Path().apply { moveTo(50f, 14f); lineTo(88f, 82f); lineTo(12f, 82f); close() }
                    drawPath(p, color)
                    drawPath(p, color, style = Stroke(8f, join = StrokeJoin.Round))
                }
                ShapeKind.STAR -> {
                    val p = Path().apply {
                        moveTo(50f, 12f); lineTo(61f, 36f); lineTo(88f, 39f); lineTo(68f, 57f)
                        lineTo(73f, 84f); lineTo(50f, 71f); lineTo(27f, 84f); lineTo(32f, 57f)
                        lineTo(12f, 39f); lineTo(39f, 36f); close()
                    }
                    drawPath(p, color)
                    drawPath(p, color, style = Stroke(5f, join = StrokeJoin.Round))
                }
                ShapeKind.HEART -> {
                    val p = Path().apply {
                        moveTo(50f, 84f)
                        cubicTo(50f, 84f, 14f, 60f, 14f, 35f)
                        cubicTo(14f, 22f, 24f, 14f, 36f, 14f)
                        cubicTo(43f, 14f, 48f, 18f, 50f, 23f)
                        cubicTo(52f, 18f, 57f, 14f, 64f, 14f)
                        cubicTo(76f, 14f, 86f, 22f, 86f, 35f)
                        cubicTo(86f, 60f, 50f, 84f, 50f, 84f)
                        close()
                    }
                    drawPath(p, color)
                }
                ShapeKind.OVAL -> drawOval(color, Offset(10f, 23f), Size(80f, 54f))
            }
        }
    }
}

@Composable
fun PeekabooCoverArt(type: CoverType, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        withViewBox(120f, 120f) {
            val shadow = Color(0xFF292524).copy(alpha = 0.09f)
            when (type) {
                CoverType.BARN -> {
                    drawOval(shadow, Offset(18f, 94f), Size(84f, 12f))
                    val roof = Path().apply { moveTo(16f, 56f); lineTo(60f, 22f); lineTo(104f, 56f); lineTo(104f, 98f); lineTo(16f, 98f); close() }
                    drawPath(roof, color)
                    val roofTrim = Path().apply { moveTo(12f, 58f); lineTo(60f, 20f); lineTo(108f, 58f) }
                    drawPath(roofTrim, Color(0xFFF6EDE4), style = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawRect(Color(0xFFA9553E), Offset(36f, 58f), Size(48f, 40f))
                    drawLine(Color(0xFFF6EDE4), Offset(36f, 58f), Offset(84f, 98f), 3.5f, StrokeCap.Round)
                    drawLine(Color(0xFFF6EDE4), Offset(84f, 58f), Offset(36f, 98f), 3.5f, StrokeCap.Round)
                    drawCircle(Color(0xFFF4D37C), 3.5f, Offset(74f, 78f))
                    drawRoundRect(Color(0xFFF6EDE4), Offset(52f, 36f), Size(16f, 13f), CornerRadius(3f, 3f))
                }
                CoverType.BUSH -> {
                    drawOval(shadow, Offset(18f, 91f), Size(84f, 12f))
                    drawCircle(color, 24f, Offset(38f, 72f))
                    drawCircle(color, 24f, Offset(82f, 72f))
                    drawCircle(Color(0xFF5D8F70), 28f, Offset(60f, 54f))
                    drawCircle(Color(0xFF72A383), 16f, Offset(54f, 46f))
                    drawCircle(Color(0xFFF2C862), 4.5f, Offset(48f, 68f))
                    drawCircle(Color(0xFFE3979C), 4.5f, Offset(74f, 60f))
                    drawCircle(Color(0xFFEFF5E9), 3.5f, Offset(64f, 41f))
                }
                CoverType.CLOUD -> {
                    drawOval(shadow, Offset(26f, 89f), Size(68f, 10f))
                    // Base shadow puffs using the spot's sky-blue color for clear contrast on the cream card
                    drawCircle(color, 21f, Offset(40f, 68f))
                    drawCircle(color, 21f, Offset(80f, 68f))
                    drawCircle(color, 25f, Offset(60f, 52f))
                    drawRoundRect(color, Offset(32f, 64f), Size(56f, 25f), CornerRadius(12.5f, 12.5f))
                    // Soft sunlit upper puff and cozy highlight line for storybook depth
                    drawCircle(Color(0xFF8EB2C7), 18f, Offset(58f, 50f))
                    drawCircle(Color(0xFF8EB2C7), 14f, Offset(41f, 65f))
                    drawCircle(Color(0xFFA9C7D8), 10f, Offset(53f, 44f))
                    drawLine(Color(0xFFEAF3F8), Offset(34f, 80f), Offset(86f, 80f), 3.5f, StrokeCap.Round)
                }
                CoverType.BOX -> {
                    drawOval(shadow, Offset(20f, 92f), Size(80f, 11f))
                    drawRoundRect(color, Offset(24f, 46f), Size(72f, 50f), CornerRadius(8f, 8f))
                    drawRoundRect(Color(0xFFC9964D), Offset(18f, 34f), Size(84f, 16f), CornerRadius(6f, 6f))
                    drawRect(Color(0xFFF4E4C8).copy(alpha = 0.88f), Offset(53f, 34f), Size(14f, 62f))
                    // Cute bow loops on top of the toy box lid
                    val bowL = Path().apply { moveTo(60f, 34f); cubicTo(44f, 18f, 36f, 30f, 50f, 34f); close() }
                    val bowR = Path().apply { moveTo(60f, 34f); cubicTo(76f, 18f, 84f, 30f, 70f, 34f); close() }
                    drawPath(bowL, Color(0xFFD98B7A))
                    drawPath(bowR, Color(0xFFD98B7A))
                    drawCircle(Color(0xFFC46B5A), 5f, Offset(60f, 33f))
                }
                CoverType.LEAF -> {
                    drawOval(shadow, Offset(22f, 90f), Size(68f, 10f))
                    val leaf = Path().apply {
                        moveTo(22f, 92f)
                        cubicTo(22f, 46f, 56f, 22f, 98f, 22f)
                        cubicTo(98f, 64f, 74f, 92f, 22f, 92f)
                        close()
                    }
                    drawPath(leaf, color)
                    val highlight = Path().apply {
                        moveTo(30f, 82f)
                        cubicTo(34f, 52f, 56f, 34f, 86f, 30f)
                        cubicTo(68f, 48f, 48f, 68f, 30f, 82f)
                        close()
                    }
                    drawPath(highlight, Color(0xFF79A889).copy(alpha = 0.5f))
                    drawLine(Color(0xFFD8E5D7), Offset(22f, 92f), Offset(82f, 36f), 4f, StrokeCap.Round)
                    drawLine(Color(0xFFD8E5D7), Offset(48f, 68f), Offset(44f, 50f), 2.5f, StrokeCap.Round)
                    drawLine(Color(0xFFD8E5D7), Offset(56f, 60f), Offset(72f, 60f), 2.5f, StrokeCap.Round)
                }
                CoverType.SHELL -> {
                    drawOval(shadow, Offset(20f, 87f), Size(80f, 11f))
                    drawRoundRect(color, Offset(20f, 34f), Size(80f, 56f), CornerRadius(22f, 22f))
                    drawRoundRect(Color(0xFFA08EB2), Offset(28f, 40f), Size(64f, 22f), CornerRadius(14f, 14f))
                    val arc = Path().apply { moveTo(36f, 62f); cubicTo(50f, 72f, 70f, 72f, 84f, 62f) }
                    drawPath(arc, Color(0xFFEFEAF5), style = Stroke(3.5f, cap = StrokeCap.Round))
                    // Cozy corner tassels
                    drawCircle(Color(0xFFEFEAF5), 4.5f, Offset(22f, 38f))
                    drawCircle(Color(0xFFEFEAF5), 4.5f, Offset(98f, 38f))
                    drawCircle(Color(0xFFEFEAF5), 4.5f, Offset(22f, 86f))
                    drawCircle(Color(0xFFEFEAF5), 4.5f, Offset(98f, 86f))
                }
            }
        }
    }
}

@Composable
fun MatchWorldGraphic(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFFF6EFE2), Color(0xFFEEE8F0)),
            ),
        )
        withViewBox(320f, 240f) {
            drawCircle(Color(0xFFF0C75E).copy(alpha = 0.25f), 26f, Offset(46f, 44f))
            drawCircle(Color(0xFF5C8A6D).copy(alpha = 0.16f), 34f, Offset(286f, 198f))

            translate(48f, 38f) {
                rotate(-7f, pivot = Offset.Zero) {
                    drawRoundRect(Color(0xFF292524).copy(alpha = 0.08f), Offset(4f, 8f), Size(108f, 136f), CornerRadius(20f, 20f))
                    drawRoundRect(Color(0xFFFFFDF9), Offset.Zero, Size(108f, 136f), CornerRadius(20f, 20f))
                    drawRoundRect(Color(0xFFE4DDD2), Offset.Zero, Size(108f, 136f), CornerRadius(20f, 20f), style = Stroke(3f))
                    drawCircle(Color(0xFFF0C75E), 25f, Offset(54f, 56f))
                    drawCircle(Color(0xFFFBE29A), 12f, Offset(47f, 49f))
                    drawRoundRect(Color(0xFFE8DFD2), Offset(28f, 96f), Size(52f, 12f), CornerRadius(6f, 6f))
                }
            }
            translate(160f, 50f) {
                rotate(7f, pivot = Offset.Zero) {
                    drawRoundRect(Color(0xFF292524).copy(alpha = 0.08f), Offset(4f, 8f), Size(108f, 136f), CornerRadius(20f, 20f))
                    drawRoundRect(Color(0xFFFFFDF9), Offset.Zero, Size(108f, 136f), CornerRadius(20f, 20f))
                    drawRoundRect(Color(0xFFD9E4DC), Offset.Zero, Size(108f, 136f), CornerRadius(20f, 20f), style = Stroke(3f))
                    val tri = Path().apply { moveTo(54f, 34f); lineTo(79f, 76f); lineTo(29f, 76f); close() }
                    drawPath(tri, Color(0xFF5C8A6D))
                    drawPath(tri, Color(0xFF5C8A6D), style = Stroke(8f, join = StrokeJoin.Round))
                    drawRoundRect(Color(0xFFDCE6DF), Offset(28f, 96f), Size(52f, 12f), CornerRadius(6f, 6f))
                }
            }
            drawCircle(Color(0xFFD98B7A).copy(alpha = 0.78f), 10f, Offset(268f, 40f))
            drawCircle(Color(0xFF9BB1BD).copy(alpha = 0.58f), 14f, Offset(42f, 198f))
            drawCircle(Color(0xFFE5B14A).copy(alpha = 0.85f), 7f, Offset(152f, 206f))
            val star = Path().apply {
                moveTo(160f, 18f); lineTo(164f, 30f); lineTo(176f, 34f); lineTo(164f, 38f)
                lineTo(160f, 50f); lineTo(156f, 38f); lineTo(144f, 34f); lineTo(156f, 30f); close()
            }
            drawPath(star, Color(0xFFD49A3A))
        }
    }
}
