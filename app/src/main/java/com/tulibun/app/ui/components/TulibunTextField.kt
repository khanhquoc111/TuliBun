package com.tulibun.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.tulibun.app.R
import com.tulibun.app.ui.theme.Border
import com.tulibun.app.ui.theme.DeepPink
import com.tulibun.app.ui.theme.ErrorRed
import com.tulibun.app.ui.theme.Ink
import com.tulibun.app.ui.theme.InkSoft
import com.tulibun.app.ui.theme.MilkWhite
import com.tulibun.app.ui.theme.Dimensions

@Composable
fun TulibunTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorText: String? = null,
    moneySuffix: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = errorText?.let { message -> @Composable { Text(message) } },
        trailingIcon = if (moneySuffix) ({ Text(stringResource(R.string.money_suffix), color = InkSoft) }) else null,
        shape = RoundedCornerShape(Dimensions.dp16),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
            focusedContainerColor = MilkWhite,
            unfocusedContainerColor = MilkWhite,
            focusedBorderColor = if (isError) ErrorRed else DeepPink,
            unfocusedBorderColor = if (isError) ErrorRed else Border,
            errorBorderColor = ErrorRed,
            focusedLabelColor = if (isError) ErrorRed else DeepPink,
            unfocusedLabelColor = InkSoft,
            errorLabelColor = ErrorRed,
            cursorColor = DeepPink,
        ),
    )
}
