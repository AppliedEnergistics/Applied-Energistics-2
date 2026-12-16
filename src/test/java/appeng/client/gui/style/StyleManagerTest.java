/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2021, TeamAppliedEnergistics, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.client.gui.style;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javax.imageio.ImageIO;

import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;

import appeng.client.gui.MockResourceManager;
import appeng.core.AppEng;
import appeng.menu.SlotSemantics;

@MockitoSettings(strictness = Strictness.LENIENT)
class StyleManagerTest {

    @Captor
    ArgumentCaptor<PreparableReloadListener> reloadCaptor;

    @Test
    void testLoadStyleDoc() throws IOException {
        StyleManager.getReloadListener().onResourceManagerReload(MockResourceManager.create());

        ScreenStyle style = StyleManager.loadStyleDoc("/screens/cell_workbench.json");

        assertThat(style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB()).isEqualTo(0xff413f54);
        assertThat(style.getText()).hasSize(2);
        assertThat(style.getSlots()).containsOnlyKeys(
                SlotSemantics.TOOLBOX.id(),
                SlotSemantics.PLAYER_INVENTORY.id(),
                SlotSemantics.PLAYER_HOTBAR.id(),
                SlotSemantics.CONFIG.id(),
                SlotSemantics.STORAGE_CELL.id());
    }

    @Test
    void testDarkPaletteOverridesLightPalette() {
        StyleManager.getReloadListener().onResourceManagerReload(MockResourceManager.create());

        ScreenStyle style = StyleManager.loadStyleDoc("/screens/cell_workbench.json");

        assertThat(style.getColor(PaletteColor.DEFAULT_TEXT_COLOR, false).toARGB()).isEqualTo(0xff413f54);
        assertThat(style.getColor(PaletteColor.DEFAULT_TEXT_COLOR, true).toARGB()).isEqualTo(0xfff2f2f2);
    }

    /**
     * The colors that were previously hardcoded must keep their previous values in the light theme.
     */
    @Test
    void testLightPaletteMatchesBuiltInDefaults() {
        StyleManager.getReloadListener().onResourceManagerReload(MockResourceManager.create());

        ScreenStyle style = StyleManager.getCommonPalette();

        for (var color : PaletteColor.values()) {
            if (color.getDefaultColor() != null) {
                assertThat(style.getColor(color, false)).as(color.name()).isEqualTo(color.getDefaultColor());
            }
        }
    }

    /**
     * Resource packs that override the palette with an older version, which lacks colors added later, must not break
     * screens.
     */
    @Test
    void testPaletteWithoutNewerColorsIsValid() {
        var style = ScreenStyle.GSON.fromJson("""
                {
                  "palette": {
                    "DEFAULT_TEXT_COLOR": "#413f54",
                    "MUTED_TEXT_COLOR": "#878fa5",
                    "SELECTION_COLOR": "#ace9ff",
                    "TEXTFIELD_PLACEHOLDER": "#dedfe3",
                    "TEXTFIELD_ERROR": "#FF1900",
                    "TEXTFIELD_TEXT": "#f2f2f2",
                    "ERROR": "#CE2401"
                  }
                }
                """, ScreenStyle.class);
        style.validate();

        for (var color : PaletteColor.values()) {
            assertThat(style.getColor(color, false)).as(color.name()).isNotNull();
            assertThat(style.getColor(color, true)).as(color.name()).isNotNull();
        }
        assertThat(style.getColor(PaletteColor.BUTTON_TEXT, true))
                .isEqualTo(PaletteColor.BUTTON_TEXT.getDefaultColor());
    }

