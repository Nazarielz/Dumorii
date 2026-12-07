package com.kelompoklima.dumorii.navigation

import android.widget.Toast
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kelompoklima.dumorii.R
import com.kelompoklima.dumorii.ui.auth.AuthViewModel
import com.kelompoklima.dumorii.ui.auth.LoginScreen
import com.kelompoklima.dumorii.ui.auth.RegisterScreen
import com.kelompoklima.dumorii.ui.auth.SessionManager
import com.kelompoklima.dumorii.ui.components.HomeTab
import com.kelompoklima.dumorii.ui.components.MapBackground
import com.kelompoklima.dumorii.ui.games.CpuChipIllustration
import com.kelompoklima.dumorii.ui.games.GameAudioManager
import com.kelompoklima.dumorii.ui.games.GameFillScreen
import com.kelompoklima.dumorii.ui.games.GamePickScreen
import com.kelompoklima.dumorii.ui.games.GameScreen
import com.kelompoklima.dumorii.ui.games.GameTypeScreen
import com.kelompoklima.dumorii.ui.home.DumoriiViewModel
import com.kelompoklima.dumorii.ui.home.HomeScreen
import com.kelompoklima.dumorii.ui.home.LevelState
import com.kelompoklima.dumorii.ui.home.MateriScreen
import com.kelompoklima.dumorii.ui.home.ProfileScreen
import com.kelompoklima.dumorii.ui.home.TersimpanScreen
import com.kelompoklima.dumorii.ui.materi.BabScreen
import com.kelompoklima.dumorii.ui.profil.CreditLicenseScreen
import com.kelompoklima.dumorii.ui.splash.SplashScreen
import com.kelompoklima.dumorii.ui.theme.NunitoRegular
import com.kelompoklima.dumorii.ui.theme.ProfileYellow

