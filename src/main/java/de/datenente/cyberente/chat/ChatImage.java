/*
 * MIT License
 *
 * Copyright (c) 2025 - 2026 KeksGauner, CyberEnte
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package de.datenente.cyberente.chat;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.PixelGrabber;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.command.CommandSender;

/**
 * Renders images as chat lines. Downloading (see {@link ImageDownload}) is blocking I/O: call
 * {@link #imageFromURL(String)} only from an async thread.
 */
public class ChatImage {

    private static final ImageDownload DOWNLOAD = new ImageDownload();

    // region Sending
    public static void sendComponents(CommandSender sender, List<Component> lines) {
        for (Component component : lines) {
            sender.sendMessage(component);
        }
    }

    /**
     * Resize the image
     * @param image the image
     * @param width the width
     * @param height the height
     * @return the resized image
     */
    public static BufferedImage resizedImage(Image image, int width, int height) {
        BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics2D = resizedImage.createGraphics();
        graphics2D.drawImage(image, 0, 0, width, height, null);
        graphics2D.dispose();
        return resizedImage;
    }
    // endregion

    // region Conversion
    /**
     * Download and decode an image. Blocking, call async.
     * @param imageUrl the image URL (http or https, public host only)
     * @return the image, never null
     * @throws ImageRejectedException if the URL, host, size or format is not allowed
     * @throws IOException if the download fails
     */
    public static BufferedImage imageFromURL(String imageUrl) throws IOException {
        return DOWNLOAD.image(imageUrl);
    }

    /**
     * Get the image as a list of components
     * @param image the image
     * @param width the width per line
     * @return the list of components
     */
    public static List<Component> componentList(Image image, int width) {
        return componentList(image, '\u2588', width);
    }

    public static List<Component> componentList(Image image, int width, int height) {
        return componentList(resizedImage(image, width, height), width);
    }

    /**
     * Get the image as a list of components, one component per pixel row
     * @param image the image
     * @param filler the filler character
     * @param width the width per line
     * @return the list of components
     */
    public static List<Component> componentList(Image image, char filler, int width) {
        int height = image.getHeight(null);
        int lineWidth = Math.min(width, image.getWidth(null));
        String fillerText = String.valueOf(filler);

        List<Component> colorMap = new ArrayList<>(height);
        for (int y = 0; y < height; y++) {
            TextComponent.Builder line = Component.text();
            for (int x = 0; x < lineWidth; x++) {
                Color color = getSpecificColor(image, x, y);
                line.append(Component.text(fillerText, TextColor.color(color.getRGB() & 0xFFFFFF)));
            }
            colorMap.add(line.build());
        }
        return colorMap;
    }

    /**
     * Get the specific color of the image
     * @return Color
     */
    public static Color getSpecificColor(Image image, int x, int y) {
        if (image instanceof BufferedImage bufferedImage) return new Color((bufferedImage).getRGB(x, y));
        int width = image.getWidth(null);
        int height = image.getHeight(null);
        int[] pixels = new int[width * height];
        PixelGrabber grabber = new PixelGrabber(image, 0, 0, width, height, pixels, 0, width);
        try {
            grabber.grabPixels();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Failed to grab pixel data from the image.", ex);
        }
        int c = pixels[y * width + x];
        int red = (c & 0xFF0000) >> 16;
        int green = (c & 0xFF00) >> 8;
        int blue = c & 0xFF;
        return new Color(red, green, blue);
    }
    // endregion
}
