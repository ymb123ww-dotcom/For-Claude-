package com.example.data.model

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.math.roundToInt

enum class HelmetStyle {
    EAR_WINGS,
    WINGED_STEEL,
    OPEN_HAIR,
    DOMINO_MASK,
    BLADED_ARMOR,
    SHADOW_COWL
}

data class Speedster(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val price: Int,
    val baseSpeedKmh: Int,
    val coinMultiplier: Float,
    val boostChargeRate: Float,
    val boostDurationBonus: Float,
    val magnetRadiusBonus: Float,
    val blackFlashSlowdown: Float,
    val startingShield: Boolean,
    val passivePerk: String,
    val suitPrimary: Color,
    val suitSecondary: Color,
    val lightningColor: Color,
    val accentGlow: Color,
    val helmetStyle: HelmetStyle,
    val hasCustomPortrait: Boolean = false
)

object SpeedsterCatalog {
    val BARRY_ID = "barry_allen"

    val all: List<Speedster> = listOf(
        Speedster(
            id = BARRY_ID,
            name = "Барри Аллен",
            subtitle = "Алый Спидстер",
            description = "Классический герой Сентрал-Сити. Его чистая связь со Спидфорсом даёт идеальный баланс скорости и контроля.",
            price = 0,
            baseSpeedKmh = 320,
            coinMultiplier = 1.0f,
            boostChargeRate = 1.0f,
            boostDurationBonus = 0f,
            magnetRadiusBonus = 0f,
            blackFlashSlowdown = 0f,
            startingShield = false,
            passivePerk = "Ровный импульс Спидфорса",
            suitPrimary = Color(0xFFE62E2D),
            suitSecondary = Color(0xFFFFC828),
            lightningColor = Color(0xFFFFD447),
            accentGlow = Color(0xFFFF6B35),
            helmetStyle = HelmetStyle.EAR_WINGS,
            hasCustomPortrait = true
        ),
        Speedster(
            id = "jay_garrick",
            name = "Джей Гаррик",
            subtitle = "Стальной Ветеран",
            description = "Легендарный первый спидстер. Крылатый стальной шлем защищает от первого удара и позволяет рисковать смелее.",
            price = 450,
            baseSpeedKmh = 395,
            coinMultiplier = 1.2f,
            boostChargeRate = 1.05f,
            boostDurationBonus = 0.25f,
            magnetRadiusBonus = 0f,
            blackFlashSlowdown = 0.03f,
            startingShield = true,
            passivePerk = "Щит Фазы на старте забега",
            suitPrimary = Color(0xFFC92A2A),
            suitSecondary = Color(0xFF3B82F6),
            lightningColor = Color(0xFFFACC15),
            accentGlow = Color(0xFF60A5FA),
            helmetStyle = HelmetStyle.WINGED_STEEL
        ),
        Speedster(
            id = "wally_west",
            name = "Уолли Уэст",
            subtitle = "Золотой Вихрь",
            description = "Быстрейший ученик, сжигающий воздух искрами. Мгновенно накапливает заряд буста и срывается в отрыв.",
            price = 1250,
            baseSpeedKmh = 490,
            coinMultiplier = 1.35f,
            boostChargeRate = 1.32f,
            boostDurationBonus = 0.5f,
            magnetRadiusBonus = 0.1f,
            blackFlashSlowdown = 0.04f,
            startingShield = false,
            passivePerk = "+32% к скорости заряда буста",
            suitPrimary = Color(0xFFEA580C),
            suitSecondary = Color(0xFFFDE047),
            lightningColor = Color(0xFFFFEA00),
            accentGlow = Color(0xFFFB923C),
            helmetStyle = HelmetStyle.OPEN_HAIR
        ),
        Speedster(
            id = "jesse_quick",
            name = "Джесси Квик",
            subtitle = "Ускоритель Формулы",
            description = "Вычисляет идеальную траекторию с помощью формулы скорости, притягивая монеты с соседних полос.",
            price = 2900,
            baseSpeedKmh = 590,
            coinMultiplier = 1.65f,
            boostChargeRate = 1.18f,
            boostDurationBonus = 0.6f,
            magnetRadiusBonus = 0.35f,
            blackFlashSlowdown = 0.06f,
            startingShield = false,
            passivePerk = "Монеты ×1.65 и широкий сбор",
            suitPrimary = Color(0xFFE11D48),
            suitSecondary = Color(0xFFFBBF24),
            lightningColor = Color(0xFFFFE57F),
            accentGlow = Color(0xFFFB7185),
            helmetStyle = HelmetStyle.DOMINO_MASK
        ),
        Speedster(
            id = "savitar",
            name = "Савитар",
            subtitle = "Бог Скорости",
            description = "Закован в хромированную броню Спидфорса. Несёт с собой ледяную голубую молнию и сверхдолгий фазовый рывок.",
            price = 6200,
            baseSpeedKmh = 720,
            coinMultiplier = 2.0f,
            boostChargeRate = 1.25f,
            boostDurationBonus = 1.3f,
            magnetRadiusBonus = 0.25f,
            blackFlashSlowdown = 0.09f,
            startingShield = true,
            passivePerk = "Броня + сверхдлинный буст",
            suitPrimary = Color(0xFF334155),
            suitSecondary = Color(0xFF24E5FF),
            lightningColor = Color(0xFF38F2FF),
            accentGlow = Color(0xFF00C2FF),
            helmetStyle = HelmetStyle.BLADED_ARMOR
        ),
        Speedster(
            id = "zoom",
            name = "Зум",
            subtitle = "Демон Скорости",
            description = "Повелитель синих молний и временных искажений. Его присутствие тормозит самого Чёрного Флэша.",
            price = 12500,
            baseSpeedKmh = 880,
            coinMultiplier = 2.5f,
            boostChargeRate = 1.4f,
            boostDurationBonus = 1.6f,
            magnetRadiusBonus = 0.35f,
            blackFlashSlowdown = 0.16f,
            startingShield = true,
            passivePerk = "Замедляет Чёрного Флэша на 16%",
            suitPrimary = Color(0xFF141824),
            suitSecondary = Color(0xFF38BDF8),
            lightningColor = Color(0xFF0EA5E9),
            accentGlow = Color(0xFF38BDF8),
            helmetStyle = HelmetStyle.SHADOW_COWL
        )
    )

