package com.orgoneet.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.orgoneet.app.data.auth.SessionManager
import com.orgoneet.app.data.local.*
import com.orgoneet.app.data.repository.AuthResult
import com.orgoneet.app.data.repository.OrgoRepository
import com.orgoneet.app.ui.admin.*
import com.orgoneet.app.ui.auth.AuthScreen
import com.orgoneet.app.ui.components.BenzeneLogo
import com.orgoneet.app.ui.profile.ProfileScreen
import com.orgoneet.app.ui.student.*
import com.orgoneet.app.ui.theme.AdminSlate
import kotlinx.coroutines.launch

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private object Routes {
    // Student
    const val S_HOME = "s_home"
    const val S_CHAPTERS = "s_chapters"
    const val S_REACTIONS = "s_reactions"
    const val S_PROGRESS = "s_progress"
    const val S_PROFILE = "s_profile"
    const val S_CHAPTER_DETAIL = "s_chapter/{chapterId}"
    const val S_LECTURE = "s_lecture/{lectureId}"
    const val S_ANNOUNCEMENTS = "s_announcements"

    // Admin
    const val A_DASHBOARD = "a_dashboard"
    const val A_CURRICULUM = "a_curriculum"
    const val A_CHAPTER_EDITOR = "a_chapter/{chapterId}"
    const val A_REACTIONS = "a_reactions"
    const val A_ANNOUNCEMENTS = "a_announcements"
    const val A_STUDENTS = "a_students"
    const val A_PROFILE = "a_profile"
    const val A_PREVIEW_LECTURE = "a_preview_lecture/{lectureId}"

    fun studentChapter(id: Long) = "s_chapter/$id"
    fun studentLecture(id: Long) = "s_lecture/$id"
    fun adminChapter(id: Long) = "a_chapter/$id"
    fun adminPreviewLecture(id: Long) = "a_preview_lecture/$id"
}

