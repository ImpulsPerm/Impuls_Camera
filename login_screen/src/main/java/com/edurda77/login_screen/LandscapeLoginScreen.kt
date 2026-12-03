package com.edurda77.login_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.edurda77.resources.R
import com.edurda77.resources.theme.Typography
import com.edurda77.resources.uikit.UiTextField

@Composable
fun LandscapeLoginScreen(
    modifier: Modifier = Modifier,
    snakeBarHostState: SnackbarHostState,
    isLoading: Boolean,
    email: String,
    password: String,
    isShowPassword: Boolean,
    enableUpdate: Boolean,
    currentVersion: String?,
    releaseVersion: Double?,
    isUpdating: Boolean,
    percentUpdate: Int,
    onEvent: (LoginEvent) -> Unit,
    onClickShowPassword: () -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snakeBarHostState) },
    ) { paddings ->
        if (isLoading) {
            Box(
                modifier = modifier
                    .padding(paddings)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = modifier.size(100.dp)
                )
            }
        } else {
            Row(
                modifier = modifier
                    .padding(paddings)
                    .fillMaxSize()
                    .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    modifier = modifier
                        .fillMaxHeight(0.4f)
                        .weight(1f),
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "",
                    contentScale = ContentScale.FillHeight
                )
                Spacer(modifier = modifier.width(10.dp))
                Box(
                    modifier = modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = modifier
                            .align (alignment = Alignment.Center),
                    ) {
                        UiTextField(
                            content = email,
                            label = stringResource(id = R.string.email_required),
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onClickContent = {
                                onEvent(LoginEvent.SetEmail(it))
                            }
                        )
                        Spacer(modifier = modifier.height(10.dp))
                        UiTextField(
                            content = password,
                            label = stringResource(id = R.string.password_required),
                            keyboardType = KeyboardType.Password,
                            visualTransformation = if (isShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = if (isShowPassword) ImageVector.vectorResource(R.drawable.baseline_visibility_off_24) else ImageVector.vectorResource(
                                R.drawable.baseline_visibility_24
                            ),
                            onClickContent = {
                                onEvent(LoginEvent.SetPassword(it))
                            },
                            onClickTrailingIcon = onClickShowPassword
                        )
                        Spacer(modifier = modifier.height(15.dp))
                        Button(
                            modifier = modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                            enabled = !isUpdating,
                            onClick = {
                                onEvent(LoginEvent.OnLogin)
                            }) {
                            Text(
                                text = stringResource(id = R.string.enter),
                                style = Typography.bodyLarge,
                            )
                        }
                    }
                    Column(
                        modifier = modifier
                            .align (alignment = Alignment.BottomCenter),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        currentVersion?.let {
                            Text(
                                modifier = modifier,
                                text = "${stringResource(R.string.current_version)}: $it",
                                style = Typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = modifier.height(10.dp))
                        }
                        if (enableUpdate) {
                            Text(
                                modifier = modifier,
                                text = "${stringResource(R.string.access_update)}: $releaseVersion",
                                style = Typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            OutlinedButton  (
                                modifier = modifier.fillMaxWidth(0.5f),
                                onClick = { onEvent(LoginEvent.OnUpdateApp) }
                            ) {
                                if (isUpdating) {
                                    Text(
                                        modifier = modifier,
                                        text = "$percentUpdate%",
                                        style = Typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                } else  {
                                    Text(
                                        modifier = modifier,
                                        text = stringResource(R.string.is_update),
                                        style = Typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                        }
                    }
                }
            }
        }
    }
}