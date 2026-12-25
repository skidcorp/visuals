package xyz.skidcorp.visuals.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.annotations.*
import xyz.skidcorp.visuals.SkidVisuals

object VisualsConfig : Config("${SkidVisuals.ID}.json", SkidVisuals.ICON, SkidVisuals.NAME, Category.VISUALS) {
    /** Option to the switch it needs. */
    private val DEPENDENCIES = listOf(
        "jumpWho" to "jumpCircles",
        "jumpStyle" to "jumpCircles",
        "jumpEasing" to "jumpCircles",
        "jumpSize" to "jumpCircles",
        "jumpIn" to "jumpCircles",
        "jumpHold" to "jumpCircles",
        "jumpOut" to "jumpCircles",
        "jumpSpin" to "jumpCircles",
        "jumpTheme" to "jumpCircles",
        "jumpColor" to "jumpCircles",
        "trailWho" to "trails",
        "trailThirdPerson" to "trails",
        "trailStyle" to "trails",
        "trailHeight" to "trails",
        "trailTime" to "trails",
        "trailOpacity" to "trails",
        "trailTheme" to "trails",
        "trailColor" to "trails",
        "hatWho" to "hat",
        "hatRadius" to "hat",
        "hatHeight" to "hat",
        "hatCenter" to "hat",
        "hatEdge" to "hat",
        "hatSpin" to "hat",
        "hatTheme" to "hat",
        "hatColor" to "hat",
        "targetStyle" to "target",
        "targetTime" to "target",
        "targetSpeed" to "target",
        "targetSize" to "target",
        "targetCount" to "target",
        "targetPath" to "target",
        "targetTheme" to "target",
        "targetColor" to "target",
        "hitboxMode" to "hitboxes",
        "hitboxPlayers" to "hitboxes",
        "hitboxMobs" to "hitboxes",
        "hitboxOther" to "hitboxes",
        "hitboxEyes" to "hitboxes",
        "hitboxWidth" to "hitboxes",
        "hitboxTheme" to "hitboxes",
        "hitboxColor" to "hitboxes",
        "blockMode" to "block",
        "blockSmooth" to "block",
        "blockWidth" to "block",
        "blockFill" to "block",
        "blockTheme" to "block",
        "blockColor" to "block",
        "hitShapes" to "hitParticles",
        "hitMotion" to "hitParticles",
        "hitCrits" to "hitParticles",
        "hitAmount" to "hitParticles",
        "hitSize" to "hitParticles",
        "hitSpeed" to "hitParticles",
        "hitLife" to "hitParticles",
        "hitLink" to "hitParticles",
        "hitNumbers" to "hitParticles",
        "hitTheme" to "hitParticles",
        "hitColor" to "hitParticles",
        "bubbleStyle" to "bubbles",
        "bubbleCrits" to "bubbles",
        "bubbleSize" to "bubbles",
        "bubbleTime" to "bubbles",
        "bubbleTheme" to "bubbles",
        "bubbleColor" to "bubbles",
        "killStyle" to "kill",
        "killWho" to "kill",
        "killShapes" to "kill",
        "killMotion" to "kill",
        "killAmount" to "kill",
        "killSize" to "kill",
        "killLife" to "kill",
        "killTheme" to "kill",
        "killColor" to "kill",
        "ambientShapes" to "ambient",
        "ambientMotion" to "ambient",
        "ambientAmount" to "ambient",
        "ambientSize" to "ambient",
        "ambientRadius" to "ambient",
        "ambientLife" to "ambient",
        "ambientLink" to "ambient",
        "ambientTheme" to "ambient",
        "ambientColor" to "ambient",
        "timeHour" to "time",
        "timeCycle" to "time",
        "fogDistance" to "fog",
        "fogStart" to "fog",
        "fogColored" to "fog",
        "fogColor" to "fog",
        "brightLevel" to "bright",
        "lightColor" to "light",
        "shaderFirst" to "shader",
        "shaderSecond" to "shader",
        "shaderBlend" to "shader",
        "shaderStrength" to "shader",
        "shaderSpeed" to "shader",
        "shaderScale" to "shader",
        "shaderTheme" to "shader",
        "shaderColor" to "shader",
        "crossStyle" to "crosshair",
        "crossSize" to "crosshair",
        "crossGap" to "crosshair",
        "crossWidth" to "crosshair",
        "crossOutline" to "crosshair",
        "crossThird" to "crosshair",
        "crossHit" to "crosshair",
        "crossTarget" to "crosshair",
        "crossTargetColor" to "crosshair",
        "crossTheme" to "crosshair",
        "crossColor" to "crosshair",
        "aspectPreset" to "aspect",
        "aspectFactor" to "aspect",
        "fireHidden" to "fire",
        "fireDrop" to "fire",
        "fireOpacity" to "fire",
    )

