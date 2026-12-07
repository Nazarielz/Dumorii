package com.kelompoklima.dumorii.ui.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.kelompoklima.dumorii.ui.theme.*

// ---------------------------------------------------------------------------
// Dialog Edit Profil
// ---------------------------------------------------------------------------

@Composable
fun EditProfileDialog(
    initialName: String,
    initialEmail: String,
    photoModel: Any?,
    onChangePhoto: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String) -> Unit,
) {
    // Menyimpan sementara perubahan nama panggilan; email tetap terkunci sesuai akun
    var nameInput by rememberSaveable { mutableStateOf(initialName) }
    val emailInput = initialEmail

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(36.dp))
                .background(ProfileCard)
                .padding(horizontal = 20.dp, vertical = 20.dp),
        ) {
            // Judul dialog dan tombol tutup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.ManageAccounts,
                    contentDescription = null,
                    tint = ProfileYellow,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Edit Profil",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(ProfileRow)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Foto profil yang dapat diganti
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Ubah Foto",
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(6.dp))
                Box(Modifier.clickable(onClick = onChangePhoto)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF5A4A4E))
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (photoModel != null) {
                            AsyncImage(
                                model = photoModel,
                                contentDescription = "Ubah foto profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Foto profil default",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 4.dp, y = 4.dp)
                            .size(20.dp)
                            .background(ProfileYellow, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = ProfileBrown,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Input nama panggilan
            EditField(
                label = "NAMA PANGGILAN",
                icon = Icons.Rounded.Badge,
                value = nameInput,
                onValueChange = { nameInput = it },
                keyboardType = KeyboardType.Text,
            )

            Spacer(Modifier.height(12.dp))

            // Email tampil terkunci (tidak dapat diubah di Edit Profil)
            LockedEmailField(
                label = "EMAIL",
                icon = Icons.Rounded.AlternateEmail,
                value = emailInput,
            )

            Spacer(Modifier.height(16.dp))

            // Tombol Batal dan Simpan perubahan profil
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .height(40.dp)
                        .clip(CircleShape)
                        .background(ProfileRow)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Batal", color = Color.White, fontFamily = RubikBold, fontSize = 13.sp)
                }

                // Tombol Simpan dengan efek "tebal" di bawah
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .padding(bottom = 3.dp),
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                            .background(ProfileYellowShadow, CircleShape)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(ProfileYellow)
                            .clickable { onSave(nameInput.trim(), emailInput.trim()) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = ProfileBrown,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Simpan",
                            color = ProfileBrown,
                            fontFamily = RubikBold,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}

// Komponen tampilan email terkunci yang tidak dapat diedit
@Composable
private fun LockedEmailField(
    label: String,
    icon: ImageVector,
    value: String,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.8f),
            fontFamily = RubikBold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 4.dp),
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ProfileRow.copy(alpha = 0.55f))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFFCDB8BA).copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = value,
                color = Color.White.copy(alpha = 0.65f),
                fontFamily = NunitoRegular,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(
                Icons.Outlined.Lock,
                contentDescription = "Email terkunci",
                tint = Color(0xFFCDB8BA).copy(alpha = 0.65f),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

// Komponen input untuk nama panggilan
@Composable
fun EditField(
    label: String,
    icon: ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Color.White,
            fontFamily = RubikBold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 4.dp),
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ProfileRow)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFFCDB8BA),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = NunitoRegular,
                    fontSize = 13.sp,
                ),
                cursorBrush = SolidColor(ProfileYellow),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Dialog Keamanan Akun
// ---------------------------------------------------------------------------

