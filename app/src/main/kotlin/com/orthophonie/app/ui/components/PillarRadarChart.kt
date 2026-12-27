package com.orthophonie.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.orthophonie.app.R
import com.orthophonie.app.ui.theme.AppTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal const val PROFILE_RADAR_CARD_TAG = "profile_radar_card"
internal const val PROFILE_RADAR_CANVAS_TAG = "profile_radar_canvas"

private const val HEXAGON_AXIS_COUNT = 6
private const val TOP_AXIS_INDEX = 0
private const val TOP_RIGHT_AXIS_INDEX = 1
private const val BOTTOM_RIGHT_AXIS_INDEX = 2
private const val BOTTOM_AXIS_INDEX = 3
private const val BOTTOM_LEFT_AXIS_INDEX = 4
private const val TOP_LEFT_AXIS_INDEX = 5

private const val FULL_CIRCLE_RADIANS = 2.0 * PI
private const val START_ANGLE_RADIANS = -PI / 2.0

private const val GRID_LEVEL_COUNT = 4
private const val DATA_FILL_ALPHA = 0.22f
private const val OUTER_RING_ALPHA = 0.6f
private const val EVALUATED_SPOKE_ALPHA = 0.45f
private const val BADGE_RADIUS_DIVISOR = 2f
private const val DATA_DOT_BORDER_DP = 1.5f
private const val DATA_DOT_RADIUS_DP = 5f
private const val DATA_STROKE_WIDTH_DP = 2.5f
private const val GRID_STROKE_WIDTH_DP = 1f
private const val OUTER_GRID_STROKE_WIDTH_DP = 1.25f
private const val BADGE_BORDER_WIDTH_DP = 1f
private const val BADGE_OFFSET_DP = 11f
private const val BADGE_RADIUS_DP = 9f
private const val BADGE_TEXT_SIZE_DP = 10f
private const val CHART_SIZE_COMPACT_DP = 144
private const val CHART_SIZE_WIDE_DP = 216
private const val LEGEND_BADGE_SIZE_DP = 22
private const val AXIS_BADGE_SIZE_DP = 20

private const val WIDE_CHART_WEIGHT = 1.2f
private const val WIDE_LEGEND_WEIGHT = 1f

@Immutable
data class PillarRadarEntry(
  val label: String,
  val shortLabel: String,
  val percent: Int?,
  val fraction: Float?,
)

@Immutable
internal data class RadarPoint(
  val x: Float,
  val y: Float,
)

@Immutable
private data class RadarChartPalette(
  val primary: Color,
  val onPrimary: Color,
  val surface: Color,
  val surfaceMuted: Color,
  val onSurfaceVariant: Color,
  val outline: Color,
  val outlineVariant: Color,
)

internal fun radarAxisAngleRadians(
  index: Int,
  axisCount: Int,
): Double {
  require(axisCount > 0) { "axisCount must be positive, was $axisCount." }
  return START_ANGLE_RADIANS + (FULL_CIRCLE_RADIANS * index / axisCount)
}

internal fun radarPointForValue(
  center: RadarPoint,
  maxRadius: Float,
  fraction: Float,
  angleRadians: Double,
): RadarPoint {
  val clamped = fraction.coerceIn(0f, 1f)
  val radius = maxRadius * clamped
  return RadarPoint(
    x = center.x + (radius * cos(angleRadians)).toFloat(),
    y = center.y + (radius * sin(angleRadians)).toFloat(),
  )
}

internal fun radarPolygonPoints(
  center: RadarPoint,
  maxRadius: Float,
  fractions: List<Float>,
): List<RadarPoint> =
  fractions.mapIndexed { index, fraction ->
    radarPointForValue(
      center = center,
      maxRadius = maxRadius,
      fraction = fraction,
      angleRadians = radarAxisAngleRadians(index = index, axisCount = fractions.size),
    )
  }

