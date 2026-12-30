package fi.alavesa.scp079;

import fi.alavesa.scp079.caption.CaptionText;
import fi.alavesa.scp079.pack.PackCombinerHook;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** The PackCombiner hook must be inert without PackCombiner (and without a server at all), and the shipped files must opt in. */
class PackCombinerIntegrationTest {

    @Test void hookIsSafeWhenPackCombinerIsAbsent() {
        assertFalse(PackCombinerHook.present());
        assertFalse(PackCombinerHook.handlingDelivery(), "no combiner: the plugin delivers its own pack");
        assertDoesNotThrow(() -> PackCombinerHook.register("SCP079", Path.of("x.zip"), 300));
        assertDoesNotThrow(() -> PackCombinerHook.updated("SCP079", true));
        assertDoesNotThrow(() -> PackCombinerHook.unregister("SCP079"));
    }

    @Test void configOptsInWithPriority300() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertTrue(cfg.getBoolean("resourcepack.packcombiner.enabled"));
            assertEquals(300, cfg.getInt("resourcepack.packcombiner.priority"));
            assertTrue(cfg.getBoolean("captions.enabled"), "captions are on by default");
            assertTrue(cfg.getInt("captions.hold.base-ticks") >= 40, "a caption stays readable");
        }
    }

    @Test void descriptorLoadsAfterPackCombiner() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/plugin.yml")) {
            YamlConfiguration yml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            assertTrue(yml.getStringList("softdepend").contains("PackCombiner"));
        }
    }

    @Test void captionFontKeyMatchesThePackFont() throws Exception {
        assertEquals("scp079:caption", CaptionText.FONT.asString());
        try (InputStream in = getClass().getResourceAsStream("/pack/assets/scp079/font/caption.json")) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            // the glyph the box uses and the signed spaces the layout shifts with are all defined by the font
            assertTrue(json.contains("\\ue020") || json.contains("\ue020"), "background glyph");
            assertTrue(json.contains("\"\\uf000\""), "+1 px space");
            assertTrue(json.contains("\"\\uf100\""), "-1 px space");
            assertTrue(json.contains("scp079:font/caption.png") && json.contains("scp079:font/caption_bg.png"));
        }
        for (String png : new String[]{"caption.png", "caption_bg.png"})
            assertNotNull(getClass().getResourceAsStream("/pack/assets/scp079/textures/font/" + png), png + " is in the jar");
    }
}
