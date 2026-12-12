package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.Order
import com.example.ui.theme.RobotoMonoFontFamily
import com.example.util.Formatters
import com.example.util.Receipt58mmPrinter
import com.example.util.ReceiptAlign
import com.example.util.ReceiptLine


@Composable
fun Receipt58mmPreviewDialog(
    order: Order,
    reportTitle: String = Receipt58mmPrinter.DEFAULT_REPORT_TITLE,
    orderHeader: String = Receipt58mmPrinter.DEFAULT_ORDER_HEADER,
    orderFooter: String = Receipt58mmPrinter.DEFAULT_ORDER_FOOTER,
    onDismiss: () -> Unit,
    onPrint58mm: () -> Unit,
    onShareText: () -> Unit
) {
    val lines = remember(order, reportTitle, orderHeader, orderFooter) {
        Receipt58mmPrinter.buildReceiptLines(order, reportTitle, orderHeader, orderFooter)
    }
    ReceiptLinesPreviewDialog(
        lines = lines,
        title = "Preview Nota 58mm",
        onDismiss = onDismiss,
        onPrint58mm = onPrint58mm,
        onShareText = onShareText
    )
}

@Composable
fun ReceiptLinesPreviewDialog(
    lines: List<ReceiptLine>,
    title: String = "Preview Nota 58mm",
    subtitle: String = "Ukuran kertas thermal 58mm (32 kolom)",
    onDismiss: () -> Unit,
    onPrint58mm: () -> Unit,
    onShareText: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Tutup")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFFDF9),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        lines.forEach { line ->
                            when {
                                line.isDoubleDivider -> {
                                    DashedReceiptDivider(
                                        isDouble = true,
                                        color = Color(0xFF374151),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    )
                                }
                                line.isDivider -> {
                                    DashedReceiptDivider(
                                        isDouble = false,
                                        color = Color(0xFF6B7280),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    )
                                }
                                line.leftText != null && line.rightText != null -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = line.leftText,
                                            fontFamily = RobotoMonoFontFamily,
                                            fontSize = if (line.large) 11.5.sp else 10.5.sp,
                                            lineHeight = if (line.large) 15.sp else 14.sp,
                                            fontWeight = if (line.bold) FontWeight.Bold else FontWeight.Normal,
                                            color = Color(0xFF111827),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp)
                                        )
                                        Text(
                                            text = line.rightText,
                                            fontFamily = RobotoMonoFontFamily,
                                            fontSize = if (line.large) 11.5.sp else 10.5.sp,
                                            lineHeight = if (line.large) 15.sp else 14.sp,
                                            fontWeight = if (line.bold) FontWeight.Bold else FontWeight.Normal,
                                            textAlign = TextAlign.End,
                                            color = Color(0xFF111827),
                                            softWrap = false,
                                            maxLines = 1
                                        )
                                    }
                                }
                                else -> {
                                    Text(
                                        text = line.text,
                                        fontFamily = RobotoMonoFontFamily,
                                        fontSize = if (line.large) 12.sp else 10.5.sp,
                                        lineHeight = if (line.large) 15.5.sp else 14.sp,
                                        fontWeight = if (line.bold) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = if (line.align == ReceiptAlign.CENTER) TextAlign.Center else TextAlign.Start,
                                        color = Color(0xFF111827),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onShareText,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_receipt_text_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bagikan")
                    }
                    Button(
                        onClick = onPrint58mm,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("print_receipt_58mm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cetak 58mm")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashedReceiptDivider(
    isDouble: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.height(if (isDouble) 6.dp else 2.dp)
    ) {
        val strokePx = 1.dp.toPx()
        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
        if (isDouble) {
            drawLine(
                color = color,
                start = Offset(0f, strokePx),
                end = Offset(size.width, strokePx),
                strokeWidth = strokePx,
                pathEffect = dashEffect
            )
            val bottomY = size.height - strokePx
            drawLine(
                color = color,
                start = Offset(0f, bottomY),
                end = Offset(size.width, bottomY),
                strokeWidth = strokePx,
                pathEffect = dashEffect
            )
        } else {
            val midY = size.height / 2f
            drawLine(
                color = color,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = strokePx,
                pathEffect = dashEffect
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateRangeFilterDialog(
    title: String,
    confirmTag: String = "confirm_filter_date_button",
    onDismiss: () -> Unit,
    onConfirm: (startIso: String, endIso: String) -> Unit
) {
    val dateRangePickerState = rememberDateRangePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = dateRangePickerState.selectedStartDateMillis != null,
                onClick = {
                    val startMillis = dateRangePickerState.selectedStartDateMillis ?: return@TextButton
                    val endMillis = dateRangePickerState.selectedEndDateMillis ?: startMillis
                    val startIso = Formatters.millisToIsoDateUtc(startMillis)
                    val endIso = Formatters.millisToIsoDateUtc(endMillis)
                    onConfirm(startIso, endIso)
                },
                modifier = Modifier.testTag(confirmTag)
            ) {
                Text("Terapkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    ) {
        DateRangePicker(
            state = dateRangePickerState,
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
                )
            },
            headline = {
                val startMillis = dateRangePickerState.selectedStartDateMillis
                val endMillis = dateRangePickerState.selectedEndDateMillis
                val text = when {
                    startMillis == null -> "Pilih 1 tanggal atau rentang tanggal"
                    endMillis == null -> Formatters.formatIsoDateIndonesian(Formatters.millisToIsoDateUtc(startMillis))
                    else -> "${Formatters.formatIsoDateIndonesian(Formatters.millisToIsoDateUtc(startMillis))} - ${Formatters.formatIsoDateIndonesian(Formatters.millisToIsoDateUtc(endMillis))}"
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp)
                )
            },
            showModeToggle = true,
            modifier = Modifier.height(460.dp)
        )
    }
}
