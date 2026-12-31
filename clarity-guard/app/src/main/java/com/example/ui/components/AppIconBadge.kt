package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppIconBadge(
    iconKey: String,
    accentHex: Long,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val shape = RoundedCornerShape(size * 0.27f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape),
        contentAlignment = Alignment.Center,
    ) {
        when (iconKey) {
            "tiktok" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0B0F19)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color(0xFF25F4EE),
                        modifier = Modifier.size(size * 0.56f),
                    )
                }
            }

            "instagram" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF833AB4),
                                    Color(0xFFE1306C),
                                    Color(0xFFFCAF45),
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(size * 0.58f)) {
                        val stroke = this.size.width * 0.12f
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(stroke / 2f, stroke / 2f),
                            size = Size(this.size.width - stroke, this.size.height - stroke),
                            cornerRadius = CornerRadius(this.size.width * 0.28f),
                            style = Stroke(width = stroke),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = this.size.width * 0.2f,
                            style = Stroke(width = stroke),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = this.size.width * 0.06f,
                            center = Offset(this.size.width * 0.74f, this.size.height * 0.26f),
                        )
                    }
                }
            }

            "facebook" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1877F2)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "f",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.62f).sp,
                    )
                }
            }

            "snapchat" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFFFC00))
                        .border(1.dp, Color(0xFFE5DF00), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(size * 0.55f)) {
                        val w = this.size.width
                        val h = this.size.height
                        drawCircle(
                            color = Color.White,
                            radius = w * 0.34f,
                            center = Offset(w * 0.5f, h * 0.44f),
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(w * 0.22f, h * 0.45f),
                            size = Size(w * 0.56f, h * 0.4f),
                            cornerRadius = CornerRadius(w * 0.2f),
                        )
                        drawCircle(
                            color = Color(0xFF111827),
                            radius = w * 0.34f,
                            center = Offset(w * 0.5f, h * 0.44f),
                            style = Stroke(width = w * 0.08f),
                        )
                    }
                }
            }

            "twitter" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A0A0A)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "𝕏",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.54f).sp,
                    )
                }
            }

            "chrome" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(size * 0.68f)) {
                        val r = this.size.minDimension / 2f
                        drawArc(
                            color = Color(0xFFEA4335),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = true,
                        )
                        drawArc(
                            color = Color(0xFFFBBC05),
                            startAngle = 330f,
                            sweepAngle = 120f,
                            useCenter = true,
                        )
                        drawArc(
                            color = Color(0xFF34A853),
                            startAngle = 90f,
                            sweepAngle = 120f,
                            useCenter = true,
                        )
                        drawCircle(color = Color.White, radius = r * 0.5f)
                        drawCircle(color = Color(0xFF4285F4), radius = r * 0.38f)
                    }
                }
            }

            "youtube" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFF0000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.62f),
                    )
                }
            }

            "alor_pothe" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFFF7ED))
                        .border(1.dp, Color(0xFFFED7AA), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "a",
                        color = Color(0xFFF97316),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.58f).sp,
                    )
                }
            }

            "vidmate" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF3D54), Color(0xFFDC2626))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "V",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.56f).sp,
                    )
                }
            }

            "adguard" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF67B279)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.56f),
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(accentHex).copy(alpha = 0.14f))
                        .border(1.dp, Color(accentHex).copy(alpha = 0.3f), shape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = Color(accentHex),
                        modifier = Modifier.size(size * 0.54f),
                    )
                }
            }
        }
    }
}

@Composable
fun ClarityBrandShield(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0A1D4D), Color(0xFF0D2E73))
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.68f)) {
            val w = this.size.width
            val h = this.size.height
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.5f, h * 0.06f)
                lineTo(w * 0.9f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.64f)
                quadraticTo(w * 0.72f, h * 0.88f, w * 0.5f, h * 0.96f)
                quadraticTo(w * 0.28f, h * 0.88f, w * 0.16f, h * 0.64f)
                lineTo(w * 0.1f, h * 0.24f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF3B82F6), Color(0xFF06B6D4))
                ),
                style = Stroke(width = w * 0.11f, cap = StrokeCap.Round),
            )
            drawLine(
                color = Color(0xFF38BDF8),
                start = Offset(w * 0.34f, h * 0.52f),
                end = Offset(w * 0.46f, h * 0.64f),
                strokeWidth = w * 0.11f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFF67E8F9),
                start = Offset(w * 0.46f, h * 0.64f),
                end = Offset(w * 0.69f, h * 0.39f),
                strokeWidth = w * 0.11f,
                cap = StrokeCap.Round,
            )
        }
    }
}
