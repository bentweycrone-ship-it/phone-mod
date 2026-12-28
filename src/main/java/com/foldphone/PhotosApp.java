package com.foldphone;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

class PhotosApp extends App {
    private static int count;
    private final List<Path> files = new ArrayList<>();
    private final Identifier id = Identifier.fromNamespaceAndPath("foldphone", "photo_" + count++);
    private int index;
    private int imageWidth;
    private int imageHeight;
    private boolean loaded;

    static Path folder() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("foldphone_photos");
    }

    PhotosApp() {
        if (Files.isDirectory(folder())) {
            try (Stream<Path> list = Files.list(folder())) {
                list.filter(p -> p.toString().endsWith(".png")).forEach(files::add);
            } catch (IOException ignored) {
                // An unreadable folder shows as empty.
            }
        }
        files.sort(Collections.reverseOrder());
        load();
    }

    private void load() {
        close();
        if (files.isEmpty()) return;
        try (InputStream in = Files.newInputStream(files.get(index))) {
            NativeImage image = NativeImage.read(in);
            imageWidth = image.getWidth();
            imageHeight = image.getHeight();
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "foldphone photo", image));
            loaded = true;
        } catch (IOException ignored) {
            loaded = false;
        }
    }

    @Override
    void close() {
        if (loaded) Minecraft.getInstance().getTextureManager().release(id);
        loaded = false;
    }

    private void step(int by) {
        if (files.isEmpty()) return;
        index = Math.floorMod(index + by, files.size());
        load();
    }

    private void delete() {
        if (files.isEmpty()) return;
        try {
            Files.deleteIfExists(files.get(index));
            files.remove(index);
            index = Math.max(0, Math.min(index, files.size() - 1));
            load();
        } catch (IOException ignored) {
            // Keep the photo listed if it cannot be deleted.
        }
    }

    @Override
    protected void render() {
        title(files.isEmpty() ? "No photos yet" : "Photo " + (index + 1) + "/" + files.size());
        if (loaded) {
            double fit = Math.min((w - 6) / (double) imageWidth, 112.0 / imageHeight);
            int dw = (int) (imageWidth * fit);
            int dh = (int) (imageHeight * fit);
            g.blit(RenderPipelines.GUI_TEXTURED, id, x + (w - dw) / 2, y + 24, 0, 0, dw, dh,
                    imageWidth, imageHeight, imageWidth, imageHeight);
        }
        button(x + 2, y + 144, 26, 18, "<", 0xFF4A4A55, () -> step(-1));
        button(x + w / 2 - 22, y + 144, 44, 18, "Delete", 0xFF8B2635, this::delete);
        button(x + w - 28, y + 144, 26, 18, ">", 0xFF4A4A55, () -> step(1));
    }
}
