package com.one.hospitalplusbackend.util;

public class IdGeneratorUtil {

    private IdGeneratorUtil() {}

    public static String generateMasterAdminId(Long id) {
        return "ma-id-" + String.format("%04d", id);
    }

    public static String generateHospitalId(String hospitalName, Long id) {
        String slug = AppUtil.slug(hospitalName).replace("-", "");

        String prefix = slug.length() >= 3
                ? slug.substring(0, 3)
                : slug;

        return prefix + "-" + String.format("%04d", id);
    }
}