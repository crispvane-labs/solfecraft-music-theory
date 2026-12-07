package au.curatedtech.musictheorymaster.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Piano
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

enum class CadenceDestination(
    val route: String,
    val label: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Path(
        route = "path",
        label = "Path",
        title = "Today & Learning Path",
        icon = Icons.Outlined.Explore,
        selectedIcon = Icons.Filled.Explore,
    ),
    Lesson(
        route = "lesson",
        label = "Lesson",
        title = "Interactive Scale Lesson",
        icon = Icons.Outlined.Piano,
        selectedIcon = Icons.Filled.Piano,
    ),
    Harmony(
        route = "harmony",
        label = "Harmony",
        title = "Chord & Ear Lab",
        icon = Icons.Outlined.GraphicEq,
        selectedIcon = Icons.Filled.GraphicEq,
    ),
    Tools(
        route = "tools",
        label = "Tools",
        title = "Circle of Fifths & Tools",
        icon = Icons.Outlined.DonutLarge,
        selectedIcon = Icons.Filled.DonutLarge,
    ),
    Search(
        route = "search",
        label = "Search",
        title = "Master Search & Pinned Features",
        icon = Icons.Outlined.Search,
        selectedIcon = Icons.Filled.Search,
    ),
}