@Composable
fun SecurityDialog(
    registeredEmail: String,
    onDismiss: () -> Unit,
    onForgotPassword: () -> Unit,
    onSubmit: (current: String, new: String) -> Unit,
) {
    // State untuk kata sandi dan visibilitas setiap kolom
    var current by rememberSaveable { mutableStateOf("") }
    var newPass by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var showCurrent by rememberSaveable { mutableStateOf(false) }
    var showNew by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    // Tombol aktif jika kata sandi lama terisi, baru minimal 8 karakter, dan konfirmasi sama
    val valid = current.isNotBlank() && newPass.length >= 8 && newPass == confirm

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 14.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(36.dp))
                .background(ProfileCard)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 22.dp),
        ) {
            // Judul dialog dan tombol tutup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ProfileRow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .background(ProfileNamePill, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.Security,
                        contentDescription = null,
                        tint = ProfileYellow,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Keamanan Akun",
                        color = Color.White,
                        fontFamily = RubikBold,
                        fontSize = 20.sp,
                    )
                    Text(
                        text = "Kelola kata sandi dan keamanan akun Anda",
                        color = Color.White,
                        fontFamily = NunitoRegular,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                    )
                }

                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Menampilkan email akun yang terdaftar
            Box(Modifier.fillMaxWidth().padding(bottom = 3.dp)) {
                Box(
                    Modifier
                        .matchParentSize()
                        .offset(y = 3.dp)
                        .background(ProfileRowShadow, RoundedCornerShape(26.dp))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(ProfileRow)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(30.dp)
                            .background(ProfileIconCircle, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Email,
                            contentDescription = null,
                            tint = ProfileGold,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "EMAIL TERDAFTAR",
                            color = Color.White,
                            fontFamily = RubikBold,
                            fontSize = 9.sp,
                            letterSpacing = 0.3.sp,
                        )
                        Text(
                            text = registeredEmail,
                            color = Color.White,
                            fontFamily = RubikBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Input kata sandi saat ini
            PasswordField(
                label = "KATA SANDI SAAT INI",
                value = current,
                onValueChange = { current = it },
                placeholder = "",
                visible = showCurrent,
                onToggleVisible = { showCurrent = !showCurrent },
                imeAction = ImeAction.Next,
                trailingLabel = "Lupa Kata Sandi?",
                onTrailingLabelClick = onForgotPassword,
            )

            Spacer(Modifier.height(12.dp))

            // Input kata sandi baru
            PasswordField(
                label = "KATA SANDI BARU",
                value = newPass,
                onValueChange = { newPass = it },
                placeholder = "Minimal 8 karakter",
                visible = showNew,
                onToggleVisible = { showNew = !showNew },
                imeAction = ImeAction.Next,
            )

            Spacer(Modifier.height(12.dp))

            // Konfirmasi kata sandi baru
            PasswordField(
                label = "KONFIRMASI KATA SANDI BARU",
                value = confirm,
                onValueChange = { confirm = it },
                placeholder = "Ulangi kata sandi baru",
                visible = showConfirm,
                onToggleVisible = { showConfirm = !showConfirm },
                imeAction = ImeAction.Done,
            )

            Spacer(Modifier.height(22.dp))

            // Tombol Batal dan Perbarui Kata Sandi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 3.dp),
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                            .background(ProfileRowShadow, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(ProfileRow)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Batal", color = Color.White, fontFamily = RubikBold, fontSize = 14.sp)
                    }
                }

                // Tombol perbarui hanya aktif jika semua syarat terpenuhi
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (valid) 1f else 0.5f)
                        .padding(bottom = 3.dp),
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                            .background(ProfileYellowShadow, CircleShape)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(ProfileYellow)
                            .clickable(enabled = valid) { onSubmit(current, newPass) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.LockReset,
                            contentDescription = null,
                            tint = ProfileBrown,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Perbarui Kata Sandi",
                            color = ProfileBrown,
                            fontFamily = RubikBold,
                            fontSize = 14.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

// Kolom kata sandi dengan tombol untuk menampilkan atau menyembunyikan isinya
@Composable
fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    imeAction: ImeAction,
    trailingLabel: String? = null,
    onTrailingLabelClick: () -> Unit = {},
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = label,
                color = Color.White,
                fontFamily = RubikBold,
                fontSize = 9.sp,
                letterSpacing = 0.3.sp,
            )
            if (trailingLabel != null) {
                Text(
                    text = trailingLabel,
                    color = Color.White,
                    fontFamily = RubikBold,
                    fontSize = 9.sp,
                    modifier = Modifier.clickable(onClick = onTrailingLabelClick),
                )
            }
        }

        Spacer(Modifier.height(5.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(ProfileRow)
                .padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Input kata sandi dengan mode tersembunyi atau terlihat
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontFamily = NunitoRegular,
                    fontSize = 16.sp,
                ),
                cursorBrush = SolidColor(ProfileYellow),
                visualTransformation = if (visible) VisualTransformation.None
                else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = imeAction,
                ),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                color = ProfilePlaceholder,
                                fontFamily = NunitoRegular,
                                fontSize = 16.sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            // Tombol mata untuk mengubah visibilitas kata sandi
            Box(
                Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleVisible),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.Visibility
                    else Icons.Outlined.VisibilityOff,
                    contentDescription = if (visible) "Sembunyikan kata sandi"
                    else "Tampilkan kata sandi",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}