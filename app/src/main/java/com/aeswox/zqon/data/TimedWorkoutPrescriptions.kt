package com.aeswox.zqon.data

/**
 * Prescribed round / work / rest timing for a time-based exercise.
 *
 * [totalDurationSeconds] intentionally omits rest after the final round.
 */
data class TimedPrescription(
    val rounds: Int,
    val workSeconds: Int,
    val restSeconds: Int,
) {
    val totalWorkSeconds: Int
        get() = rounds.coerceAtLeast(1) * workSeconds.coerceAtLeast(1)

    val totalDurationSeconds: Int
        get() = totalWorkSeconds + (rounds.coerceAtLeast(1) - 1) * restSeconds.coerceAtLeast(0)
}

enum class TimedActivityArchetype {
    StrikingRounds,
    GrapplingRounds,
    HybridCombat,
    TraditionalMartialArt,
    InternalFlow,
    SteadyStateCardio,
    JumpRope,
    SprintHiit,
    BodyweightHiit,
    IsometricNeck,
    IsometricHold,
    FoamRolling,
    StretchingMobility,
}

/**
 * Sports-science- and competition-standard round / work / rest prescriptions for all
 * time-based activities in zqon.
 *
 * Every martial art archetype maintains at least 12 minutes (720 s) of active work
 * across all experience levels and both solo and shared-day slots.
 */
object TimedWorkoutPrescriptions {

    private val hybridCombatIds = setOf(
        "mma_mixed_martial_arts",
        "krav_maga",
    )

    private val grapplingIds = setOf(
        "brazilian_jiu_jitsu",
        "wrestling_freestyle_greco",
        "judo",
        "sambo",
        "sumo",
        "aikido",
    )

    private val traditionalIds = setOf(
        "kalaripayattu",
        "taekwondo",
        "karate",
        "capoeira",
        "kung_fu_wushu",
        "wing_chun",
        "jeet_kune_do",
        "fencing",
        "kendo_kenjutsu",
        "kali_escrima_arnis",
    )

    private val strikingIds = setOf(
        "shadow_boxing",
        "heavy_bag_boxing_rounds",
        "speed_bag_drills",
        "jab_cross_boxing_combo",
        "hook_uppercut_combos",
        "kickboxing_heavy_bag_rounds",
        "savate",
        "lethwei",
        "sanda_kickboxing",
    )

    private val jumpRopeIds = setOf(
        "jump_rope",
        "rope_jumping",
    )

    private val sprintHiitIds = setOf(
        "double_unders",
        "fan_bike",
        "prowler_sprint",
    )

    private val bodyweightHiitIds = setOf(
        "burpees",
        "mountain_climbers",
        "jumping_jacks",
    )

    fun classifyExercise(
        exerciseId: String,
        category: String = "",
        name: String = "",
    ): TimedActivityArchetype {
        val id = exerciseId.trim().lowercase()
        val cat = category.trim().lowercase()
        val nm = name.trim().lowercase()

        return when {
            id == "tai_chi" || "tai chi" in nm -> TimedActivityArchetype.InternalFlow
            id in hybridCombatIds -> TimedActivityArchetype.HybridCombat
            id in grapplingIds || cat.startsWith("combat · grappling") -> TimedActivityArchetype.GrapplingRounds
            id in traditionalIds ||
                cat.startsWith("combat · martial arts") ||
                cat.startsWith("combat · weapons") -> TimedActivityArchetype.TraditionalMartialArt
            id in strikingIds ||
                id.startsWith("boxing_") ||
                id.startsWith("muay_thai_") ||
                cat.startsWith("boxing") ||
                cat.startsWith("combat") -> TimedActivityArchetype.StrikingRounds
            id in jumpRopeIds -> TimedActivityArchetype.JumpRope
            id in sprintHiitIds -> TimedActivityArchetype.SprintHiit
            id in bodyweightHiitIds -> TimedActivityArchetype.BodyweightHiit
            cat.startsWith("cardio") -> TimedActivityArchetype.SteadyStateCardio
            "isometric_neck" in id -> TimedActivityArchetype.IsometricNeck
            "plank" in id ||
                "isometric" in id ||
                "stomach_vacuum" in id ||
                "one_handed_hang" in id ||
                "superman" in id -> TimedActivityArchetype.IsometricHold
            "_smr" in id -> TimedActivityArchetype.FoamRolling
            cat.startsWith("stretching") -> TimedActivityArchetype.StretchingMobility
            else -> TimedActivityArchetype.IsometricHold
        }
    }

