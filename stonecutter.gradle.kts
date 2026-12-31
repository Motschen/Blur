import org.gradle.kotlin.dsl.replace

plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
}
stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Makes version- and loader-specific properties apply from `stoncutter.properties.toml`
    properties {
        tags(version, loader)
    }

    // Adds constants to Stonecutter comments (i.e. for `//? if fabric {...`)
    constants {
        match(loader, "fabric", "neoforge")
    }

    swaps["mod_version"] = "\"${properties.get<String>("mod.version")}\";"
    swaps["minecraft"] = "\"${node.metadata.version}\";"
    constants["release"] = properties.get<String>("mod.id") != "template"
    dependencies["fapi"] = properties.getOrNull<String>("deps.fabric_api") ?: "0"

    replacements {
        // version order must be oldest to newest, don't repeat directions
        // make sure there's no overlapping replacements in this list and inline replacements in the code
        // test all versions round trip before commit
        string {
            direction = eval(current.version, ">=1.21.11")
            replace("ResourceLocation", "Identifier")
        }
        string {
            direction = eval(current.version, ">=26.1")
            replace("net.minecraft.client.gui.render.state.GuiRenderState", "net.minecraft.client.renderer.state.gui.GuiRenderState")
            replace("render(", "extractRenderState(")
            replace("renderContent", "extractContent")
            replace("renderBackground", "extractBackground")
            replace("renderBlurredBackground", "extractBlurredBackground")
            replace("renderTransparentBackground", "extractTransparentBackground")
            replace("renderMenuBackground", "extractMenuBackground")
            replace("renderListSeparators", "extractListSeparators")
            replace("drawProgressBar", "extractProgressBar")
            replace("GuiGraphics", "GuiGraphicsExtractor")
        }
    }
}
