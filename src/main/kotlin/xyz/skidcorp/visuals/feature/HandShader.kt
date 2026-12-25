package xyz.skidcorp.visuals.feature

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.OpenGlHelper
import org.apache.logging.log4j.LogManager
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL20
import xyz.skidcorp.visuals.SkidVisuals
import xyz.skidcorp.visuals.config.VisualsConfig
import xyz.skidcorp.visuals.util.Theme

/** A fragment shader over the normal hand. The game's own vertex handling and lighting stay in place. */
object HandShader {
    private const val FAILED = -1
    private const val PATH = "/assets/${SkidVisuals.ID}/shaders/hand.frag"

    private val logger = LogManager.getLogger(SkidVisuals.NAME)
    private var program = 0
    private val uniforms = HashMap<String, Int>()

    /** Returns whether the shader is on, and [end] has to be called. */
    fun begin(): Boolean {
        if (!VisualsConfig.enabled || !VisualsConfig.shader || !OpenGlHelper.shadersSupported) return false
        // A shader pack is drawing the hand, and it needs its own program
        if (GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0) return false
        if (program == 0) program = compile()
        if (program == FAILED) return false

        val mc = Minecraft.getMinecraft()
        GL20.glUseProgram(program)
        GL20.glUniform1i(uniform("image"), 0)
        GL20.glUniform1i(uniform("lightmap"), 1)
        GL20.glUniform1i(uniform("first"), VisualsConfig.shaderFirst)
        GL20.glUniform1i(uniform("second"), VisualsConfig.shaderSecond - 1)
        GL20.glUniform1i(uniform("blending"), VisualsConfig.shaderBlend)
        GL20.glUniform1f(uniform("strength"), VisualsConfig.shaderStrength / 100f)
        GL20.glUniform1f(uniform("time"), Theme.seconds * VisualsConfig.shaderSpeed)
        GL20.glUniform1f(uniform("scale"), VisualsConfig.shaderScale)
        GL20.glUniform2f(uniform("screen"), mc.displayWidth.toFloat(), mc.displayHeight.toFloat())
        color("colorA", 0f)
        color("colorB", 0.5f)
        return true
    }

    fun end() = GL20.glUseProgram(0)

    private fun color(name: String, t: Float) {
        val argb = Theme.color(VisualsConfig.shaderTheme, VisualsConfig.shaderColor, t)
        GL20.glUniform3f(uniform(name), (argb shr 16 and 255) / 255f, (argb shr 8 and 255) / 255f, (argb and 255) / 255f)
    }

    private fun uniform(name: String): Int = uniforms.getOrPut(name) { GL20.glGetUniformLocation(program, name) }

    private fun compile(): Int {
        val source = HandShader::class.java.getResourceAsStream(PATH)!!.use { it.readBytes().decodeToString() }
        val shader = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER)
        GL20.glShaderSource(shader, source)
        GL20.glCompileShader(shader)
        val linked = GL20.glCreateProgram()
        GL20.glAttachShader(linked, shader)
        GL20.glLinkProgram(linked)
        GL20.glDeleteShader(shader)
        if (GL20.glGetProgrami(linked, GL20.GL_LINK_STATUS) != GL11.GL_FALSE) return linked
        logger.error("The hand shader is off, it doesn't compile here: {} {}", GL20.glGetShaderInfoLog(shader, 4096), GL20.glGetProgramInfoLog(linked, 4096))
        GL20.glDeleteProgram(linked)
        return FAILED
    }
}