    fun classifyStyle(style: MartialArtStyle): TimedActivityArchetype = when (style) {
        MartialArtStyle.Boxing,
        MartialArtStyle.MuayThai,
        MartialArtStyle.Kickboxing,
        -> TimedActivityArchetype.StrikingRounds

        MartialArtStyle.BJJ,
        MartialArtStyle.Wrestling,
        MartialArtStyle.Judo,
        MartialArtStyle.Sambo,
        -> TimedActivityArchetype.GrapplingRounds

        MartialArtStyle.MMA,
        MartialArtStyle.KravMaga,
        -> TimedActivityArchetype.HybridCombat

        MartialArtStyle.Kalaripayattu,
        MartialArtStyle.Karate,
        MartialArtStyle.Taekwondo,
        MartialArtStyle.KungFu,
        MartialArtStyle.WingChun,
        MartialArtStyle.Capoeira,
        -> TimedActivityArchetype.TraditionalMartialArt

        MartialArtStyle.TaiChi -> TimedActivityArchetype.InternalFlow
    }

    fun prescriptionForArchetype(
        archetype: TimedActivityArchetype,
        experience: ExperienceLevel = ExperienceLevel.Intermediate,
        isSharedOrFinisher: Boolean = false,
        wantsFatLoss: Boolean = false,
        exerciseId: String = "",
    ): TimedPrescription {
        val id = exerciseId.trim().lowercase()
        val rx = when (archetype) {
            TimedActivityArchetype.StrikingRounds -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 4, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 5, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 6, workSeconds = 180, restSeconds = 45)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 5, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 6, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 8, workSeconds = 180, restSeconds = 45)
                    }
                }
            }

            TimedActivityArchetype.GrapplingRounds -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 4, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 300, restSeconds = 45)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 4, workSeconds = 180, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 5, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 6, workSeconds = 300, restSeconds = 45)
                    }
                }
            }

            TimedActivityArchetype.HybridCombat -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 240, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 4, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 5, workSeconds = 300, restSeconds = if (wantsFatLoss) 45 else 60)
                    }
                }
            }

            TimedActivityArchetype.TraditionalMartialArt -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 2, workSeconds = 360, restSeconds = 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 300, restSeconds = 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 300, restSeconds = 60)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 300, restSeconds = 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 600, restSeconds = 60)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 600, restSeconds = 60)
                    }
                }
            }

            TimedActivityArchetype.InternalFlow -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 1, workSeconds = 900, restSeconds = 0)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 1, workSeconds = 900, restSeconds = 0)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 1, workSeconds = 1200, restSeconds = 0)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 1, workSeconds = 900, restSeconds = 0)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 1, workSeconds = 1200, restSeconds = 0)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 1, workSeconds = 1800, restSeconds = 0)
                    }
                }
            }

            TimedActivityArchetype.SteadyStateCardio -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 1, workSeconds = 600, restSeconds = 0)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 1, workSeconds = 900, restSeconds = 0)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 1, workSeconds = 1200, restSeconds = 0)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 1, workSeconds = 900, restSeconds = 0)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 1, workSeconds = 1500, restSeconds = 0)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 1, workSeconds = 2100, restSeconds = 0)
                    }
                }
            }

            TimedActivityArchetype.JumpRope -> {
                if (isSharedOrFinisher) {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 120, restSeconds = 45)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 180, restSeconds = 45)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 180, restSeconds = 30)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 120, restSeconds = 45)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 4, workSeconds = 180, restSeconds = 45)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 5, workSeconds = 180, restSeconds = 30)
                    }
                }
            }

            TimedActivityArchetype.SprintHiit -> {
                if (id == "double_unders") {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 4, workSeconds = 30, restSeconds = 30)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 5, workSeconds = 45, restSeconds = 30)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 6, workSeconds = 45, restSeconds = 20)
                    }
                } else {
                    when (experience) {
                        ExperienceLevel.Beginner -> TimedPrescription(rounds = 6, workSeconds = 30, restSeconds = 60)
                        ExperienceLevel.Intermediate -> TimedPrescription(rounds = 8, workSeconds = 30, restSeconds = 45)
                        ExperienceLevel.Advanced -> TimedPrescription(rounds = 10, workSeconds = 30, restSeconds = 30)
                    }
                }
            }

            TimedActivityArchetype.BodyweightHiit -> when (experience) {
                ExperienceLevel.Beginner -> TimedPrescription(rounds = 4, workSeconds = 30, restSeconds = 30)
                ExperienceLevel.Intermediate -> TimedPrescription(
                    rounds = 5,
                    workSeconds = if (id == "burpees") 40 else 45,
                    restSeconds = if (id == "burpees") 20 else 15,
                )
                ExperienceLevel.Advanced -> TimedPrescription(rounds = 6, workSeconds = 45, restSeconds = 15)
            }

            TimedActivityArchetype.IsometricNeck -> TimedPrescription(rounds = 3, workSeconds = 20, restSeconds = 20)

            TimedActivityArchetype.IsometricHold -> when (experience) {
                ExperienceLevel.Beginner -> TimedPrescription(rounds = 3, workSeconds = 30, restSeconds = 30)
                ExperienceLevel.Intermediate -> TimedPrescription(rounds = 3, workSeconds = 45, restSeconds = 30)
                ExperienceLevel.Advanced -> TimedPrescription(rounds = 4, workSeconds = 60, restSeconds = 30)
            }

            TimedActivityArchetype.FoamRolling -> TimedPrescription(rounds = 2, workSeconds = 60, restSeconds = 15)

            TimedActivityArchetype.StretchingMobility -> TimedPrescription(rounds = 3, workSeconds = 45, restSeconds = 15)
        }

        // Safety invariant: every martial art prescription stays >= 12 min (720 s) active work.
        val isMartialArt = archetype == TimedActivityArchetype.StrikingRounds ||
            archetype == TimedActivityArchetype.GrapplingRounds ||
            archetype == TimedActivityArchetype.HybridCombat ||
            archetype == TimedActivityArchetype.TraditionalMartialArt ||
            archetype == TimedActivityArchetype.InternalFlow
        if (isMartialArt && rx.totalWorkSeconds < 720) {
            val minRounds = (720 + rx.workSeconds - 1) / rx.workSeconds
            return rx.copy(rounds = minRounds)
        }
        return rx
    }

    fun catalogDefaultFor(
        exerciseId: String,
        category: String = "",
        name: String = "",
    ): TimedPrescription {
        val archetype = classifyExercise(exerciseId = exerciseId, category = category, name = name)
        return prescriptionForArchetype(
            archetype = archetype,
            experience = ExperienceLevel.Intermediate,
            isSharedOrFinisher = false,
            wantsFatLoss = false,
            exerciseId = exerciseId,
        )
    }

    fun martialArtPrescriptionFor(
        style: MartialArtStyle,
        experience: ExperienceLevel = ExperienceLevel.Intermediate,
        isSharedOrFinisher: Boolean = false,
        wantsFatLoss: Boolean = false,
    ): TimedPrescription {
        val archetype = classifyStyle(style)
        return prescriptionForArchetype(
            archetype = archetype,
            experience = experience,
            isSharedOrFinisher = isSharedOrFinisher,
            wantsFatLoss = wantsFatLoss,
            exerciseId = style.exerciseId,
        )
    }
}
