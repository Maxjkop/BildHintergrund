package de.bildhintergrund;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Laedt Bilder aus config/bildhintergrund und zeichnet das ausgewaehlte. */
public final class Hintergrund {
    private static final Path ORDNER = FabricLoader.getInstance().getConfigDir().resolve("bildhintergrund");
    private static final Path AUSWAHL = ORDNER.resolve("auswahl.txt");
    private static final Identifier ID = Identifier.of("bildhintergrund", "bild");
    private static final int MAX_BREITE = 2560;

    private static boolean geladen = false;
    private static int breite = 0;
    private static int hoehe = 0;

    private Hintergrund() {}

    /** Zeichnet das Bild. Gibt false zurueck, wenn es keins gibt. */
    public static boolean zeichnen(DrawContext context) {
        if (!geladen) {
            geladen = true;
            laden(gespeicherterName());
        }
        if (breite == 0) return false;

        int bw = context.getScaledWindowWidth();
        int bh = context.getScaledWindowHeight();
        // Bild fuellt den ganzen Bildschirm, ohne verzerrt zu werden
        double faktor = Math.max((double) bw / breite, (double) bh / hoehe);
        int w = (int) Math.ceil(breite * faktor);
        int h = (int) Math.ceil(hoehe * faktor);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, ID, (bw - w) / 2, (bh - h) / 2, 0f, 0f, w, h, w, h);
        return true;
    }

    public static void naechstes() {
        List<Path> bilder = bilder();
        if (bilder.isEmpty()) {
            breite = 0;
            return;
        }
        String aktuell = gespeicherterName();
        int start = 0;
        for (int i = 0; i < bilder.size(); i++) {
            if (bilder.get(i).getFileName().toString().equals(aktuell)) start = i + 1;
        }
        String name = bilder.get(start % bilder.size()).getFileName().toString();
        try {
            Files.writeString(AUSWAHL, name);
        } catch (IOException e) {
            System.err.println("[BildHintergrund] Auswahl nicht gespeichert: " + e);
        }
        geladen = true;
        laden(name);
    }

    public static void ordnerOeffnen() {
        bilder(); // legt den Ordner an
        Util.getOperatingSystem().open(ORDNER);
    }

    private static List<Path> bilder() {
        try {
            Files.createDirectories(ORDNER);
            try (Stream<Path> dateien = Files.list(ORDNER)) {
                return dateien.filter(p -> {
                    String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                    return n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg");
                }).sorted().toList();
            }
        } catch (IOException e) {
            System.err.println("[BildHintergrund] Ordner nicht lesbar: " + e);
            return List.of();
        }
    }

    private static String gespeicherterName() {
        try {
            return Files.readString(AUSWAHL).trim();
        } catch (IOException e) {
            return "";
        }
    }

    private static void laden(String name) {
        breite = 0;
        List<Path> bilder = bilder();
        if (bilder.isEmpty()) return;
        Path datei = bilder.stream()
                .filter(p -> p.getFileName().toString().equals(name))
                .findFirst().orElse(bilder.get(0));
        try {
            BufferedImage original = ImageIO.read(datei.toFile());
            if (original == null) throw new IOException("kein gueltiges Bild");

            int w = Math.min(original.getWidth(), MAX_BREITE);
            int h = Math.max(1, original.getHeight() * w / original.getWidth());
            BufferedImage klein = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = klein.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(original, 0, 0, w, h, null);
            g.dispose();

            // Minecraft liest nur PNG, deshalb wird auch JPG umgewandelt
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(klein, "png", png);
            NativeImage bild = NativeImage.read(new ByteArrayInputStream(png.toByteArray()));
            MinecraftClient.getInstance().getTextureManager()
                    .registerTexture(ID, new NativeImageBackedTexture(() -> "bildhintergrund", bild));
            breite = w;
            hoehe = h;
        } catch (IOException e) {
            System.err.println("[BildHintergrund] Konnte " + datei + " nicht laden: " + e);
        }
    }
}
