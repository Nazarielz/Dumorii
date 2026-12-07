package com.kelompoklima.dumorii.ui.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kelompoklima.dumorii.ui.auth.LoginScreen
import com.kelompoklima.dumorii.ui.auth.RegisterScreen
import com.kelompoklima.dumorii.ui.games.GameFillScreen
import com.kelompoklima.dumorii.ui.games.GameScreen
import com.kelompoklima.dumorii.ui.games.GameTypeScreen
import com.kelompoklima.dumorii.ui.games.GamePickScreen
import com.kelompoklima.dumorii.ui.splash.SplashScreen
import com.kelompoklima.dumorii.ui.home.HomeScreen
import com.kelompoklima.dumorii.ui.home.MateriScreen
import com.kelompoklima.dumorii.ui.home.ProfileScreen

@Preview(name = "1 - Splash", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun SplashPreview() {
    SplashScreen(onFinished = {})
}

@Preview(name = "2 - Login", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun LoginPreview() {
    LoginScreen()
}

@Preview(name = "3 - Register", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun RegisterPreview() {
    RegisterScreen()
}

@Preview(name = "4 - Home", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun HomePreview() {
    HomeScreen()
}

@Preview(name = "5 - Materi", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun MateriPreview() {
    MateriScreen()
}

@Preview(name = "6 - Profile", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun ProfilePreview() {
    ProfileScreen()
}

@Preview(name = "7 - Game_1", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GamePreview() {
    GameScreen()
}

@Preview(name = "8 - Game_2", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameFillPreview() {
    GameFillScreen()
}

@Preview(name = "9 - Game_3", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GameTypePreview() {
    GameTypeScreen()
}

@Preview(name = "10 - Game_4", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
private fun GamePickPreview() {
    GamePickScreen()
}