// Mengatur navigasi dan alur utama aplikasi.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val dumoriiViewModel: DumoriiViewModel = viewModel(factory = DumoriiViewModel.Factory)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sessionManager = remember { SessionManager(context) }

    // Mengelola musik dan efek suara game.
    val audioManager = remember { GameAudioManager(context) }

    // Memantau layar aktif untuk mengatur musik game.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val gameRoutes = remember { setOf("game", "game_fill", "game_type", "game_pick") }
    val isInGame = currentRoute in gameRoutes

    LaunchedEffect(isInGame, dumoriiViewModel.soundEnabled) {
        audioManager.setSoundEnabled(dumoriiViewModel.soundEnabled)
        if (isInGame && dumoriiViewModel.soundEnabled) {
            audioManager.startBgm()
        } else {
            audioManager.stopBgm()
        }
    }

    // Mengatur audio sesuai siklus hidup aplikasi.
    DisposableEffect(lifecycleOwner, isInGame, dumoriiViewModel.soundEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> audioManager.pauseBgm()
                Lifecycle.Event.ON_RESUME -> {
                    if (isInGame && dumoriiViewModel.soundEnabled) {
                        audioManager.startBgm()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(Unit) {
        onDispose { audioManager.release() }
    }

    NavHost(
        navController = navController,
        startDestination = "splash_logo"
    ) {

        // ----- Splash Screen -----
        composable("splash_logo") {
            SplashScreen(
                onFinished = {
                    val savedUser = sessionManager.getSavedUser()
                    if (savedUser != null && savedUser.id != null) {
                        authViewModel.restoreSession(savedUser)
                        val cachedLevels = sessionManager.getLevelStatuses(savedUser.id)
                        dumoriiViewModel.loadUserData(
                            userId = savedUser.id,
                            cachedStatuses = cachedLevels,
                            onLevelsSynced = { latestStatuses ->
                                sessionManager.saveLevelStatuses(savedUser.id, latestStatuses)
                            }
                        )
                        navController.navigate("home") {
                            popUpTo("splash_logo") { inclusive = true }
                        }
                    } else {
                        navController.navigate("login") {
                            popUpTo("splash_logo") { inclusive = true }
                        }
                    }
                }
            )
        }

        // ----- Login -----
        composable(
            route = "login",
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(350)
                )
            }
        ) {
            LoginScreen(
                onLogin = { userInput, password ->
                    authViewModel.login(
                        userInput = userInput,
                        password = password,
                        onSuccess = { user ->
                            sessionManager.saveUser(user)
                            user.id?.let { uid ->
                                val cachedLevels = sessionManager.getLevelStatuses(uid)
                                dumoriiViewModel.loadUserData(
                                    userId = uid,
                                    cachedStatuses = cachedLevels,
                                    onLevelsSynced = { latestStatuses ->
                                        sessionManager.saveLevelStatuses(uid, latestStatuses)
                                    }
                                )
                            }
                            Toast.makeText(
                                context,
                                "Selamat datang, ${user.displayName ?: user.username}!",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onError = { errorMsg ->
                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onRegister = { navController.navigate("register") }
            )
        }

        // ----- Register -----
        composable(
            route = "register",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(350)
                )
            }
        ) {
            RegisterScreen(
                isLoading = authViewModel.isLoading,
                onRegister = { email, name, password, confirmPassword ->
                    authViewModel.register(
                        email = email,
                        name = name,
                        password = password,
                        confirmPassword = confirmPassword,
                        onSuccess = {
                            Toast.makeText(
                                context,
                                "Pendaftaran berhasil! Silakan masuk.",
                                Toast.LENGTH_SHORT
                            ).show()
                            navController.popBackStack()
                        },
                        onError = { errorMsg ->
                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            )
        }

        // ----- Tab: Beranda -----
        composable(
            route = "home",
            enterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(180)) },
        ) {
            Crossfade(
                targetState = dumoriiViewModel.isInitialLoading,
                animationSpec = tween(250),
                label = "home_loading"
            ) { loading ->
                if (loading) {
                    DumoriiLoadingView()
                } else {
                    HomeScreen(
                        levels = dumoriiViewModel.getUiLevels(),
                        onLevelClick = { level ->
                            if (level.state != LevelState.Locked) {
                                dumoriiViewModel.startLevel(level.id)
                                navController.navigate("game")
                            }
                        },
                        onTabSelected = { navController.navigateToTab(it) }
                    )
                }
            }
        }

        // ----- Tab: Materi -----
        composable(
            route = "materi",
            enterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(180)) },
        ) {
            Crossfade(
                targetState = dumoriiViewModel.isInitialLoading,
                animationSpec = tween(250),
                label = "materi_loading"
            ) { loading ->
                if (loading) {
                    DumoriiLoadingView()
                } else {
                    MateriScreen(
                        babs = dumoriiViewModel.getUiBabs(),
                        progress = dumoriiViewModel.getMateriProgress(),
                        onBabClick = { bab ->
                            navController.navigate("bab/${bab.number}")
                        },
                        onBookmarkToggle = { bab, isBookmarked ->
                            dumoriiViewModel.toggleBookmark(bab.id, isBookmarked)
                        },
                        onTabSelected = { navController.navigateToTab(it) }
                    )
                }
            }
        }

        // ----- Detail Bab -----
        composable(
            route = "bab/{babId}",
            arguments = listOf(navArgument("babId") { type = NavType.IntType }),
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            },
        ) { entry ->
            val babNumber = entry.arguments?.getInt("babId") ?: 1
            val materiBab = dumoriiViewModel.getMateriBab(babNumber)
            val uiBab = dumoriiViewModel.getUiBabs().firstOrNull { it.number == babNumber }
            val currentPhotoUrl = authViewModel.currentUser?.photoUrl

            BabScreen(
                bab = materiBab,
                photoModel = currentPhotoUrl,
                initialBookmarked = uiBab?.bookmarked ?: false,
                onBack = { navController.popBackStack() },
                onBookmarkChange = { isBookmarked ->
                    uiBab?.let { dumoriiViewModel.toggleBookmark(it.id, isBookmarked) }
                },
                onBabCompleted = {
                    dumoriiViewModel.completeBab(babNumber)
                    Toast.makeText(
                        context,
                        "Bab $babNumber selesai! Bab berikutnya terbuka.",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onAvatarClick = { navController.navigateToTab(HomeTab.Profil) },
                onTabSelected = { navController.navigateToTab(it) },
            )
        }

        // ----- Tab: Profil -----
        composable(
            route = "profile",
            enterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(180)) },
        ) {
            val user = authViewModel.currentUser
            val uiBabs = dumoriiViewModel.getUiBabs()

            ProfileScreen(
                name = user?.displayName ?: user?.username ?: "Pengguna Dumorii",
                username = user?.username ?: "octobyte_id",
                email = user?.email ?: "",
                registeredEmail = user?.email ?: "",
                photoModel = user?.photoUrl,
                soundEnabled = dumoriiViewModel.soundEnabled,
                pinnedCount = uiBabs.count { it.bookmarked },
                onPhotoPicked = { uri ->
                    val savedPath = sessionManager.saveProfilePhotoFromUri(context, uri)
                    if (savedPath != null) {
                        authViewModel.updatePhoto(
                            newPhotoPath = savedPath,
                            onSuccess = {
                                authViewModel.currentUser?.let { sessionManager.saveUser(it) }
                                Toast.makeText(
                                    context,
                                    "Foto profil diperbarui!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onError = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                },
                onSoundChange = { enabled ->
                    dumoriiViewModel.soundEnabled = enabled
                },
                onInfoCreditClick = {
                    navController.navigate("credit_license")
                },
                onEditProfile = { newName, newEmail ->
                    authViewModel.updateProfile(
                        newDisplayName = newName,
                        newEmail = newEmail,
                        onSuccess = {
                            authViewModel.currentUser?.let { sessionManager.saveUser(it) }
                            Toast.makeText(
                                context,
                                "Profil berhasil diperbarui",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onError = { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onChangePassword = { currentPwd, newPwd ->
                    authViewModel.changePassword(
                        currentPassword = currentPwd,
                        newPassword = newPwd,
                        onSuccess = {
                            authViewModel.currentUser?.let { sessionManager.saveUser(it) }
                            Toast.makeText(
                                context,
                                "Password berhasil diubah",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onError = { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onSavedClick = { navController.navigate("tersimpan") },
                onLogout = {
                    sessionManager.clearSession()
                    authViewModel.logout()
                    dumoriiViewModel.clearData()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onTabSelected = { navController.navigateToTab(it) }
            )
        }

        // ----- Kredit & Lisensi -----
        composable(
            route = "credit_license",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            },
        ) {
            CreditLicenseScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ----- Daftar Bab Tersimpan -----
        composable(
            route = "tersimpan",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            },
        ) {
            val savedBabs = dumoriiViewModel.getUiBabs().filter { it.bookmarked }

            TersimpanScreen(
                babs = savedBabs,
                onBack = { navController.popBackStack() },
                onBabClick = { bab ->
                    navController.navigate("bab/${bab.number}")
                },
                onUnsave = { bab ->
                    dumoriiViewModel.toggleBookmark(bab.id, false)
                },
                onTabSelected = { navController.navigateToTab(it) },
            )
        }

        // ------------------------------------------------------------------
        // ALUR GAME (PROGRES 0% -> 25% -> 50% -> 75% -> 100%)
        // ------------------------------------------------------------------

        // ----- Soal 1: Susun Kata -----
        composable(
            route = "game",
            enterTransition = {
                slideInVertically(tween(300)) { it } + fadeIn(tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutVertically(tween(300)) { it } + fadeOut(tween(300))
            },
        ) {
            val q = dumoriiViewModel.getQuestionForGameType("arrange")
            val parsedOptions = dumoriiViewModel.parseOptionsJson(q?.optionsJson)

            GameScreen(
                prompt = q?.prompt ?: "CPU",
                options = parsedOptions.ifEmpty {
                    listOf("Central Prosses Unit", "Center Processing Unique", "Central Processing Unit")
                },
                lives = dumoriiViewModel.lives,
                progress = dumoriiViewModel.gameProgress,
                onClose = { navController.popBackStack("home", inclusive = false) },
                onCheck = { answer ->
                    val correct = dumoriiViewModel.verifyAnswer(
                        userAnswer = answer,
                        correctAnswer = q?.correctAnswer ?: "Central Processing Unit"
                    )
                    if (correct) {
                        audioManager.playCorrect()
                        dumoriiViewModel.advanceGameProgress(0.25f)
                        navController.navigate("game_fill") {
                            popUpTo("game") { inclusive = true }
                        }
                    } else if (dumoriiViewModel.lives <= 0) {
                        audioManager.stopBgm()
                        audioManager.playLose()
                        Toast.makeText(context, "Nyawa habis! Kembali ke beranda.", Toast.LENGTH_SHORT).show()
                        navController.popBackStack("home", inclusive = false)
                    } else {
                        audioManager.playWrong()
                        Toast.makeText(
                            context,
                            "Jawaban salah! Sisa nyawa: ${dumoriiViewModel.lives}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
            )
        }

        // ----- Soal 2: Lengkapi Kalimat -----
        composable(
            route = "game_fill",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutVertically(tween(300)) { it } + fadeOut(tween(300))
            },
        ) {
            val q = dumoriiViewModel.getQuestionForGameType("fill")
            val parsedOptions = dumoriiViewModel.parseOptionsJson(q?.optionsJson)
            val rawPrompt = q?.prompt ?: "Ini adalah ___."
            val before = rawPrompt.substringBefore("___").trim().ifEmpty { "Ini adalah" }
            val after = if ("___" in rawPrompt) rawPrompt.substringAfter("___").trim() else "."
            val imageKey = q?.imageUrl ?: q?.correctAnswer ?: "cpu"

            GameFillScreen(
                sentenceBefore = before,
                sentenceAfter = after,
                options = parsedOptions.ifEmpty { listOf("Mouse", "RAM", "ROM", "CPU") },
                lives = dumoriiViewModel.lives,
                progress = dumoriiViewModel.gameProgress,
                illustration = {
                    if ("cpu" in imageKey.lowercase()) {
                        CpuChipIllustration()
                    } else {
                        Image(
                            painter = painterResource(
                                dumoriiViewModel.resolveHardwareDrawable(imageKey, R.drawable.img_cpu)
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(184.dp),
                        )
                    }
                },
                onClose = { navController.popBackStack("home", inclusive = false) },
                onCheck = { answer ->
                    val correct = dumoriiViewModel.verifyAnswer(
                        userAnswer = answer,
                        correctAnswer = q?.correctAnswer ?: "CPU"
                    )
                    if (correct) {
                        audioManager.playCorrect()
                        dumoriiViewModel.advanceGameProgress(0.50f)
                        navController.navigate("game_type") {
                            popUpTo("game_fill") { inclusive = true }
                        }
                    } else if (dumoriiViewModel.lives <= 0) {
                        audioManager.stopBgm()
                        audioManager.playLose()
                        Toast.makeText(context, "Nyawa habis! Kembali ke beranda.", Toast.LENGTH_SHORT).show()
                        navController.popBackStack("home", inclusive = false)
                    } else {
                        audioManager.playWrong()
                        Toast.makeText(
                            context,
                            "Jawaban salah! Sisa nyawa: ${dumoriiViewModel.lives}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
            )
        }

        // ----- Soal 3: Ketik Jawaban -----
        composable(
            route = "game_type",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            popExitTransition = {
                slideOutVertically(tween(300)) { it } + fadeOut(tween(300))
            },
        ) {
            val q = dumoriiViewModel.getQuestionForGameType("type")
            val imageRes = dumoriiViewModel.resolveHardwareDrawable(
                keyword = q?.imageUrl ?: q?.correctAnswer,
                fallback = R.drawable.img_ram
            )

            GameTypeScreen(
                hint = q?.prompt ?: "Benda ini berguna untuk menyimpan data sementara",
                lives = dumoriiViewModel.lives,
                progress = dumoriiViewModel.gameProgress,
                illustration = {
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(205.dp, 147.dp),
                    )
                },
                onClose = { navController.popBackStack("home", inclusive = false) },
                onCheck = { answer ->
                    val correct = dumoriiViewModel.verifyAnswer(
                        userAnswer = answer,
                        correctAnswer = q?.correctAnswer ?: "RAM"
                    )
                    if (correct) {
                        audioManager.playCorrect()
                        dumoriiViewModel.advanceGameProgress(0.75f)
                        navController.navigate("game_pick") {
                            popUpTo("game_type") { inclusive = true }
                        }
                    } else if (dumoriiViewModel.lives <= 0) {
                        audioManager.stopBgm()
                        audioManager.playLose()
                        Toast.makeText(context, "Nyawa habis! Kembali ke beranda.", Toast.LENGTH_SHORT).show()
                        navController.popBackStack("home", inclusive = false)
                    } else {
                        audioManager.playWrong()
                        Toast.makeText(
                            context,
                            "Jawaban salah! Sisa nyawa: ${dumoriiViewModel.lives}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
            )
        }

        // ----- Soal 4: Tebak Gambar -----
        composable(
            route = "game_pick",
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(350)
                )
            },
            popExitTransition = {
                slideOutVertically(tween(300)) { it } + fadeOut(tween(300))
            },
        ) {
            val q = dumoriiViewModel.getQuestionForGameType("pick")
            val pictureOptions = dumoriiViewModel.buildPictureOptions(q?.optionsJson)

            GamePickScreen(
                prompt = q?.prompt ?: "RAM",
                options = pictureOptions,
                lives = dumoriiViewModel.lives,
                progress = dumoriiViewModel.gameProgress,
                onClose = { navController.popBackStack("home", inclusive = false) },
                onCheck = { selected ->
                    val correct = dumoriiViewModel.verifyAnswer(
                        userAnswer = selected.label,
                        correctAnswer = q?.correctAnswer ?: q?.prompt ?: "RAM"
                    )
                    if (correct) {
                        dumoriiViewModel.advanceGameProgress(1.0f)
                        audioManager.stopBgm()
                        audioManager.playWin()
                        dumoriiViewModel.completeActiveLevel { updatedStatuses ->
                            authViewModel.currentUser?.id?.let { uid ->
                                sessionManager.saveLevelStatuses(uid, updatedStatuses)
                            }
                        }
                        val finishMessage = if (dumoriiViewModel.activeLevelNumber >= 5) {
                            "Selamat! Level 5 selesai! Semua level telah ditamatkan."
                        } else {
                            "Level ${dumoriiViewModel.activeLevelNumber} selesai! Level berikutnya terbuka."
                        }
                        Toast.makeText(context, finishMessage, Toast.LENGTH_SHORT).show()
                        navController.popBackStack("home", inclusive = false)
                    } else if (dumoriiViewModel.lives <= 0) {
                        audioManager.stopBgm()
                        audioManager.playLose()
                        Toast.makeText(context, "Nyawa habis! Kembali ke beranda.", Toast.LENGTH_SHORT).show()
                        navController.popBackStack("home", inclusive = false)
                    } else {
                        audioManager.playWrong()
                        Toast.makeText(
                            context,
                            "Jawaban salah! Sisa nyawa: ${dumoriiViewModel.lives}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
            )
        }
    }
}

// Menampilkan indikator saat data sedang dimuat.
@Composable
private fun DumoriiLoadingView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MapBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(
                color = ProfileYellow,
                strokeWidth = 3.dp
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Memuat data...",
                color = Color.White.copy(alpha = 0.85f),
                fontFamily = NunitoRegular,
                fontSize = 14.sp
            )
        }
    }
}

// Berpindah tab utama tanpa menumpuk halaman yang sama.
private fun NavHostController.navigateToTab(tab: HomeTab) {
    val route = when (tab) {
        HomeTab.Beranda -> "home"
        HomeTab.Materi -> "materi"
        HomeTab.Profil -> "profile"
    }

    if (currentDestination?.route == route) return
    if (currentBackStackEntry?.lifecycle?.currentState != Lifecycle.State.RESUMED) return

    navigate(route) {
        popUpTo("home") { inclusive = false }
        launchSingleTop = true
    }
}