    fun byId(id: String): Speedster = all.firstOrNull { it.id == id } ?: all.first()
}

enum class UpgradeType(
    val title: String,
    val description: String,
    val maxLevel: Int,
    val baseCost: Int,
    val costGrowth: Double,
    val accent: Color
) {
    SPEED(
        title = "Скорость бега",
        description = "Увеличивает максимальный темп и помогает отрываться от Чёрного Флэша.",
        maxLevel = 15,
        baseCost = 80,
        costGrowth = 1.52,
        accent = Color(0xFFFFC828)
    ),
    COIN_VALUE(
        title = "Сбор монет",
        description = "Каждая монета и комбо-серия приносят больше денег на новых героев.",
        maxLevel = 10,
        baseCost = 100,
        costGrowth = 1.62,
        accent = Color(0xFF22E58B)
    ),
    BOOST_POWER(
        title = "Мощь Спидбуста",
        description = "Продлевает фазовый рывок сквозь барьеры и быстрее заряжает молнию.",
        maxLevel = 10,
        baseCost = 120,
        costGrowth = 1.60,
        accent = Color(0xFF24E5FF)
    ),
    PHASE_ARMOR(
        title = "Устойчивость",
        description = "Снижает потерю скорости и дистанции при столкновении с препятствием.",
        maxLevel = 8,
        baseCost = 150,
        costGrowth = 1.68,
        accent = Color(0xFFE62E2D)
    );

    fun costForNextLevel(currentLevel: Int): Int {
        if (currentLevel >= maxLevel) return 0
        val raw = baseCost * costGrowth.pow((currentLevel - 1).coerceAtLeast(0))
        return ((raw / 10.0).roundToInt() * 10).coerceAtLeast(baseCost)
    }

    fun statSummary(level: Int): String = when (this) {
        SPEED -> "+${(level - 1) * 32} км/ч"
        COIN_VALUE -> "×${"%.2f".format(1f + (level - 1) * 0.22f)}"
        BOOST_POWER -> "${"%.1f".format(3.0f + (level - 1) * 0.45f)} сек"
        PHASE_ARMOR -> "-${(level - 1) * 8}% потери"
    }

    fun nextStatDelta(level: Int): String = when (this) {
        SPEED -> "+32 км/ч"
        COIN_VALUE -> "+22% монет"
        BOOST_POWER -> "+0.45 сек"
        PHASE_ARMOR -> "-8% потери"
    }
}

data class PlayerProgressState(
    val coins: Int = 0,
    val bestDistanceMeters: Int = 0,
    val bestSpeedKmh: Int = 0,
    val totalDistanceMeters: Long = 0L,
    val totalCoinsEarned: Long = 0L,
    val totalRuns: Int = 0,
    val selectedSpeedsterId: String = SpeedsterCatalog.BARRY_ID,
    val unlockedSpeedsterIds: Set<String> = setOf(SpeedsterCatalog.BARRY_ID),
    val speedLevel: Int = 1,
    val coinLevel: Int = 1,
    val boostLevel: Int = 1,
    val armorLevel: Int = 1,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true
) {
    val selectedSpeedster: Speedster
        get() = SpeedsterCatalog.byId(selectedSpeedsterId)

    val effectiveTopSpeedKmh: Int
        get() = selectedSpeedster.baseSpeedKmh + (speedLevel - 1) * 32

    val effectiveCoinMultiplier: Float
        get() = selectedSpeedster.coinMultiplier * (1f + (coinLevel - 1) * 0.22f)

    val effectiveBoostDurationSec: Float
        get() = 3.0f + (boostLevel - 1) * 0.45f + selectedSpeedster.boostDurationBonus

    val effectiveBoostChargeMultiplier: Float
        get() = selectedSpeedster.boostChargeRate * (1f + (boostLevel - 1) * 0.08f)

    val effectiveStumbleReduction: Float
        get() = ((armorLevel - 1) * 0.08f).coerceAtMost(0.58f)

    fun levelOf(type: UpgradeType): Int = when (type) {
        UpgradeType.SPEED -> speedLevel
        UpgradeType.COIN_VALUE -> coinLevel
        UpgradeType.BOOST_POWER -> boostLevel
        UpgradeType.PHASE_ARMOR -> armorLevel
    }
}
