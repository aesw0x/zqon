package com.aeswox.zqon.ui.components

import androidx.compose.ui.graphics.vector.ImageVector
import com.aeswox.frostedjelly.core.icons.HugeIcons

object ZyqonIcons {
    val HomeFilled: ImageVector = HugeIcons.HomeFilled
    val HomeOutlined: ImageVector = HugeIcons.Home
    val WorkoutsFilled: ImageVector = ZyqonCustomIcons.WorkoutsFilled
    val WorkoutsOutlined: ImageVector = ZyqonCustomIcons.Workouts
    val StatsFilled: ImageVector = ZyqonCustomIcons.StatsFilled
    val StatsOutlined: ImageVector = ZyqonCustomIcons.Stats
    val ProfileFilled: ImageVector = ZyqonCustomIcons.ProfileFilled
    val ProfileOutlined: ImageVector = ZyqonCustomIcons.Profile
    val NutritionFilled: ImageVector = ZyqonCustomIcons.NutritionFilled
    val NutritionOutlined: ImageVector = ZyqonCustomIcons.Nutrition
    val MindfulnessFilled: ImageVector = ZyqonCustomIcons.MindfulnessFilled
    val MindfulnessOutlined: ImageVector = ZyqonCustomIcons.Mindfulness

    val ArrowBack: ImageVector = HugeIcons.ArrowBack
    val ArrowForward: ImageVector = ZyqonCustomIcons.ArrowForward
    val Close: ImageVector = ZyqonCustomIcons.Close
    val Edit: ImageVector = HugeIcons.Edit
    val Check: ImageVector = ZyqonCustomIcons.Check
    val CheckCircle: ImageVector = ZyqonCustomIcons.CheckCircle
    val RadioButtonUnchecked: ImageVector = ZyqonCustomIcons.RadioUnchecked
    val Pause: ImageVector = HugeIcons.Pause
    val SkipNext: ImageVector = HugeIcons.Next
    val Remove: ImageVector = ZyqonCustomIcons.Remove
    val Delete: ImageVector = HugeIcons.Delete
    val Search: ImageVector = HugeIcons.Search
    val BookmarkFilled: ImageVector = ZyqonCustomIcons.BookmarkFilled
    val BookmarkOutlined: ImageVector = ZyqonCustomIcons.Bookmark
    val ArrowUp: ImageVector = ZyqonCustomIcons.ArrowUp
    val ArrowDown: ImageVector = ZyqonCustomIcons.ArrowDown
    val Settings: ImageVector = HugeIcons.Settings
    val Notifications: ImageVector = ZyqonCustomIcons.Notifications
    val VolumeUp: ImageVector = ZyqonCustomIcons.VolumeUp
    val Footsteps: ImageVector = ZyqonCustomIcons.Footsteps

    val Bedtime: ImageVector = ZyqonCustomIcons.Bedtime
    val Restaurant: ImageVector = ZyqonCustomIcons.Nutrition
    val WaterDrop: ImageVector = ZyqonCustomIcons.WaterDrop
    val Spa: ImageVector = ZyqonCustomIcons.Mindfulness

    val CalendarToday: ImageVector = ZyqonCustomIcons.CalendarToday
    val CalendarMonth: ImageVector = ZyqonCustomIcons.CalendarMonth
    val ChevronRight: ImageVector = ZyqonCustomIcons.ChevronRight
    val Add: ImageVector = HugeIcons.Add
    val Play: ImageVector = HugeIcons.Play
    val Tune: ImageVector = HugeIcons.Filter
    val DirectionsRun: ImageVector = ZyqonCustomIcons.DirectionsRun
    val Flame: ImageVector = ZyqonCustomIcons.Flame
    val SelfImprovement: ImageVector = ZyqonCustomIcons.SelfImprovement
    val FitnessCenter: ImageVector = ZyqonCustomIcons.Workouts
    val AccessibilityNew: ImageVector = ZyqonCustomIcons.AccessibilityNew
    val Bolt: ImageVector = ZyqonCustomIcons.Bolt
    val Schedule: ImageVector = ZyqonCustomIcons.Schedule
    val Timer: ImageVector = HugeIcons.SleepTimer
    val Favorite: ImageVector = HugeIcons.Heart
    val Scale: ImageVector = ZyqonCustomIcons.Scale
    val LightMode: ImageVector = HugeIcons.Sun
    val DarkMode: ImageVector = HugeIcons.Moon
    val SwapHoriz: ImageVector = ZyqonCustomIcons.SwapHoriz
    val Sprint: ImageVector = ZyqonCustomIcons.Sprint

    val Barbell: ImageVector = ZyqonCustomIcons.Barbell
    val Kettlebell: ImageVector = ZyqonCustomIcons.Kettlebell
    val Cable: ImageVector = ZyqonCustomIcons.Cable
    val Machine: ImageVector = ZyqonCustomIcons.Machine
    val PullupBar: ImageVector = ZyqonCustomIcons.PullupBar
    val Core: ImageVector = ZyqonCustomIcons.Core
    val ResistanceBand: ImageVector = ZyqonCustomIcons.ResistanceBand
    val MedicineBall: ImageVector = ZyqonCustomIcons.MedicineBall
    val BoxingGlove: ImageVector = ZyqonCustomIcons.BoxingGlove
    val PunchingBag: ImageVector = ZyqonCustomIcons.PunchingBag
    val JumpRope: ImageVector = ZyqonCustomIcons.JumpRope
    val Bike: ImageVector = ZyqonCustomIcons.Bike
    val Swim: ImageVector = ZyqonCustomIcons.Swim
    val MartialArts: ImageVector = ZyqonCustomIcons.MartialArts
    val Grappling: ImageVector = ZyqonCustomIcons.Grappling
    val MartialWeapons: ImageVector = ZyqonCustomIcons.MartialWeapons
    val BarcodeScanner: ImageVector = ZyqonCustomIcons.Barcode
    val BodyMap: ImageVector = ZyqonCustomIcons.BodyMap
    val Cube3D: ImageVector = ZyqonCustomIcons.Cube3D
    val Share: ImageVector = ZyqonCustomIcons.Share

    fun iconForKey(key: String): ImageVector = when (key) {
        "barbell" -> Barbell
        "kettlebell" -> Kettlebell
        "cable" -> Cable
        "machine" -> Machine
        "pullup_bar" -> PullupBar
        "core" -> Core
        "resistance_band" -> ResistanceBand
        "medicine_ball" -> MedicineBall
        "boxing_glove" -> BoxingGlove
        "punching_bag" -> PunchingBag
        "jump_rope" -> JumpRope
        "bike" -> Bike
        "swim" -> Swim
        "martial_arts" -> MartialArts
        "grappling" -> Grappling
        "martial_weapons" -> MartialWeapons
        "directions_run" -> DirectionsRun
        "flame" -> Flame
        "self_improvement" -> SelfImprovement
        "accessibility_new" -> AccessibilityNew
        "sprint" -> Sprint
        "timer" -> Timer
        "spa" -> Spa
        "restaurant" -> Restaurant
        "directions_walk" -> Footsteps
        else -> FitnessCenter
    }
}
