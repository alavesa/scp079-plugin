package fi.alavesa.scp079;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A caption must not depend on what the player holds (report: "captions only show with an item in hand"). The caption is a boss
 * bar name moved by the pack's shader, so neither the Java side nor the shader hooks may look at the hand, the inventory, the
 * selected hotbar slot or the held-item name overlay. Checked on the sources, because the real check needs a client.
 */
class CaptionIndependenceTest {
    private static final Pattern HELD_ITEM = Pattern.compile("getItemInMainHand|getItemInOffHand|getInventory\\(\\)|getHeldItemSlot|Material\\.AIR|isAir\\(\\)|PlayerItemHeldEvent|selectedItem|heldItem", Pattern.CASE_INSENSITIVE);

    private static List<Path> sources(String dir, String suffix) throws IOException {
        try (Stream<Path> s = Files.walk(Path.of(dir))) { return s.filter(p -> p.toString().endsWith(suffix)).toList(); }
    }

    @Test void captionJavaNeverLooksAtTheHand() throws IOException {
        List<Path> files = sources("src/main/java/fi/alavesa/scp079/caption", ".java");
        assertEquals(2, files.size(), "CaptionService + CaptionText: " + files);
        for (Path p : files) assertFalse(HELD_ITEM.matcher(Files.readString(p)).find(), p + " must not depend on the held item");
    }

    @Test void captionShaderHooksPositionFromTheScreenOnly() throws IOException {
        List<Path> files = sources("src/main/resources/pack/assets/scp079/shaders/include", ".glsl");
        assertTrue(files.size() >= 3, files.toString());
        for (Path p : files) {
            String text = Files.readString(p);
            assertFalse(HELD_ITEM.matcher(text).find(), p + " must not depend on the held item");
            // the only inputs of the vertex hook: the marker colour, the corner index and the projection (= the screen size)
            if (p.getFileName().toString().equals("scp079_text_vertex.glsl")) assertTrue(text.contains("ProjMat[0][0]") && text.contains("c.r != 251"), "marker + screen-size positioning");
        }
    }
}