    fun register() {
        preload()
        for ((option, toggle) in DEPENDENCIES) addDependency(option, toggle)
    }

    @MasterToggle
    var enabled = true

    // Theme / Colors

    @Slider(
        title = "Number of Colors",
        description = "How many of the colors below the gradient uses.",
        min = 1f, max = 4f, step = 1f,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeCount = 2

    @Color(
        title = "Color 1",
        description = "Part of the gradient shared by all effects.",
        alpha = false, gradient = false,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeColor1 = PolyColor(0xFF7C5CFF.toInt())

    @Color(
        title = "Color 2",
        description = "Part of the gradient shared by all effects.",
        alpha = false, gradient = false,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeColor2 = PolyColor(0xFF3FD0FF.toInt())

    @Color(
        title = "Color 3",
        description = "Part of the gradient shared by all effects.",
        alpha = false, gradient = false,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeColor3 = PolyColor(0xFFFF6FB5.toInt())

    @Color(
        title = "Color 4",
        description = "Part of the gradient shared by all effects.",
        alpha = false, gradient = false,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeColor4 = PolyColor(0xFFFFC46B.toInt())

    @Slider(
        title = "Gradient Speed",
        description = "How fast the colors move. 0 keeps them still.",
        min = 0f, max = 3f, step = 0.1f,
        category = "Theme",
        subcategory = "Colors"
    )
    var themeSpeed = 0.5f


    // Visuals / Jump Circles

    @Switch(
        title = "Jump Circles",
        description = "A ring on the ground where a player jumps.",
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpCircles = true

    @Dropdown(
        title = "Show For",
        description = "Whose jumps leave a ring.",
        options = ["Yourself", "Everyone"],
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpWho = 0

    @Dropdown(
        title = "Style",
        description = "The look of the ring.",
        options = ["Thin", "Bold", "Double", "Portal", "Dashed"],
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpStyle = 0

    @Dropdown(
        title = "Animation",
        description = "How the ring grows.",
        options = ["Smooth", "Linear", "Overshoot"],
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpEasing = 0

    @Slider(
        title = "Size",
        description = "Radius in blocks.",
        min = 0.5f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpSize = 1.2f

    @Slider(
        title = "Appear Time",
        description = "Seconds.",
        min = 0.1f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpIn = 0.4f

    @Slider(
        title = "Stay Time",
        description = "Seconds.",
        min = 0f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpHold = 0.3f

    @Slider(
        title = "Disappear Time",
        description = "Seconds.",
        min = 0.1f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpOut = 0.6f

    @Slider(
        title = "Spin Speed",
        description = "Turns the ring while it is visible.",
        min = -5f, max = 5f, step = 0.5f,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpSpin = 1f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Jump Circles"
    )
    var jumpColor = PolyColor(0xFF7C5CFF.toInt())


    // Visuals / Trails

    @Switch(
        title = "Trails",
        description = "A ribbon behind moving players.",
        category = "Visuals",
        subcategory = "Trails"
    )
    var trails = false

    @Dropdown(
        title = "Show For",
        description = "Who leaves a trail.",
        options = ["Yourself", "Everyone"],
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailWho = 0

    @Switch(
        title = "Only in Third Person",
        description = "Hide your own trail in first person.",
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailThirdPerson = true

    @Dropdown(
        title = "Style",
        description = "Where the ribbon is strongest.",
        options = ["Solid", "Fade Up", "Fade Down"],
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailStyle = 0

    @Slider(
        title = "Height (%)",
        description = "Part of the player's height the ribbon covers.",
        min = 5f, max = 100f, step = 5f,
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailHeight = 100f

    @Slider(
        title = "Length",
        description = "Seconds until the trail is gone.",
        min = 0.2f, max = 4f, step = 0.1f,
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailTime = 1f

    @Slider(
        title = "Opacity (%)",
        description = "How visible the ribbon is.",
        min = 5f, max = 100f, step = 5f,
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailOpacity = 50f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Trails"
    )
    var trailColor = PolyColor(0xFF7C5CFF.toInt())


    // Visuals / Hat

    @Switch(
        title = "Cone Hat",
        description = "A spinning cone hat. You see your own in third person.",
        category = "Visuals",
        subcategory = "Hat"
    )
    var hat = false

    @Dropdown(
        title = "Show For",
        description = "Who wears the hat.",
        options = ["Yourself", "Everyone"],
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatWho = 0

    @Slider(
        title = "Radius",
        description = "In blocks.",
        min = 0.3f, max = 1f, step = 0.05f,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatRadius = 0.6f

    @Slider(
        title = "Height",
        description = "In blocks.",
        min = 0.1f, max = 0.6f, step = 0.05f,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatHeight = 0.3f

    @Slider(
        title = "Tip Opacity (%)",
        description = "How visible the tip is.",
        min = 0f, max = 100f, step = 5f,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatCenter = 90f

    @Slider(
        title = "Edge Opacity (%)",
        description = "How visible the brim is.",
        min = 0f, max = 100f, step = 5f,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatEdge = 40f

    @Slider(
        title = "Spin Speed",
        description = "Turns the colors around the hat.",
        min = -3f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatSpin = 0.3f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Hat"
    )
    var hatColor = PolyColor(0xFF7C5CFF.toInt())


    // Visuals / Target Effect

    @Switch(
        title = "Target Effect",
        description = "Marks the last thing you hit. Never visible through walls.",
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var target = true

    @Dropdown(
        title = "Style",
        description = "What surrounds the target.",
        options = ["Sweep", "Ghosts", "Crystals", "Marker"],
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetStyle = 0

    @Slider(
        title = "Stay Time",
        description = "Seconds after your last hit.",
        min = 0.5f, max = 10f, step = 0.5f,
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetTime = 2.5f

    @Slider(
        title = "Speed",
        description = "How fast it moves.",
        min = 0.1f, max = 3f, step = 0.1f,
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetSpeed = 1f

    @Slider(
        title = "Size",
        description = "Scale of the effect.",
        min = 0.5f, max = 2f, step = 0.1f,
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetSize = 1f

    @Slider(
        title = "Count",
        description = "How many ghosts or crystals there are.",
        min = 1f, max = 8f, step = 1f,
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetCount = 3

    @Dropdown(
        title = "Ghost Path",
        description = "How the ghosts travel.",
        options = ["Orbit", "Spiral", "Atom"],
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetPath = 0

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Target Effect"
    )
    var targetColor = PolyColor(0xFF7C5CFF.toInt())


    // Visuals / Hitboxes

    @Switch(
        title = "Hitboxes",
        description = "Entity hitboxes. Off when PolyHitbox is installed. Never visible through walls.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxes = false

    @Dropdown(
        title = "Mode",
        description = "How the box is drawn.",
        options = ["Outline", "Fill", "Both"],
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxMode = 0

    @Switch(
        title = "Players",
        description = "Show for other players.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxPlayers = true

    @Switch(
        title = "Mobs",
        description = "Show for animals and monsters.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxMobs = false

    @Switch(
        title = "Other Entities",
        description = "Show for items, arrows and everything else.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxOther = false

    @Switch(
        title = "Eye Line",
        description = "A short line where the entity is looking.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxEyes = false

    @Slider(
        title = "Line Width",
        description = "In pixels.",
        min = 1f, max = 5f, step = 0.5f,
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxWidth = 2f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Hitboxes"
    )
    var hitboxColor = PolyColor(0xFF7C5CFF.toInt())


    // Visuals / Block Highlight

    @Switch(
        title = "Block Highlight",
        description = "Restyles the outline of the block you look at.",
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var block = false

    @Dropdown(
        title = "Mode",
        description = "How the block is drawn.",
        options = ["Outline", "Fill", "Both"],
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockMode = 2

    @Switch(
        title = "Smooth Movement",
        description = "Glide from block to block.",
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockSmooth = true

    @Slider(
        title = "Line Width",
        description = "In pixels.",
        min = 1f, max = 6f, step = 0.5f,
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockWidth = 2f

    @Slider(
        title = "Fill Opacity (%)",
        description = "How visible the filling is.",
        min = 5f, max = 100f, step = 5f,
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockFill = 25f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Visuals",
        subcategory = "Block Highlight"
    )
    var blockColor = PolyColor(0xFF7C5CFF.toInt())


    // Particles / Hit Particles

    @Switch(
        title = "Hit Particles",
        description = "Particles fly off what you hit.",
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitParticles = true

    @MultiSelectDropdown(
        title = "Shapes",
        description = "Each particle picks one of these.",
        options = ["Stars", "Hearts", "Glow", "Snowflakes", "Sparks", "Cubes"],
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitShapes = booleanArrayOf(true, false, true, false, false, false)

    @Dropdown(
        title = "Movement",
        description = "How the particles move.",
        options = ["Fall", "Fly", "Float"],
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitMotion = 0

    @Switch(
        title = "Only Critical Hits",
        description = "Skip normal hits.",
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitCrits = false

    @Slider(
        title = "Amount",
        description = "Particles per hit.",
        min = 1f, max = 40f, step = 1f,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitAmount = 10

    @Slider(
        title = "Size",
        description = "Scale of a particle.",
        min = 0.2f, max = 3f, step = 0.1f,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitSize = 1f

    @Slider(
        title = "Speed",
        description = "How fast they fly off.",
        min = 0.1f, max = 3f, step = 0.1f,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitSpeed = 1f

    @Slider(
        title = "Lifetime",
        description = "Seconds.",
        min = 0.2f, max = 8f, step = 0.2f,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitLife = 1.6f

    @Slider(
        title = "Connect Distance",
        description = "Draw lines between particles closer than this many blocks. 0 turns it off.",
        min = 0f, max = 5f, step = 0.25f,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitLink = 0f

    @Switch(
        title = "Health Numbers",
        description = "Show how much health your target loses or regains, when the server sends its health.",
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitNumbers = false

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Particles",
        subcategory = "Hit Particles"
    )
    var hitColor = PolyColor(0xFF7C5CFF.toInt())


    // Particles / Hit Bubbles

    @Switch(
        title = "Hit Bubbles",
        description = "A ring opens where your hit lands.",
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbles = false

    @Dropdown(
        title = "Style",
        description = "The look of the ring.",
        options = ["Thin", "Bold", "Double", "Portal", "Dashed"],
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleStyle = 1

    @Switch(
        title = "Only Critical Hits",
        description = "Skip normal hits.",
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleCrits = false

    @Slider(
        title = "Size",
        description = "Radius in blocks.",
        min = 0.2f, max = 2f, step = 0.1f,
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleSize = 0.7f

    @Slider(
        title = "Duration",
        description = "Seconds.",
        min = 0.2f, max = 3f, step = 0.1f,
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleTime = 0.7f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Particles",
        subcategory = "Hit Bubbles"
    )
    var bubbleColor = PolyColor(0xFF7C5CFF.toInt())


    // Particles / Kill Effect

    @Switch(
        title = "Kill Effect",
        description = "Plays when something you hit dies.",
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var kill = true

    @Dropdown(
        title = "Effect",
        description = "What happens.",
        options = ["Burst", "Lightning", "Both"],
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killStyle = 0

    @Dropdown(
        title = "Show For",
        description = "Whose death counts.",
        options = ["Players", "Mobs", "Both"],
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killWho = 2

    @MultiSelectDropdown(
        title = "Shapes",
        description = "Each particle picks one of these.",
        options = ["Stars", "Hearts", "Glow", "Snowflakes", "Sparks", "Cubes"],
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killShapes = booleanArrayOf(false, true, true, false, false, false)

    @Dropdown(
        title = "Movement",
        description = "How the particles move.",
        options = ["Fall", "Fly", "Float"],
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killMotion = 1

    @Slider(
        title = "Amount",
        description = "Particles per kill.",
        min = 5f, max = 100f, step = 5f,
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killAmount = 40

    @Slider(
        title = "Size",
        description = "Scale of a particle.",
        min = 0.2f, max = 3f, step = 0.1f,
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killSize = 1f

    @Slider(
        title = "Lifetime",
        description = "Seconds.",
        min = 0.5f, max = 8f, step = 0.5f,
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killLife = 2f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Particles",
        subcategory = "Kill Effect"
    )
    var killColor = PolyColor(0xFF7C5CFF.toInt())


    // Particles / Ambient

    @Switch(
        title = "Ambient Particles",
        description = "Particles drift through the air around you.",
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambient = false

    @MultiSelectDropdown(
        title = "Shapes",
        description = "Each particle picks one of these.",
        options = ["Stars", "Hearts", "Glow", "Snowflakes", "Sparks", "Cubes"],
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientShapes = booleanArrayOf(false, false, true, false, false, false)

    @Dropdown(
        title = "Movement",
        description = "How the particles move.",
        options = ["Fall", "Fly", "Float"],
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientMotion = 2

    @Slider(
        title = "Amount",
        description = "How many are around you at once.",
        min = 10f, max = 400f, step = 10f,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientAmount = 80

    @Slider(
        title = "Size",
        description = "Scale of a particle.",
        min = 0.2f, max = 3f, step = 0.1f,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientSize = 0.8f

    @Slider(
        title = "Radius",
        description = "In blocks.",
        min = 5f, max = 40f, step = 1f,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientRadius = 16f

    @Slider(
        title = "Lifetime",
        description = "Seconds.",
        min = 1f, max = 15f, step = 1f,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientLife = 5f

    @Slider(
        title = "Connect Distance",
        description = "Draw lines between particles closer than this many blocks. 0 turns it off.",
        min = 0f, max = 8f, step = 0.5f,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientLink = 0f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "Particles",
        subcategory = "Ambient"
    )
    var ambientColor = PolyColor(0xFF7C5CFF.toInt())


    // World / Time

    @Switch(
        title = "Custom Time",
        description = "Changes only the sky you see. Off when PolyTime is installed.",
        category = "World",
        subcategory = "Time"
    )
    var time = false

    @Slider(
        title = "Hour",
        description = "0 is midnight, 12 is noon.",
        min = 0f, max = 24f, step = 0.5f,
        category = "World",
        subcategory = "Time"
    )
    var timeHour = 18f

    @Slider(
        title = "Cycle Speed",
        description = "In-game hours per second. 0 keeps the time still.",
        min = 0f, max = 6f, step = 0.1f,
        category = "World",
        subcategory = "Time"
    )
    var timeCycle = 0f


    // World / Fog

    @Switch(
        title = "Custom Fog",
        description = "Changes the fog. Water, lava and blindness stay as they are.",
        category = "World",
        subcategory = "Fog"
    )
    var fog = false

    @Slider(
        title = "Distance",
        description = "Blocks until everything is fog. It can't reach past your render distance.",
        min = 10f, max = 256f, step = 2f,
        category = "World",
        subcategory = "Fog"
    )
    var fogDistance = 100f

    @Slider(
        title = "Start (%)",
        description = "Where the fog begins, as part of the distance.",
        min = 0f, max = 95f, step = 5f,
        category = "World",
        subcategory = "Fog"
    )
    var fogStart = 30f

    @Switch(
        title = "Custom Color",
        description = "Replace the fog color.",
        category = "World",
        subcategory = "Fog"
    )
    var fogColored = false

    @Color(
        title = "Color",
        description = "Color of the fog and the horizon.",
        alpha = false, gradient = false,
        category = "World",
        subcategory = "Fog"
    )
    var fogColor = PolyColor(0xFF8E7BD6.toInt())


    // World / Light

    @Switch(
        title = "Brightness",
        description = "Lights up dark places without touching your gamma setting.",
        category = "World",
        subcategory = "Light"
    )
    var bright = false

    @Slider(
        title = "Level (%)",
        description = "100 is as bright as day everywhere.",
        min = 0f, max = 100f, step = 5f,
        category = "World",
        subcategory = "Light"
    )
    var brightLevel = 100f

    @Switch(
        title = "Light Color",
        description = "Tints all light in the world.",
        category = "World",
        subcategory = "Light"
    )
    var light = false

    @Color(
        title = "Color",
        description = "Light is multiplied by this color.",
        alpha = false, gradient = false,
        category = "World",
        subcategory = "Light"
    )
    var lightColor = PolyColor(0xFFFFD9B8.toInt())


    // View / Hand Shader

    @Switch(
        title = "Hand Shader",
        description = "Paints the hand and held item with an effect.",
        category = "View",
        subcategory = "Hand Shader"
    )
    var shader = false

    @Dropdown(
        title = "Effect",
        description = "The main effect.",
        options = ["Solid", "Gradient", "Rainbow", "Plasma", "Smoke", "Stripes", "Glass", "Invert", "Snow"],
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderFirst = 1

    @Dropdown(
        title = "Second Effect",
        description = "Laid over the main effect.",
        options = ["None", "Solid", "Gradient", "Rainbow", "Plasma", "Smoke", "Stripes", "Glass", "Invert", "Snow"],
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderSecond = 0

    @Dropdown(
        title = "Second Effect Blending",
        description = "How the second effect is laid over the first.",
        options = ["Mix", "Add", "Multiply", "Screen"],
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderBlend = 0

    @Slider(
        title = "Strength (%)",
        description = "How much of the normal texture is covered.",
        min = 5f, max = 100f, step = 5f,
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderStrength = 70f

    @Slider(
        title = "Speed",
        description = "How fast the effect moves.",
        min = 0f, max = 3f, step = 0.1f,
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderSpeed = 1f

    @Slider(
        title = "Scale",
        description = "Size of the pattern.",
        min = 0.3f, max = 3f, step = 0.1f,
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderScale = 1f

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "View",
        subcategory = "Hand Shader"
    )
    var shaderColor = PolyColor(0xFF7C5CFF.toInt())


    // View / Crosshair

    @Switch(
        title = "Custom Crosshair",
        description = "Off when PolyCrosshair is installed.",
        category = "View",
        subcategory = "Crosshair"
    )
    var crosshair = false

    @Dropdown(
        title = "Style",
        description = "The shape.",
        options = ["Cross", "Ring", "Dot", "Cross and Dot"],
        category = "View",
        subcategory = "Crosshair"
    )
    var crossStyle = 0

    @Slider(
        title = "Size",
        description = "Length of the lines, or radius of the ring.",
        min = 1f, max = 15f, step = 0.5f,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossSize = 4f

    @Slider(
        title = "Gap",
        description = "Space in the middle of the cross.",
        min = 0f, max = 10f, step = 0.5f,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossGap = 2f

    @Slider(
        title = "Thickness",
        description = "Of the lines.",
        min = 0.5f, max = 4f, step = 0.5f,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossWidth = 1f

    @Switch(
        title = "Outline",
        description = "A dark edge, so it stays visible on bright blocks.",
        category = "View",
        subcategory = "Crosshair"
    )
    var crossOutline = true

    @Switch(
        title = "Show in Third Person",
        description = "Vanilla does.",
        category = "View",
        subcategory = "Crosshair"
    )
    var crossThird = true

    @Slider(
        title = "Hit Kick",
        description = "How far it opens when you hit something. 0 turns it off.",
        min = 0f, max = 8f, step = 0.5f,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossHit = 2f

    @Switch(
        title = "Color on Target",
        description = "Change color when an entity is within reach.",
        category = "View",
        subcategory = "Crosshair"
    )
    var crossTarget = true

    @Color(
        title = "Target Color",
        description = "Used when an entity is within reach.",
        alpha = true, gradient = false,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossTargetColor = PolyColor(0xFFFF5566.toInt())

    @Switch(
        title = "Use Theme Colors",
        description = "Use the colors from the Theme page.",
        category = "View",
        subcategory = "Crosshair"
    )
    var crossTheme = true

    @Color(
        title = "Custom Color",
        description = "Used when theme colors are off. Turn on its gradient to blend two colors.",
        alpha = true, gradient = true,
        category = "View",
        subcategory = "Crosshair"
    )
    var crossColor = PolyColor(0xFFFFFFFF.toInt())


    // View / Aspect Ratio

    @Switch(
        title = "Custom Aspect Ratio",
        description = "Stretches the world. Menus and HUDs stay as they are.",
        category = "View",
        subcategory = "Aspect Ratio"
    )
    var aspect = false

    @Dropdown(
        title = "Ratio",
        description = "Pick a ratio, or Custom for the slider below.",
        options = ["Custom", "4:3", "5:4", "16:10", "16:9", "21:9"],
        category = "View",
        subcategory = "Aspect Ratio"
    )
    var aspectPreset = 1

    @Slider(
        title = "Custom Stretch",
        description = "Below 1 makes things wider, above 1 narrower.",
        min = 0.5f, max = 2f, step = 0.05f,
        category = "View",
        subcategory = "Aspect Ratio"
    )
    var aspectFactor = 1f


    // View / Fire

    @Switch(
        title = "Low Fire",
        description = "Makes the fire on your screen less intrusive.",
        category = "View",
        subcategory = "Fire"
    )
    var fire = false

    @Switch(
        title = "Hide Completely",
        description = "You then only notice burning by your health.",
        category = "View",
        subcategory = "Fire"
    )
    var fireHidden = false

    @Slider(
        title = "Lower By",
        description = "How far down the fire moves.",
        min = 0f, max = 0.5f, step = 0.02f,
        category = "View",
        subcategory = "Fire"
    )
    var fireDrop = 0.2f

    @Slider(
        title = "Opacity (%)",
        description = "How visible the fire is.",
        min = 5f, max = 100f, step = 5f,
        category = "View",
        subcategory = "Fire"
    )
    var fireOpacity = 70f
}
