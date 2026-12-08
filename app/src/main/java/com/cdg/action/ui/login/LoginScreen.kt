package com.cdg.action.ui.login

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.cdg.action.R
import com.cdg.action.ui.theme.ActionTheme

@Composable
fun LoginScreen() {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }
    var showUnavailable by remember { mutableStateOf(false) }
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val emailError = when {
        email.isBlank() -> R.string.login_email_required
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.login_email_invalid
        else -> null
    }
    val visibleEmailError = emailError.takeIf { showErrors }
    val showPasswordError = showErrors && password.isEmpty()

    fun submit() {
        showErrors = true
        when {
            emailError != null -> emailFocus.requestFocus()
            password.isEmpty() -> passwordFocus.requestFocus()
            else -> {
                focusManager.clearFocus()
                passwordVisible = false
                showUnavailable = true
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(modifier = Modifier.widthIn(max = 416.dp).fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.login_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(32.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        showUnavailable = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(emailFocus)
                        .semantics { contentType = ContentType.EmailAddress },
                    label = { Text(stringResource(R.string.login_email)) },
                    singleLine = true,
                    isError = visibleEmailError != null,
                    supportingText = if (visibleEmailError != null) {
                        { Text(stringResource(visibleEmailError)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() })
                )
                Spacer(Modifier.height(12.dp))

                val visibilityDescription = stringResource(
                    if (passwordVisible) R.string.login_hide_password_description
                    else R.string.login_show_password_description
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        showUnavailable = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(passwordFocus)
                        .semantics { contentType = ContentType.Password },
                    label = { Text(stringResource(R.string.login_password)) },
                    singleLine = true,
                    isError = showPasswordError,
                    supportingText = if (showPasswordError) {
                        { Text(stringResource(R.string.login_password_required)) }
                    } else null,
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.semantics {
                                contentDescription = visibilityDescription
                            }
                        ) {
                            Text(
                                stringResource(
                                    if (passwordVisible) R.string.login_hide_password
                                    else R.string.login_show_password
                                )
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() })
                )
                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = ::submit,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.login_submit))
                }

                if (showUnavailable) {
                    Text(
                        text = stringResource(R.string.login_unavailable),
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun LoginScreenPreview() {
    ActionTheme(dynamicColor = false) {
        LoginScreen()
    }
}
