package dev.ameen4455.echojournal.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

val Primary10 = Color(0xFF001945)
val Primary30 = Color(0xFF004CB4)
val Primary40 = Color(0xFF0057CC)
val Primary50 = Color(0xFF1F70F5)
val Primary60 = Color(0xFF578CFF)
val Primary90 = Color(0xFFD9E2FF)
val Primary95 = Color(0xFFEEF0FF)
val Primary100 = Color(0xFFFFFFFF)

val Secondary30 = Color(0xFF3B4663)
val Secondary50 = Color(0xFF6B7796)
val Secondary70 = Color(0xFF9FABCD)
val Secondary80 = Color(0xFFBAC8E9)
val Secondary90 = Color(0xFFD9E2FF)
val Secondary95 = Color(0xFFEEF0FF)

val NeutralVariant10 = Color(0xFF191A20)
val NeutralVariant30 = Color(0xFF40434F)
val NeutralVariant50 = Color(0xFF6C7085)
val NeutralVariant80 = Color(0xFFC1C3CE)
val NeutralVariant90 = Color(0xFFE0E1E7)
val NeutralVariant99 = Color(0xFFFCFDFE)

val Error20 = Color(0xFF680014)
val Error95 = Color(0xFFFFEDEC)
val Error100 = Color(0xFFFFFFFF)

val BGGradient = Brush.verticalGradient(
    colors = listOf(
        Secondary90.copy(alpha = 0.4f),
        Secondary95.copy(alpha = 0.4f)
    )
)

val BGSaturatedGradient = Brush.verticalGradient(
    colors = listOf(
        Secondary90,
        Secondary95
    )
)

val ButtonGradient = Brush.verticalGradient(
    colors = listOf(
        Primary60,
        Primary50
    )
)

val ButtonPressedGradient = Brush.verticalGradient(
    colors = listOf(
        Primary60,
        Primary40
    )
)