    /**
     * Dark variants of UI textures and sprites are optional, since the light variant is used if no dark variant exists.
     * Ensure that dark variants belong to an existing light variant, and that they are not just a copy of it.
     */
    @Test
    void testDarkVariantsDifferFromLightVariants() throws IOException {
        var resourceManager = MockResourceManager.create();

        var darkTextures = new ArrayList<Identifier>();
        for (var folder : List.of("textures/guis", "textures/gui/sprites")) {
            darkTextures.addAll(resourceManager.listResources(folder,
                    id -> id.getNamespace().equals(AppEng.MOD_ID) && isDarkTexture(id)).keySet());
        }
        assertThat(darkTextures).isNotEmpty();

        for (var darkTexture : darkTextures) {
            var lightTexture = darkTexture
                    .withPath(darkTexture.getPath().replace(Theme.DARK_MODE_SUFFIX + ".png", ".png"));
            var lightResource = resourceManager.getResource(lightTexture);
            assertThat(lightResource).as(lightTexture.toString()).isPresent();

            var samePixels = Arrays.equals(readPixels(resourceManager, lightTexture),
                    readPixels(resourceManager, darkTexture));
            var sameMetadata = Objects.equals(readText(resourceManager, lightTexture.withSuffix(".mcmeta")),
                    readText(resourceManager, darkTexture.withSuffix(".mcmeta")));
            assertThat(samePixels && sameMetadata)
                    .as("%s is identical to %s and should be removed", darkTexture, lightTexture)
                    .isFalse();
        }
    }

    private static boolean isDarkTexture(Identifier id) {
        return id.getPath().endsWith(Theme.DARK_MODE_SUFFIX + ".png");
    }

    private static int[] readPixels(ResourceManager resourceManager, Identifier id) throws IOException {
        try (var in = resourceManager.open(id)) {
            var image = ImageIO.read(in);
            var pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
            var result = new int[pixels.length + 2];
            result[0] = image.getWidth();
            result[1] = image.getHeight();
            for (int i = 0; i < pixels.length; i++) {
                // Treat all fully transparent pixels as equal, regardless of their color channels
                result[i + 2] = (pixels[i] >>> 24) == 0 ? 0 : pixels[i];
            }
            return result;
        }
    }

    @Nullable
    private static String readText(ResourceManager resourceManager, Identifier id) throws IOException {
        var resource = resourceManager.getResource(id);
        if (resource.isEmpty()) {
            return null;
        }
        try (var in = resource.get().open()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        }
    }

    /**
     * Ensure that all GUI sprites referenced by screen styles exist.
     */
    @Test
    void testAllStylesReferenceExistingSprites() {
        var resourceManager = MockResourceManager.create();
        StyleManager.getReloadListener().onResourceManagerReload(resourceManager);

        var styles = resourceManager.listResources("screens",
                id -> id.getNamespace().equals(AppEng.MOD_ID) && id.getPath().endsWith(".json")
                        && !id.getPath().endsWith("schema.json")
                        && !id.getPath().startsWith("screens/common/")
                        && !id.getPath().startsWith("screens/terminals/encoding/"))
                .keySet();
        assertThat(styles).isNotEmpty();

        for (var styleId : styles) {
            var style = StyleManager.loadStyleDoc("/" + styleId.getPath());

            var sprites = new ArrayList<Identifier>();
            for (var sprite : style.getSprites().values()) {
                sprites.add(sprite.getSprite());
            }
            for (var slot : style.getSlots().values()) {
                sprites.add(slot.getBackground().getSprite());
            }
            var generatedBackground = style.getGeneratedBackground();
            if (generatedBackground != null) {
                sprites.add(generatedBackground.getSprite());
                sprites.add(generatedBackground.getInnerSprite());
            }

            for (var sprite : sprites) {
                if (sprite == null) {
                    continue;
                }
                var texture = sprite.withPath(path -> "textures/gui/sprites/" + path + ".png");
                assertThat(resourceManager.getResource(texture)).as(styleId + " references " + sprite).isPresent();
            }
        }
    }

    @Test
    void testDarkTextureNames() {
        assertThat(Theme.getDarkTexture(AppEng.makeId("textures/guis/terminal.png")))
                .isEqualTo(AppEng.makeId("textures/guis/terminal_darkmode.png"));
        assertThat(Theme.getDarkTexture(AppEng.makeId("textures/guis/no_extension")))
                .isEqualTo(AppEng.makeId("textures/guis/no_extension_darkmode"));
    }
}
