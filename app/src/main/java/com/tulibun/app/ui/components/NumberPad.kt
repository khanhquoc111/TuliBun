package com.tulibun.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tulibun.app.R
import com.tulibun.app.ui.theme.Dimensions
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.NumberKeyShape
import com.tulibun.app.ui.theme.NumberPadTextStyle
import com.tulibun.app.ui.theme.PureWhite
import com.tulibun.app.ui.theme.SoftPinkTint

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun NumberPad(onDigit: (String) -> Unit, onDelete: () -> Unit, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("000", "0", ""))
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimensions.dp7)) {
        keys.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimensions.dp7)) {
                row.forEachIndexed { columnIndex, key ->
                    val isDelete = rowIndex == 3 && columnIndex == 2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(Dimensions.dp40)
                            .shadow(Dimensions.dp2, NumberKeyShape)
                            .background(if (isDelete) SoftPinkTint else PureWhite, NumberKeyShape)
                            .border(Dimensions.dp1, com.tulibun.app.ui.theme.DayRowBorder, NumberKeyShape)
                            .combinedClickable(
                                onClick = { if (isDelete) onDelete() else onDigit(key) },
                                onLongClick = { if (isDelete) onClear() },
                            ),
                        contentAlignment = androidx.compose.ui.Alignment.Center,
                    ) {
                        Text(if (isDelete) stringResource(R.string.delete_key_glyph) else key, color = Ink, style = NumberPadTextStyle.copy(fontSize = Dimensions.sp18))
                    }
                }
            }
        }
    }
}
