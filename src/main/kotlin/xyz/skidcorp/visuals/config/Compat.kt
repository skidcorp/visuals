package xyz.skidcorp.visuals.config

import net.fabricmc.loader.api.FabricLoader

/** Mods that own a feature we also have. When one is installed ours stays off, so only one of them draws. */
object Compat {
    private fun loaded(vararg ids: String) = ids.any(FabricLoader.getInstance()::isModLoaded)

    val hitboxes = loaded("polyhitbox")
    val crosshair = loaded("polycrosshair")
    val time = loaded("polytime")
}