@Composable
fun PillarRadarChartCard(
  entries: List<PillarRadarEntry>,
  isWide: Boolean,
  modifier: Modifier = Modifier,
) {
  require(entries.size == HEXAGON_AXIS_COUNT) {
    "PillarRadarChartCard expects exactly $HEXAGON_AXIS_COUNT entries, got ${entries.size}."
  }
  val spacing = AppTheme.spacing
  val chartSize = if (isWide) CHART_SIZE_WIDE_DP.dp else CHART_SIZE_COMPACT_DP.dp
  val hasAnyData = entries.any { it.fraction != null }

  AppElevatedCard(modifier = modifier.testTag(PROFILE_RADAR_CARD_TAG)) {
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
      Text(
        text = stringResource(R.string.profile_radar_title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.semantics { heading() },
      )
      Text(
        text = stringResource(R.string.profile_radar_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RadarDiagramWithAxisLabels(
          entries = entries,
          chartSize = chartSize,
          modifier = Modifier.weight(WIDE_CHART_WEIGHT),
        )
        RadarLegend(
          entries = entries,
          modifier = Modifier.weight(WIDE_LEGEND_WEIGHT),
        )
      }
    } else {
      RadarDiagramWithAxisLabels(
        entries = entries,
        chartSize = chartSize,
        modifier = Modifier.fillMaxWidth(),
      )
      RadarLegend(
        entries = entries,
        modifier = Modifier.fillMaxWidth(),
      )
    }

    if (!hasAnyData) {
      Text(
        text = stringResource(R.string.profile_radar_empty_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun RadarDiagramWithAxisLabels(
  entries: List<PillarRadarEntry>,
  chartSize: Dp,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    RadarAxisLabel(TOP_AXIS_INDEX + 1, entries[TOP_AXIS_INDEX], Alignment.CenterHorizontally)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).heightIn(min = chartSize),
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.End,
      ) {
        RadarAxisLabel(TOP_LEFT_AXIS_INDEX + 1, entries[TOP_LEFT_AXIS_INDEX], Alignment.End)
        RadarAxisLabel(BOTTOM_LEFT_AXIS_INDEX + 1, entries[BOTTOM_LEFT_AXIS_INDEX], Alignment.End)
      }
      RadarWebCanvas(entries = entries, modifier = Modifier.size(chartSize))
      Column(
        modifier = Modifier.weight(1f).heightIn(min = chartSize),
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.Start,
      ) {
        RadarAxisLabel(TOP_RIGHT_AXIS_INDEX + 1, entries[TOP_RIGHT_AXIS_INDEX], Alignment.Start)
        RadarAxisLabel(BOTTOM_RIGHT_AXIS_INDEX + 1, entries[BOTTOM_RIGHT_AXIS_INDEX], Alignment.Start)
      }
    }
    RadarAxisLabel(BOTTOM_AXIS_INDEX + 1, entries[BOTTOM_AXIS_INDEX], Alignment.CenterHorizontally)
  }
}

@Composable
private fun RadarAxisLabel(
  index: Int,
  entry: PillarRadarEntry,
  horizontalAlignment: Alignment.Horizontal,
) {
  val hasData = entry.percent != null
  val valueText =
    entry.percent?.let { stringResource(R.string.profile_percent_value, it) }
      ?: stringResource(R.string.profile_radar_no_value)
  val textAlign =
    when (horizontalAlignment) {
      Alignment.End -> TextAlign.End
      Alignment.Start -> TextAlign.Start
      else -> TextAlign.Center
    }

  Column(
    horizontalAlignment = horizontalAlignment,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (horizontalAlignment != Alignment.End) {
        AxisIndexBadge(index = index, isEvaluated = hasData, size = AXIS_BADGE_SIZE_DP.dp)
      }
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (hasData) FontWeight.SemiBold else FontWeight.Normal,
        color = if (hasData) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (horizontalAlignment == Alignment.End) {
        AxisIndexBadge(index = index, isEvaluated = hasData, size = AXIS_BADGE_SIZE_DP.dp)
      }
    }
    Text(
      text = entry.shortLabel,
      style = MaterialTheme.typography.labelSmall,
      color = if (hasData) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = textAlign,
    )
  }
}

@Composable
private fun RadarLegend(
  entries: List<PillarRadarEntry>,
  modifier: Modifier = Modifier,
) {
  val spacing = AppTheme.spacing
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(spacing.xs),
  ) {
    entries.forEachIndexed { index, entry ->
      val hasData = entry.percent != null
      val valueText =
        entry.percent?.let { stringResource(R.string.profile_percent_value, it) }
          ?: stringResource(R.string.profile_radar_no_value)
      Row(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AxisIndexBadge(index = index + 1, isEvaluated = hasData, size = LEGEND_BADGE_SIZE_DP.dp)
        Text(
          text = entry.label,
          style = MaterialTheme.typography.bodySmall,
          color = if (hasData) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (hasData) FontWeight.SemiBold else FontWeight.Normal,
          color = if (hasData) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun AxisIndexBadge(
  index: Int,
  isEvaluated: Boolean,
  size: Dp,
) {
  val containerColor =
    if (isEvaluated) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surfaceContainerHighest
    }
  val contentColor =
    if (isEvaluated) {
      MaterialTheme.colorScheme.onPrimary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    }
  val borderModifier =
    if (isEvaluated) {
      Modifier
    } else {
      Modifier.border(
        width = BADGE_BORDER_WIDTH_DP.dp,
        color = MaterialTheme.colorScheme.outlineVariant,
        shape = CircleShape,
      )
    }

  Box(
    modifier =
      Modifier
        .size(size)
        .background(color = containerColor, shape = CircleShape)
        .then(borderModifier),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = index.toString(),
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = contentColor,
    )
  }
}

@Composable
private fun RadarWebCanvas(
  entries: List<PillarRadarEntry>,
  modifier: Modifier = Modifier,
) {
  val palette =
    RadarChartPalette(
      primary = MaterialTheme.colorScheme.primary,
      onPrimary = MaterialTheme.colorScheme.onPrimary,
      surface = MaterialTheme.colorScheme.surfaceContainerLow,
      surfaceMuted = MaterialTheme.colorScheme.surfaceContainerHighest,
      onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant,
      outline = MaterialTheme.colorScheme.outline,
      outlineVariant = MaterialTheme.colorScheme.outlineVariant,
    )
  val textMeasurer = rememberTextMeasurer()
  val summaryParts =
    entries.mapIndexed { index, entry ->
      val percent = entry.percent
      if (percent != null) {
        stringResource(R.string.profile_radar_axis_evaluated_cd, index + 1, entry.label, percent)
      } else {
        stringResource(R.string.profile_radar_axis_empty_cd, index + 1, entry.label)
      }
    }
  val chartDescription = stringResource(R.string.profile_radar_cd, entries.size, summaryParts.joinToString("; "))

  Canvas(
    modifier =
      modifier
        .testTag(PROFILE_RADAR_CANVAS_TAG)
        .semantics { contentDescription = chartDescription },
  ) {
    val badgeRadius = BADGE_RADIUS_DP.dp.toPx()
    val badgeOffset = BADGE_OFFSET_DP.dp.toPx()
    val center = RadarPoint(x = size.width / BADGE_RADIUS_DIVISOR, y = size.height / BADGE_RADIUS_DIVISOR)
    val maxRadius =
      (min(size.width, size.height) / BADGE_RADIUS_DIVISOR - badgeOffset - badgeRadius - 1.dp.toPx())
        .coerceAtLeast(1f)

    drawRadarGridAndPolygon(center = center, maxRadius = maxRadius, entries = entries, palette = palette)
    drawAxisBadges(
      center = center,
      badgeRingRadius = maxRadius + badgeOffset,
      badgeRadius = badgeRadius,
      entries = entries,
      palette = palette,
      textMeasurer = textMeasurer,
    )
  }
}

private fun DrawScope.drawRadarGridAndPolygon(
  center: RadarPoint,
  maxRadius: Float,
  entries: List<PillarRadarEntry>,
  palette: RadarChartPalette,
) {
  fun List<RadarPoint>.toClosedPath(): Path =
    Path().apply {
      if (isEmpty()) return@apply
      moveTo(first().x, first().y)
      for (index in 1 until size) lineTo(this@toClosedPath[index].x, this@toClosedPath[index].y)
      close()
    }

  for (level in 1..GRID_LEVEL_COUNT) {
    val ring = radarPolygonPoints(center, maxRadius, List(entries.size) { level.toFloat() / GRID_LEVEL_COUNT })
    val isOuter = level == GRID_LEVEL_COUNT
    drawPath(
      path = ring.toClosedPath(),
      color = if (isOuter) palette.outline.copy(alpha = OUTER_RING_ALPHA) else palette.outlineVariant,
      style = Stroke(width = (if (isOuter) OUTER_GRID_STROKE_WIDTH_DP else GRID_STROKE_WIDTH_DP).dp.toPx()),
    )
  }

  val centerOffset = Offset(center.x, center.y)
  entries.forEachIndexed { index, entry ->
    val angle = radarAxisAngleRadians(index = index, axisCount = entries.size)
    val end = radarPointForValue(center = center, maxRadius = maxRadius, fraction = 1f, angleRadians = angle)
    val spokeColor =
      if (entry.fraction != null) {
        palette.primary.copy(alpha = EVALUATED_SPOKE_ALPHA)
      } else {
        palette.outlineVariant
      }
    drawLine(spokeColor, centerOffset, Offset(end.x, end.y), strokeWidth = GRID_STROKE_WIDTH_DP.dp.toPx())
  }

  if (entries.none { it.fraction != null }) return
  val points = radarPolygonPoints(center, maxRadius, entries.map { it.fraction ?: 0f })
  val polygonPath = points.toClosedPath()
  drawPath(path = polygonPath, color = palette.primary.copy(alpha = DATA_FILL_ALPHA))
  drawPath(
    path = polygonPath,
    color = palette.primary,
    style = Stroke(width = DATA_STROKE_WIDTH_DP.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  val dotRadius = DATA_DOT_RADIUS_DP.dp.toPx()
  val dotBorderRadius = dotRadius + DATA_DOT_BORDER_DP.dp.toPx()
  points.forEachIndexed { index, point ->
    if (entries[index].fraction != null) {
      drawCircle(color = palette.surface, radius = dotBorderRadius, center = Offset(point.x, point.y))
      drawCircle(color = palette.primary, radius = dotRadius, center = Offset(point.x, point.y))
    }
  }
}

private fun DrawScope.drawAxisBadges(
  center: RadarPoint,
  badgeRingRadius: Float,
  badgeRadius: Float,
  entries: List<PillarRadarEntry>,
  palette: RadarChartPalette,
  textMeasurer: TextMeasurer,
) {
  val textSize = BADGE_TEXT_SIZE_DP.dp.toSp()
  entries.forEachIndexed { index, entry ->
    val angle = radarAxisAngleRadians(index = index, axisCount = entries.size)
    val badgeCenter =
      radarPointForValue(center = center, maxRadius = badgeRingRadius, fraction = 1f, angleRadians = angle)
    val offset = Offset(badgeCenter.x, badgeCenter.y)
    val isEvaluated = entry.fraction != null

    drawCircle(
      color = if (isEvaluated) palette.primary else palette.surfaceMuted,
      radius = badgeRadius,
      center = offset,
    )
    if (!isEvaluated) {
      drawCircle(
        color = palette.outlineVariant,
        radius = badgeRadius,
        center = offset,
        style = Stroke(width = BADGE_BORDER_WIDTH_DP.dp.toPx()),
      )
    }

    val measured =
      textMeasurer.measure(
        text = (index + 1).toString(),
        style =
          TextStyle(
            color = if (isEvaluated) palette.onPrimary else palette.onSurfaceVariant,
            fontSize = textSize,
            fontWeight = FontWeight.SemiBold,
          ),
      )
    drawText(
      textLayoutResult = measured,
      topLeft =
        Offset(
          x = badgeCenter.x - measured.size.width / BADGE_RADIUS_DIVISOR,
          y = badgeCenter.y - measured.size.height / BADGE_RADIUS_DIVISOR,
        ),
    )
  }
}
