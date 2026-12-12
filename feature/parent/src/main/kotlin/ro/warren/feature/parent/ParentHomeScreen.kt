package ro.warren.feature.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ro.warren.model.RiskCategory
import ro.warren.ui.kit.LocalKitGaze
import ro.warren.ui.kit.kitGazeSource
import ro.warren.ui.kit.rememberKitGaze

private enum class ParentTab { HOME, ADVICE }

/**
 * Containerul principal al părintelui cu navigație jos între:
 * - **Acasă**: lista copiilor cu timp petrecut și mini-grafice săptămânale → raportul personal al copilului;
 * - **Sfaturi**: pagina separată cu ghidul de conversație și resurse.
 */
@Composable
fun ParentHomeScreen(
    children: List<ParentChildProfile>,
    loading: Boolean,
    onLoadDemo: () -> Unit,
    onClearDemo: (() -> Unit)?,
) {
    var tab by rememberSaveable { mutableStateOf(ParentTab.HOME) }
    var selectedChildId by rememberSaveable { mutableStateOf<String?>(null) }
    var adviceCategoryName by rememberSaveable { mutableStateOf<String?>(null) }

    val defaultAlertCategory = children.firstNotNullOfOrNull { child ->
        child.report?.severeSignals?.lastOrNull()?.category ?: child.report?.driftAlert?.category
    }
    val hasAnyAlert = defaultAlertCategory != null
    val selectedCategory = adviceCategoryName
        ?.let { name -> RiskCategory.entries.firstOrNull { it.name == name } }
        ?: defaultAlertCategory
        ?: RiskCategory.BODY_IMAGE

    val openAdvice: (RiskCategory) -> Unit = { category ->
        adviceCategoryName = category.name
        tab = ParentTab.ADVICE
    }

    // Kit se uită după degetul părintelui pe orice tab.
    val gaze = rememberKitGaze()
    CompositionLocalProvider(LocalKitGaze provides gaze) {
        Column(Modifier.fillMaxSize().kitGazeSource(gaze)) {
            Box(Modifier.weight(1f)) {
                when (tab) {
                    ParentTab.HOME -> {
                        val selectedChild = selectedChildId?.let { id -> children.firstOrNull { it.id == id } }
                        if (selectedChild != null) {
                            ChildReportScreen(
                                child = selectedChild,
                                loading = loading,
                                onBack = { selectedChildId = null },
                                onOpenAdvice = openAdvice,
                                onLoadDemo = onLoadDemo,
                                onClearDemo = onClearDemo,
                            )
                        } else {
                            ParentChildrenScreen(
                                children = children,
                                loading = loading,
                                onSelectChild = { selectedChildId = it },
                                onLoadDemo = onLoadDemo,
                                onClearDemo = onClearDemo,
                            )
                        }
                    }

                    ParentTab.ADVICE -> ParentAdviceScreen(
                        children = children,
                        selectedCategory = selectedCategory,
                        onSelectCategory = { adviceCategoryName = it.name },
                    )
                }
            }

            NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                NavigationBarItem(
                    selected = tab == ParentTab.HOME,
                    onClick = {
                        if (tab == ParentTab.HOME) selectedChildId = null
                        tab = ParentTab.HOME
                    },
                    icon = { HomeIcon() },
                    label = { Text("Acasă") },
                )
                NavigationBarItem(
                    selected = tab == ParentTab.ADVICE,
                    onClick = { tab = ParentTab.ADVICE },
                    icon = { AdviceIcon(hasAlert = hasAnyAlert) },
                    label = { Text("Sfaturi") },
                )
            }
        }
    }
}

@Composable
private fun HomeIcon() {
    val tint = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.14f, size.height * 0.46f)
            lineTo(size.width * 0.50f, size.height * 0.14f)
            lineTo(size.width * 0.86f, size.height * 0.46f)
            lineTo(size.width * 0.86f, size.height * 0.86f)
            lineTo(size.width * 0.14f, size.height * 0.86f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
    }
}

@Composable
private fun AdviceIcon(hasAlert: Boolean) {
    val tint = MaterialTheme.colorScheme.onSurface
    val alertColor = MaterialTheme.colorScheme.error
    Canvas(Modifier.size(22.dp)) {
        val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.22f)
            lineTo(size.width * 0.84f, size.height * 0.22f)
            lineTo(size.width * 0.84f, size.height * 0.68f)
            lineTo(size.width * 0.44f, size.height * 0.68f)
            lineTo(size.width * 0.24f, size.height * 0.86f)
            lineTo(size.width * 0.24f, size.height * 0.68f)
            lineTo(size.width * 0.16f, size.height * 0.68f)
            close()
        }
        drawPath(path, color = tint, style = stroke)
        if (hasAlert) {
            drawCircle(
                color = alertColor,
                radius = 3.5.dp.toPx(),
                center = Offset(size.width * 0.84f, size.height * 0.20f),
            )
        }
    }
}
