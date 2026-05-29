package com.one.hospitalplusbackend.util;

public class IdGeneratorUtil {

    private IdGeneratorUtil() {
    }

    /*
     * MASTER ADMIN
     * ma-id-0001
     */
    public static String generateMasterAdminId(Long id) {
        return "ma-id-" + String.format("%04d", id);
    }

    /*
     * HOSPITAL
     * apo-ahm0001
     */
    public static String generateHospitalId(
            String hospitalName,
            String location,
            Long id
    ) {

        String hospitalSlug = AppUtil.slug(hospitalName)
                .replace("-", "");

        String locationSlug = AppUtil.slug(location)
                .replace("-", "");

        String hospitalPrefix = hospitalSlug.length() >= 3
                ? hospitalSlug.substring(0, 3)
                : hospitalSlug;

        String locationPrefix = locationSlug.length() >= 3
                ? locationSlug.substring(0, 3)
                : locationSlug;

        return hospitalPrefix
                + "-"
                + locationPrefix
                + String.format("%04d", id);
    }

    /*
     * DOCTOR
     * dr-0001
     */
    public static String generateDoctorId(Long id) {
        return "dr-" + String.format("%04d", id);
    }

    /*
     * RECEPTION
     * rec-0001
     */
    public static String generateReceptionId(Long id) {
        return "rec-" + String.format("%04d", id);
    }

    /*
     * PHARMACY
     * phar-0001
     */
    public static String generatePharmacyId(Long id) {
        return "phar-" + String.format("%04d", id);
    }

    /*
     * LAB
     * lab-0001
     */
    public static String generateLabId(Long id) {
        return "lab-" + String.format("%04d", id);
    }

    /*
     * BILLING
     * bill-0001
     */
    public static String generateBillingId(Long id) {
        return "bill-" + String.format("%04d", id);
    }

    /*
     * ADMIN / MANAGEMENT
     * adm-0001
     */
    public static String generateAdminId(Long id) {
        return "adm-" + String.format("%04d", id);
    }
}