@Composable
fun OrgoNeetRoot(
    repository: OrgoRepository,
    sessionManager: SessionManager
) {
    val session by sessionManager.session.collectAsState()
    var isSeeding by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        repository.ensureSeeded()
        isSeeding = false
    }

    if (isSeeding) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BenzeneLogo(size = 64.dp)
                Text("OrgoNEET", style = MaterialTheme.typography.headlineMedium)
                CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
            }
        }
        return
    }

    val userId = session.userId
    if (userId == null) {
        AuthScreen(
            repository = repository,
            onAuthenticated = { user -> sessionManager.setLoggedInUser(user.id) }
        )
        return
    }

    val currentUser by repository.observeUser(userId).collectAsState(initial = null)
    if (currentUser == null) {
        // User deleted or still loading
        LaunchedEffect(userId) {
            kotlinx.coroutines.delay(500)
            if (currentUser == null) sessionManager.logout()
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val user = currentUser!!
    var adminPreviewingStudent by remember(user.id) { mutableStateOf(false) }

    val showAdminUi = user.role == UserRoles.ADMIN && !adminPreviewingStudent

    if (showAdminUi) {
        AdminShell(
            adminUser = user,
            repository = repository,
            isDarkMode = session.isDarkMode,
            onToggleDarkMode = { sessionManager.setDarkMode(it) },
            onPreviewStudentView = { adminPreviewingStudent = true },
            onLogout = {
                adminPreviewingStudent = false
                sessionManager.logout()
            }
        )
    } else {
        StudentShell(
            user = user,
            repository = repository,
            isDarkMode = session.isDarkMode,
            isAdminPreview = user.role == UserRoles.ADMIN && adminPreviewingStudent,
            onExitAdminPreview = { adminPreviewingStudent = false },
            onToggleDarkMode = { sessionManager.setDarkMode(it) },
            onResetProgress = {
                scope.launch { repository.resetUserProgress(user.id) }
            },
            onLogout = {
                adminPreviewingStudent = false
                sessionManager.logout()
            }
        )
    }
}

@Composable
private fun StudentShell(
    user: UserEntity,
    repository: OrgoRepository,
    isDarkMode: Boolean,
    isAdminPreview: Boolean,
    onExitAdminPreview: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val scope = rememberCoroutineScope()

    val chapters by repository.observePublishedChapters().collectAsState(initial = emptyList())
    val lectures by repository.observePublishedLectures().collectAsState(initial = emptyList())
    val reactions by repository.observePublishedReactions().collectAsState(initial = emptyList())
    val announcements by repository.observeAnnouncements().collectAsState(initial = emptyList())
    val lessonProgress by repository.observeLessonProgress(user.id).collectAsState(initial = emptyList())
    val flashcardProgress by repository.observeFlashcardProgress(user.id).collectAsState(initial = emptyList())
    val bookmarks by repository.observeBookmarks(user.id).collectAsState(initial = emptyList())
    val announcementReads by repository.observeAnnouncementReads(user.id).collectAsState(initial = emptyList())

    val readAnnouncementIds = remember(announcementReads) { announcementReads.map { it.announcementId }.toSet() }
    val bookmarkedLectureIds = remember(bookmarks) {
        bookmarks.filter { it.itemType == BookmarkTypes.LECTURE }.map { it.itemId }.toSet()
    }
    val bookmarkedReactionIds = remember(bookmarks) {
        bookmarks.filter { it.itemType == BookmarkTypes.REACTION }.map { it.itemId }.toSet()
    }

    val tabs = remember {
        listOf(
            NavTab(Routes.S_HOME, "Home", Icons.Rounded.Home),
            NavTab(Routes.S_CHAPTERS, "Syllabus", Icons.AutoMirrored.Rounded.MenuBook),
            NavTab(Routes.S_REACTIONS, "Reactions", Icons.Rounded.Science),
            NavTab(Routes.S_PROGRESS, "Progress", Icons.Rounded.Bookmarks),
            NavTab(Routes.S_PROFILE, "Profile", Icons.Rounded.Person)
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = if (showBottomBar) ScaffoldDefaults.contentWindowInsets else WindowInsets(0),
        topBar = {
            if (isAdminPreview && showBottomBar) {
                Surface(color = AdminSlate, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Previewing Student View",
                            style = MaterialTheme.typography.labelMedium,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                        TextButton(
                            onClick = onExitAdminPreview,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                "Back to Admin",
                                color = androidx.compose.ui.graphics.Color(0xFF7DD3FC),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.S_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.S_HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .then(if (!isAdminPreview && showBottomBar) Modifier else Modifier)
        ) {
            composable(Routes.S_HOME) {
                StudentHomeScreen(
                    user = user,
                    chapters = chapters,
                    lectures = lectures,
                    reactions = reactions,
                    announcements = announcements,
                    lessonProgress = lessonProgress,
                    flashcardProgress = flashcardProgress,
                    bookmarks = bookmarks,
                    readAnnouncementIds = readAnnouncementIds,
                    onOpenChapter = { navController.navigate(Routes.studentChapter(it)) },
                    onOpenLecture = { navController.navigate(Routes.studentLecture(it)) },
                    onOpenReactions = {
                        navController.navigate(Routes.S_REACTIONS) {
                            popUpTo(Routes.S_HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenAnnouncements = { navController.navigate(Routes.S_ANNOUNCEMENTS) },
                    onOpenProgress = {
                        navController.navigate(Routes.S_PROGRESS) {
                            popUpTo(Routes.S_HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenAllChapters = {
                        navController.navigate(Routes.S_CHAPTERS) {
                            popUpTo(Routes.S_HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Routes.S_CHAPTERS) {
                ChaptersScreen(
                    chapters = chapters,
                    lectures = lectures,
                    lessonProgress = lessonProgress,
                    onOpenChapter = { navController.navigate(Routes.studentChapter(it)) }
                )
            }

            composable(
                route = Routes.S_CHAPTER_DETAIL,
                arguments = listOf(navArgument("chapterId") { type = NavType.LongType })
            ) { entry ->
                val chapterId = entry.arguments?.getLong("chapterId") ?: 0L
                val chapter = chapters.firstOrNull { it.id == chapterId }
                val chLectures = lectures.filter { it.chapterId == chapterId }
                ChapterDetailScreen(
                    chapter = chapter,
                    lectures = chLectures,
                    lessonProgress = lessonProgress,
                    bookmarkedLectureIds = bookmarkedLectureIds,
                    onBack = { navController.popBackStack() },
                    onOpenLecture = { navController.navigate(Routes.studentLecture(it)) },
                    onToggleBookmark = { lecId, bookmarked ->
                        scope.launch {
                            repository.toggleBookmark(user.id, BookmarkTypes.LECTURE, lecId, bookmarked)
                        }
                    }
                )
            }

            composable(
                route = Routes.S_LECTURE,
                arguments = listOf(navArgument("lectureId") { type = NavType.LongType })
            ) { entry ->
                val lectureId = entry.arguments?.getLong("lectureId") ?: 0L
                val lecture = lectures.firstOrNull { it.id == lectureId }
                val chapter = lecture?.let { l -> chapters.firstOrNull { it.id == l.chapterId } }
                val sameChapter = lecture?.let { l -> lectures.filter { it.chapterId == l.chapterId } }.orEmpty()
                val idx = sameChapter.indexOfFirst { it.id == lectureId }
                val nextLecture = if (idx >= 0 && idx < sameChapter.lastIndex) sameChapter[idx + 1] else null
                val isCompleted = lessonProgress.any { it.lectureId == lectureId && it.isCompleted }
                val isBookmarked = lectureId in bookmarkedLectureIds

                LecturePlayerScreen(
                    lecture = lecture,
                    chapter = chapter,
                    isCompleted = isCompleted,
                    isBookmarked = isBookmarked,
                    nextLecture = nextLecture,
                    onBack = { navController.popBackStack() },
                    onToggleCompleted = {
                        scope.launch { repository.toggleLectureCompleted(user.id, lectureId) }
                    },
                    onToggleBookmark = {
                        scope.launch {
                            repository.toggleBookmark(user.id, BookmarkTypes.LECTURE, lectureId, isBookmarked)
                        }
                    },
                    onOpenNext = { nextId ->
                        navController.navigate(Routes.studentLecture(nextId)) {
                            popUpTo(Routes.S_LECTURE) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.S_REACTIONS) {
                ReactionsScreen(
                    reactions = reactions,
                    flashcardProgress = flashcardProgress,
                    bookmarkedIds = bookmarkedReactionIds,
                    onMarkCard = { cardId, status ->
                        scope.launch { repository.markFlashcard(user.id, cardId, status) }
                    },
                    onToggleBookmark = { cardId, bookmarked ->
                        scope.launch {
                            repository.toggleBookmark(user.id, BookmarkTypes.REACTION, cardId, bookmarked)
                        }
                    }
                )
            }

            composable(Routes.S_PROGRESS) {
                ProgressBookmarksScreen(
                    chapters = chapters,
                    lectures = lectures,
                    reactions = reactions,
                    lessonProgress = lessonProgress,
                    flashcardProgress = flashcardProgress,
                    bookmarks = bookmarks,
                    onOpenLecture = { navController.navigate(Routes.studentLecture(it)) },
                    onOpenReactions = {
                        navController.navigate(Routes.S_REACTIONS) {
                            popUpTo(Routes.S_HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onRemoveBookmark = { type, id ->
                        scope.launch {
                            repository.toggleBookmark(user.id, type, id, true)
                        }
                    }
                )
            }

            composable(Routes.S_ANNOUNCEMENTS) {
                AnnouncementsScreen(
                    announcements = announcements,
                    readIds = readAnnouncementIds,
                    onBack = { navController.popBackStack() },
                    onMarkRead = { annId ->
                        scope.launch { repository.markAnnouncementRead(user.id, annId) }
                    }
                )
            }

            composable(Routes.S_PROFILE) {
                ProfileScreen(
                    user = user,
                    isDarkMode = isDarkMode,
                    isAdminViewingStudent = isAdminPreview,
                    onToggleDarkMode = onToggleDarkMode,
                    onTogglePreviewMode = if (user.role == UserRoles.ADMIN) onExitAdminPreview else null,
                    onResetProgress = onResetProgress,
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
private fun AdminShell(
    adminUser: UserEntity,
    repository: OrgoRepository,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onPreviewStudentView: () -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val chapters by repository.observeAllChapters().collectAsState(initial = emptyList())
    val lectures by repository.observeAllLectures().collectAsState(initial = emptyList())
    val reactions by repository.observeAllReactions().collectAsState(initial = emptyList())
    val announcements by repository.observeAnnouncements().collectAsState(initial = emptyList())
    val users by repository.observeAllUsers().collectAsState(initial = emptyList())
    val allLessonProgress by repository.observeAllLessonProgress().collectAsState(initial = emptyList())
    val allFlashcardProgress by repository.observeAllFlashcardProgress().collectAsState(initial = emptyList())

    val tabs = remember {
        listOf(
            NavTab(Routes.A_DASHBOARD, "Overview", Icons.Rounded.Dashboard),
            NavTab(Routes.A_CURRICULUM, "Courses", Icons.AutoMirrored.Rounded.LibraryBooks),
            NavTab(Routes.A_REACTIONS, "Reactions", Icons.Rounded.Science),
            NavTab(Routes.A_ANNOUNCEMENTS, "Notices", Icons.Rounded.Campaign),
            NavTab(Routes.A_STUDENTS, "Students", Icons.Rounded.Groups)
        )
    }
    val showBottomBar = tabs.any { it.route == currentRoute }

    fun toast(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    Scaffold(
        contentWindowInsets = if (showBottomBar) ScaffoldDefaults.contentWindowInsets else WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentRoute == Routes.A_DASHBOARD) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BenzeneLogo(size = 26.dp)
                            Text("OrgoNEET Admin", style = MaterialTheme.typography.titleMedium)
                        }
                        Row {
                            IconButton(onClick = { onToggleDarkMode(!isDarkMode) }) {
                                Icon(
                                    if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    "Toggle Theme"
                                )
                            }
                            IconButton(onClick = { navController.navigate(Routes.A_PROFILE) }) {
                                Icon(Icons.Rounded.ManageAccounts, "Account")
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.A_DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.A_DASHBOARD,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            composable(Routes.A_DASHBOARD) {
                AdminDashboardScreen(
                    adminUser = adminUser,
                    chapters = chapters,
                    lectures = lectures,
                    reactions = reactions,
                    announcements = announcements,
                    users = users,
                    allLessonProgress = allLessonProgress,
                    onGoCurriculum = { navController.navigate(Routes.A_CURRICULUM) },
                    onGoReactions = { navController.navigate(Routes.A_REACTIONS) },
                    onGoAnnouncements = { navController.navigate(Routes.A_ANNOUNCEMENTS) },
                    onGoStudents = { navController.navigate(Routes.A_STUDENTS) },
                    onPreviewStudentView = onPreviewStudentView
                )
            }

            composable(Routes.A_CURRICULUM) {
                AdminCurriculumScreen(
                    chapters = chapters,
                    lectures = lectures,
                    onOpenChapterEditor = { navController.navigate(Routes.adminChapter(it)) },
                    onSaveChapter = { ch ->
                        scope.launch {
                            repository.saveChapter(ch)
                            toast("Saved chapter ${ch.code}")
                        }
                    },
                    onDeleteChapter = { ch ->
                        scope.launch {
                            repository.deleteChapter(ch)
                            toast("Deleted ${ch.code}")
                        }
                    }
                )
            }

            composable(
                route = Routes.A_CHAPTER_EDITOR,
                arguments = listOf(navArgument("chapterId") { type = NavType.LongType })
            ) { entry ->
                val chapterId = entry.arguments?.getLong("chapterId") ?: 0L
                val chapter = chapters.firstOrNull { it.id == chapterId }
                val chLectures = lectures.filter { it.chapterId == chapterId }
                AdminChapterEditorScreen(
                    chapter = chapter,
                    lectures = chLectures,
                    onBack = { navController.popBackStack() },
                    onSaveLecture = { lec ->
                        scope.launch {
                            repository.saveLecture(lec)
                            toast("Saved \"${lec.title}\"")
                        }
                    },
                    onDeleteLecture = { lec ->
                        scope.launch {
                            repository.deleteLecture(lec)
                            toast("Removed module")
                        }
                    },
                    onPreviewLecture = { lecId ->
                        navController.navigate(Routes.adminPreviewLecture(lecId))
                    }
                )
            }

            composable(
                route = Routes.A_PREVIEW_LECTURE,
                arguments = listOf(navArgument("lectureId") { type = NavType.LongType })
            ) { entry ->
                val lectureId = entry.arguments?.getLong("lectureId") ?: 0L
                val lecture = lectures.firstOrNull { it.id == lectureId }
                val chapter = lecture?.let { l -> chapters.firstOrNull { it.id == l.chapterId } }
                LecturePlayerScreen(
                    lecture = lecture,
                    chapter = chapter,
                    isCompleted = false,
                    isBookmarked = false,
                    nextLecture = null,
                    onBack = { navController.popBackStack() },
                    onToggleCompleted = { toast("Preview mode — progress not saved for admin") },
                    onToggleBookmark = { toast("Preview mode") },
                    onOpenNext = {}
                )
            }

            composable(Routes.A_REACTIONS) {
                AdminReactionsScreen(
                    reactions = reactions,
                    chapters = chapters,
                    onSaveReaction = { card ->
                        scope.launch {
                            repository.saveReaction(card)
                            toast("Saved \"${card.name}\"")
                        }
                    },
                    onDeleteReaction = { card ->
                        scope.launch {
                            repository.deleteReaction(card)
                            toast("Deleted reaction card")
                        }
                    }
                )
            }

            composable(Routes.A_ANNOUNCEMENTS) {
                AdminAnnouncementsScreen(
                    adminName = adminUser.name,
                    announcements = announcements,
                    onSaveAnnouncement = { ann ->
                        scope.launch {
                            repository.saveAnnouncement(ann)
                            toast("Published announcement")
                        }
                    },
                    onDeleteAnnouncement = { ann ->
                        scope.launch {
                            repository.deleteAnnouncement(ann)
                            toast("Deleted announcement")
                        }
                    }
                )
            }

            composable(Routes.A_STUDENTS) {
                AdminStudentsScreen(
                    currentAdminId = adminUser.id,
                    users = users,
                    totalLectures = lectures.size,
                    totalReactions = reactions.size,
                    allLessonProgress = allLessonProgress,
                    allFlashcardProgress = allFlashcardProgress,
                    onToggleActive = { target ->
                        scope.launch {
                            repository.updateUser(target.copy(isActive = !target.isActive))
                            toast("${target.name} ${if (target.isActive) "disabled" else "enabled"}")
                        }
                    },
                    onResetUserProgress = { uid ->
                        scope.launch {
                            repository.resetUserProgress(uid)
                            toast("Student progress reset")
                        }
                    },
                    onCreateUser = { n, e, p, y, r ->
                        scope.launch {
                            when (val res = repository.register(n, e, p, y, r)) {
                                is AuthResult.Success -> toast("Created account for ${res.user.name}")
                                is AuthResult.Error -> toast(res.message)
                            }
                        }
                    }
                )
            }

            composable(Routes.A_PROFILE) {
                ProfileScreen(
                    user = adminUser,
                    isDarkMode = isDarkMode,
                    isAdminViewingStudent = false,
                    onToggleDarkMode = onToggleDarkMode,
                    onTogglePreviewMode = onPreviewStudentView,
                    onResetProgress = {
                        scope.launch {
                            repository.resetUserProgress(adminUser.id)
                            toast("Progress cleared")
                        }
                    },
                    onLogout = onLogout
                )
            }
        }
    }
}
