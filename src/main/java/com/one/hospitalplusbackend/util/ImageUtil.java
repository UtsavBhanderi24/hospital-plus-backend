package com.one.hospitalplusbackend.util;

import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ImageUtil {

    private static final int MAX_WIDTH = 800;

    private ImageUtil() {
    }

    public static byte[] compressImageToPng(MultipartFile file) {
        try {
            BufferedImage originalImage = ImageIO.read(file.getInputStream());

            if (originalImage == null) {
                throw new RuntimeException("Invalid image file");
            }

            int targetWidth = Math.min(originalImage.getWidth(), MAX_WIDTH);
            int targetHeight = calculateHeight(
                    originalImage.getWidth(),
                    originalImage.getHeight(),
                    targetWidth
            );

            BufferedImage resizedImage = new BufferedImage(
                    targetWidth,
                    targetHeight,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D graphics = resizedImage.createGraphics();

            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            graphics.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            graphics.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            graphics.drawImage(
                    originalImage,
                    0,
                    0,
                    targetWidth,
                    targetHeight,
                    null
            );

            graphics.dispose();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            ImageIO.write(resizedImage, "png", outputStream);

            return outputStream.toByteArray();

        } catch (IOException ex) {
            throw new RuntimeException("Failed to compress image");
        }
    }

    private static int calculateHeight(
            int originalWidth,
            int originalHeight,
            int targetWidth
    ) {
        return (originalHeight * targetWidth) / originalWidth;
    }

    public static String buildHospitalImagePath(String hospitalId) {
        return "/uploads/hospitals/"
                + hospitalId
                + "/"
                + hospitalId
                + ".png";
    }

    public static String buildRoleImagePath(
            String hospitalId,
            String role,
            String roleUserId
    ) {
        return "/uploads/hospitals/"
                + hospitalId
                + "/"
                + role.toLowerCase()
                + "/"
                + roleUserId
                + ".png";
    }
}