plugins {
    id("dev.kikugie.stonecutter")
    id("com.iamkaf.amber.loom-remap") apply false
    id("com.iamkaf.amber.loom") apply false
    id("com.iamkaf.multiloader.root")
}

stonecutter active "26.4".let { multiloaderStonecutter.active(it) }

stonecutter parameters {
    // 26.4 moved GUI pipelines from RenderPipelines to GuiPipeline.
    replacements.string(eval(current.version, ">=26.4")) {
        replace("import net.minecraft.client.renderer.RenderPipelines;", "import net.minecraft.client.gui.GuiPipeline;")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
}
