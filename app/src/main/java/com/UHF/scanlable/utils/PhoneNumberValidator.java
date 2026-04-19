package com.UHF.scanlable.utils;

import android.content.Context;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

public class PhoneNumberValidator {

    private static final Map<String, Integer> MIN_LENGTH_MAP = new HashMap<>();
    private static final Map<String, Integer> MAX_LENGTH_MAP = new HashMap<>();

    static {
        // Africa
        MIN_LENGTH_MAP.put("213", 9); MAX_LENGTH_MAP.put("213", 9); // Algeria
        MIN_LENGTH_MAP.put("244", 9); MAX_LENGTH_MAP.put("244", 9); // Angola
        MIN_LENGTH_MAP.put("229", 8); MAX_LENGTH_MAP.put("229", 8); // Benin
        MIN_LENGTH_MAP.put("267", 7); MAX_LENGTH_MAP.put("267", 8); // Botswana
        MIN_LENGTH_MAP.put("226", 8); MAX_LENGTH_MAP.put("226", 8); // Burkina Faso
        MIN_LENGTH_MAP.put("257", 8); MAX_LENGTH_MAP.put("257", 8); // Burundi
        MIN_LENGTH_MAP.put("237", 8); MAX_LENGTH_MAP.put("237", 9); // Cameroon
        MIN_LENGTH_MAP.put("238", 7); MAX_LENGTH_MAP.put("238", 7); // Cape Verde
        MIN_LENGTH_MAP.put("236", 8); MAX_LENGTH_MAP.put("236", 8); // Central African Republic
        MIN_LENGTH_MAP.put("235", 8); MAX_LENGTH_MAP.put("235", 8); // Chad
        MIN_LENGTH_MAP.put("242", 9); MAX_LENGTH_MAP.put("242", 9); // Congo
        MIN_LENGTH_MAP.put("243", 9); MAX_LENGTH_MAP.put("243", 9); // DR Congo
        MIN_LENGTH_MAP.put("253", 8); MAX_LENGTH_MAP.put("253", 8); // Djibouti
        MIN_LENGTH_MAP.put("20", 10); MAX_LENGTH_MAP.put("20", 10); // Egypt
        MIN_LENGTH_MAP.put("240", 9); MAX_LENGTH_MAP.put("240", 9); // Equatorial Guinea
        MIN_LENGTH_MAP.put("291", 7); MAX_LENGTH_MAP.put("291", 7); // Eritrea
        MIN_LENGTH_MAP.put("251", 9); MAX_LENGTH_MAP.put("251", 9); // Ethiopia
        MIN_LENGTH_MAP.put("241", 7); MAX_LENGTH_MAP.put("241", 7); // Gabon
        MIN_LENGTH_MAP.put("220", 7); MAX_LENGTH_MAP.put("220", 7); // Gambia
        MIN_LENGTH_MAP.put("233", 9); MAX_LENGTH_MAP.put("233", 9); // Ghana
        MIN_LENGTH_MAP.put("224", 8); MAX_LENGTH_MAP.put("224", 9); // Guinea
        MIN_LENGTH_MAP.put("245", 9); MAX_LENGTH_MAP.put("245", 9); // Guinea-Bissau
        MIN_LENGTH_MAP.put("254", 9); MAX_LENGTH_MAP.put("254", 10); // Kenya
        MIN_LENGTH_MAP.put("266", 8); MAX_LENGTH_MAP.put("266", 8); // Lesotho
        MIN_LENGTH_MAP.put("231", 7); MAX_LENGTH_MAP.put("231", 8); // Liberia
        MIN_LENGTH_MAP.put("218", 9); MAX_LENGTH_MAP.put("218", 9); // Libya
        MIN_LENGTH_MAP.put("261", 9); MAX_LENGTH_MAP.put("261", 10); // Madagascar
        MIN_LENGTH_MAP.put("265", 9); MAX_LENGTH_MAP.put("265", 9); // Malawi
        MIN_LENGTH_MAP.put("223", 8); MAX_LENGTH_MAP.put("223", 8); // Mali
        MIN_LENGTH_MAP.put("222", 8); MAX_LENGTH_MAP.put("222", 8); // Mauritania
        MIN_LENGTH_MAP.put("230", 7); MAX_LENGTH_MAP.put("230", 8); // Mauritius
        MIN_LENGTH_MAP.put("212", 9); MAX_LENGTH_MAP.put("212", 9); // Morocco
        MIN_LENGTH_MAP.put("258", 9); MAX_LENGTH_MAP.put("258", 9); // Mozambique
        MIN_LENGTH_MAP.put("264", 9); MAX_LENGTH_MAP.put("264", 9); // Namibia
        MIN_LENGTH_MAP.put("227", 8); MAX_LENGTH_MAP.put("227", 8); // Niger
        MIN_LENGTH_MAP.put("234", 10); MAX_LENGTH_MAP.put("234", 10); // Nigeria
        MIN_LENGTH_MAP.put("249", 9); MAX_LENGTH_MAP.put("249", 9); // Sudan
        MIN_LENGTH_MAP.put("252", 9); MAX_LENGTH_MAP.put("252", 9); // Somalia
        MIN_LENGTH_MAP.put("27", 9); MAX_LENGTH_MAP.put("27", 9); // South Africa
        MIN_LENGTH_MAP.put("211", 9); MAX_LENGTH_MAP.put("211", 9); // South Sudan
        MIN_LENGTH_MAP.put("255", 9); MAX_LENGTH_MAP.put("255", 9); // Tanzania
        MIN_LENGTH_MAP.put("228", 8); MAX_LENGTH_MAP.put("228", 8); // Togo
        MIN_LENGTH_MAP.put("216", 8); MAX_LENGTH_MAP.put("216", 8); // Tunisia
        MIN_LENGTH_MAP.put("256", 9); MAX_LENGTH_MAP.put("256", 9); // Uganda
        MIN_LENGTH_MAP.put("260", 9); MAX_LENGTH_MAP.put("260", 9); // Zambia
        MIN_LENGTH_MAP.put("263", 9); MAX_LENGTH_MAP.put("263", 9); // Zimbabwe
        MIN_LENGTH_MAP.put("269", 7); MAX_LENGTH_MAP.put("269", 7); // Comoros
        MIN_LENGTH_MAP.put("225", 8); MAX_LENGTH_MAP.put("225", 10); // Côte d'Ivoire (Ivory Coast)
        MIN_LENGTH_MAP.put("291", 7); MAX_LENGTH_MAP.put("291", 7); // Eritrea
        MIN_LENGTH_MAP.put("240", 9); MAX_LENGTH_MAP.put("240", 9); // Equatorial Guinea
        MIN_LENGTH_MAP.put("592", 7); MAX_LENGTH_MAP.put("592", 7); // Guyana
        MIN_LENGTH_MAP.put("231", 7); MAX_LENGTH_MAP.put("231", 8); // Liberia
        MIN_LENGTH_MAP.put("266", 8); MAX_LENGTH_MAP.put("266", 8); // Lesotho
        MIN_LENGTH_MAP.put("265", 9); MAX_LENGTH_MAP.put("265", 9); // Malawi
        MIN_LENGTH_MAP.put("223", 8); MAX_LENGTH_MAP.put("223", 8); // Mali
        MIN_LENGTH_MAP.put("230", 7); MAX_LENGTH_MAP.put("230", 8); // Mauritius
        MIN_LENGTH_MAP.put("227", 8); MAX_LENGTH_MAP.put("227", 8); // Niger
        MIN_LENGTH_MAP.put("248", 7); MAX_LENGTH_MAP.put("248", 7); // Seychelles
        MIN_LENGTH_MAP.put("232", 8); MAX_LENGTH_MAP.put("232", 8); // Sierra Leone
        MIN_LENGTH_MAP.put("597", 7); MAX_LENGTH_MAP.put("597", 7); // Suriname
        MIN_LENGTH_MAP.put("268", 8); MAX_LENGTH_MAP.put("268", 8); // Eswatini
        MIN_LENGTH_MAP.put("228", 8); MAX_LENGTH_MAP.put("228", 8); // Togo

        // Americas
        MIN_LENGTH_MAP.put("1", 10); MAX_LENGTH_MAP.put("1", 10); // US/Canada
        MIN_LENGTH_MAP.put("54", 10); MAX_LENGTH_MAP.put("54", 10); // Argentina
        MIN_LENGTH_MAP.put("591", 8); MAX_LENGTH_MAP.put("591", 8); // Bolivia
        MIN_LENGTH_MAP.put("55", 11); MAX_LENGTH_MAP.put("55", 11); // Brazil
        MIN_LENGTH_MAP.put("56", 9); MAX_LENGTH_MAP.put("56", 9); // Chile
        MIN_LENGTH_MAP.put("57", 10); MAX_LENGTH_MAP.put("57", 10); // Colombia
        MIN_LENGTH_MAP.put("506", 8); MAX_LENGTH_MAP.put("506", 8); // Costa Rica
        MIN_LENGTH_MAP.put("53", 8); MAX_LENGTH_MAP.put("53", 8); // Cuba
        MIN_LENGTH_MAP.put("599", 7); MAX_LENGTH_MAP.put("599", 7); // Curaçao
        MIN_LENGTH_MAP.put("509", 8); MAX_LENGTH_MAP.put("509", 8); // Haiti
        MIN_LENGTH_MAP.put("504", 8); MAX_LENGTH_MAP.put("504", 8); // Honduras
        MIN_LENGTH_MAP.put("52", 10); MAX_LENGTH_MAP.put("52", 10); // Mexico
        MIN_LENGTH_MAP.put("505", 8); MAX_LENGTH_MAP.put("505", 8); // Nicaragua
        MIN_LENGTH_MAP.put("507", 8); MAX_LENGTH_MAP.put("507", 8); // Panama
        MIN_LENGTH_MAP.put("51", 9); MAX_LENGTH_MAP.put("51", 9); // Peru
        MIN_LENGTH_MAP.put("595", 9); MAX_LENGTH_MAP.put("595", 9); // Paraguay
        MIN_LENGTH_MAP.put("598", 8); MAX_LENGTH_MAP.put("598", 8); // Uruguay
        MIN_LENGTH_MAP.put("58", 10); MAX_LENGTH_MAP.put("58", 10); // Venezuela
        MIN_LENGTH_MAP.put("250", 9); MAX_LENGTH_MAP.put("250", 9); // Rwanda
        MIN_LENGTH_MAP.put("221", 9); MAX_LENGTH_MAP.put("221", 9); // Senegal
        MIN_LENGTH_MAP.put("677", 7); MAX_LENGTH_MAP.put("677", 7); // Solomon Islands
        MIN_LENGTH_MAP.put("239", 7); MAX_LENGTH_MAP.put("239", 7); // Sao Tome and Principe


        // Asia
        MIN_LENGTH_MAP.put("92", 10); MAX_LENGTH_MAP.put("92", 10); // Pakistan
        MIN_LENGTH_MAP.put("93", 9); MAX_LENGTH_MAP.put("93", 9); // Afghanistan
        MIN_LENGTH_MAP.put("973", 8); MAX_LENGTH_MAP.put("973", 8); // Bahrain
        MIN_LENGTH_MAP.put("880", 10); MAX_LENGTH_MAP.put("880", 10); // Bangladesh
        MIN_LENGTH_MAP.put("975", 8); MAX_LENGTH_MAP.put("975", 8); // Bhutan
        MIN_LENGTH_MAP.put("95", 9); MAX_LENGTH_MAP.put("95", 9); // Myanmar
        MIN_LENGTH_MAP.put("86", 11); MAX_LENGTH_MAP.put("86", 11); // China
        MIN_LENGTH_MAP.put("855", 9); MAX_LENGTH_MAP.put("855", 9); // Cambodia
        MIN_LENGTH_MAP.put("974", 8); MAX_LENGTH_MAP.put("974", 8); // Qatar
        MIN_LENGTH_MAP.put("968", 8); MAX_LENGTH_MAP.put("968", 8); // Oman
        MIN_LENGTH_MAP.put("965", 8); MAX_LENGTH_MAP.put("965", 8); // Kuwait
        MIN_LENGTH_MAP.put("852", 8); MAX_LENGTH_MAP.put("852", 8); // Hong Kong
        MIN_LENGTH_MAP.put("853", 8); MAX_LENGTH_MAP.put("853", 8); // Macau
        MIN_LENGTH_MAP.put("62", 10); MAX_LENGTH_MAP.put("62", 12); // Indonesia
        MIN_LENGTH_MAP.put("98", 10); MAX_LENGTH_MAP.put("98", 10); // Iran
        MIN_LENGTH_MAP.put("964", 10); MAX_LENGTH_MAP.put("964", 10); // Iraq
        MIN_LENGTH_MAP.put("91", 10); MAX_LENGTH_MAP.put("91", 10); // India
        MIN_LENGTH_MAP.put("962", 9); MAX_LENGTH_MAP.put("962", 9); // Jordan
        MIN_LENGTH_MAP.put("81", 10); MAX_LENGTH_MAP.put("81", 10); // Japan
        MIN_LENGTH_MAP.put("966", 9); MAX_LENGTH_MAP.put("966", 9); // Saudi Arabia
        MIN_LENGTH_MAP.put("65", 8); MAX_LENGTH_MAP.put("65", 8); // Singapore
        MIN_LENGTH_MAP.put("82", 10); MAX_LENGTH_MAP.put("82", 10); // South Korea
        MIN_LENGTH_MAP.put("94", 9); MAX_LENGTH_MAP.put("94", 10); // Sri Lanka
        MIN_LENGTH_MAP.put("963", 9); MAX_LENGTH_MAP.put("963", 9); // Syria
        MIN_LENGTH_MAP.put("886", 9); MAX_LENGTH_MAP.put("886", 9); // Taiwan
        MIN_LENGTH_MAP.put("66", 9); MAX_LENGTH_MAP.put("66", 9); // Thailand
        MIN_LENGTH_MAP.put("90", 10); MAX_LENGTH_MAP.put("90", 10); // Turkey
        MIN_LENGTH_MAP.put("992", 9); MAX_LENGTH_MAP.put("992", 9); // Tajikistan
        MIN_LENGTH_MAP.put("670", 7); MAX_LENGTH_MAP.put("670", 7); // Timor-Leste
        MIN_LENGTH_MAP.put("993", 8); MAX_LENGTH_MAP.put("993", 8); // Turkmenistan
        MIN_LENGTH_MAP.put("971", 9); MAX_LENGTH_MAP.put("971", 9); // UAE
        MIN_LENGTH_MAP.put("998", 9); MAX_LENGTH_MAP.put("998", 9); // Uzbekistan
        MIN_LENGTH_MAP.put("84", 9); MAX_LENGTH_MAP.put("84", 9); // Vietnam
        MIN_LENGTH_MAP.put("967", 9); MAX_LENGTH_MAP.put("967", 9); // Yemen
        MIN_LENGTH_MAP.put("994", 9); MAX_LENGTH_MAP.put("994", 9); // Azerbaijan
        MIN_LENGTH_MAP.put("673", 7); MAX_LENGTH_MAP.put("673", 7); // Brunei
        MIN_LENGTH_MAP.put("855", 8); MAX_LENGTH_MAP.put("855", 9); // Cambodia
        MIN_LENGTH_MAP.put("996", 9); MAX_LENGTH_MAP.put("996", 9); // Kyrgyzstan
        MIN_LENGTH_MAP.put("856", 8); MAX_LENGTH_MAP.put("856", 10); // Laos
        MIN_LENGTH_MAP.put("960", 7); MAX_LENGTH_MAP.put("960", 7); // Maldives
        MIN_LENGTH_MAP.put("976", 8); MAX_LENGTH_MAP.put("976", 8); // Mongolia
        MIN_LENGTH_MAP.put("977", 10); MAX_LENGTH_MAP.put("977", 10); // Nepal
        MIN_LENGTH_MAP.put("674", 7); MAX_LENGTH_MAP.put("674", 7); // Nauru
        MIN_LENGTH_MAP.put("975", 8); MAX_LENGTH_MAP.put("975", 8); // Bhutan
        MIN_LENGTH_MAP.put("63", 10); MAX_LENGTH_MAP.put("63", 10); // Philippines
        MIN_LENGTH_MAP.put("966", 9); MAX_LENGTH_MAP.put("966", 9); // Saudi Arabia
        MIN_LENGTH_MAP.put("65", 8); MAX_LENGTH_MAP.put("65", 8); // Singapore
        MIN_LENGTH_MAP.put("94", 9); MAX_LENGTH_MAP.put("94", 9); // Sri Lanka

        // Europe
        MIN_LENGTH_MAP.put("355", 9); MAX_LENGTH_MAP.put("355", 9); // Albania
        MIN_LENGTH_MAP.put("374", 8); MAX_LENGTH_MAP.put("374", 8); // Armenia
        MIN_LENGTH_MAP.put("43", 10); MAX_LENGTH_MAP.put("43", 10); // Austria
        MIN_LENGTH_MAP.put("32", 9); MAX_LENGTH_MAP.put("32", 9); // Belgium
        MIN_LENGTH_MAP.put("359", 9); MAX_LENGTH_MAP.put("359", 9); // Bulgaria
        MIN_LENGTH_MAP.put("387", 8); MAX_LENGTH_MAP.put("387", 8); // Bosnia
        MIN_LENGTH_MAP.put("385", 9); MAX_LENGTH_MAP.put("385", 9); // Croatia
        MIN_LENGTH_MAP.put("357", 8); MAX_LENGTH_MAP.put("357", 8); // Cyprus
        MIN_LENGTH_MAP.put("420", 9); MAX_LENGTH_MAP.put("420", 9); // Czechia
        MIN_LENGTH_MAP.put("45", 8); MAX_LENGTH_MAP.put("45", 8); // Denmark
        MIN_LENGTH_MAP.put("372", 8); MAX_LENGTH_MAP.put("372", 8); // Estonia
        MIN_LENGTH_MAP.put("358", 10); MAX_LENGTH_MAP.put("358", 10); // Finland
        MIN_LENGTH_MAP.put("33", 9); MAX_LENGTH_MAP.put("33", 9); // France
        MIN_LENGTH_MAP.put("995", 9); MAX_LENGTH_MAP.put("995", 9); // Georgia
        MIN_LENGTH_MAP.put("49", 10); MAX_LENGTH_MAP.put("49", 11); // Germany
        MIN_LENGTH_MAP.put("30", 10); MAX_LENGTH_MAP.put("30", 10); // Greece
        MIN_LENGTH_MAP.put("36", 9); MAX_LENGTH_MAP.put("36", 9); // Hungary
        MIN_LENGTH_MAP.put("354", 7); MAX_LENGTH_MAP.put("354", 7); // Iceland
        MIN_LENGTH_MAP.put("353", 9); MAX_LENGTH_MAP.put("353", 9); // Ireland
        MIN_LENGTH_MAP.put("39", 10); MAX_LENGTH_MAP.put("39", 10); // Italy
        MIN_LENGTH_MAP.put("370", 8); MAX_LENGTH_MAP.put("370", 8); // Lithuania
        MIN_LENGTH_MAP.put("352", 9); MAX_LENGTH_MAP.put("352", 9); // Luxembourg
        MIN_LENGTH_MAP.put("356", 8); MAX_LENGTH_MAP.put("356", 8); // Malta
        MIN_LENGTH_MAP.put("31", 9); MAX_LENGTH_MAP.put("31", 9); // Netherlands
        MIN_LENGTH_MAP.put("47", 8); MAX_LENGTH_MAP.put("47", 8); // Norway
        MIN_LENGTH_MAP.put("48", 9); MAX_LENGTH_MAP.put("48", 9); // Poland
        MIN_LENGTH_MAP.put("351", 9); MAX_LENGTH_MAP.put("351", 9); // Portugal
        MIN_LENGTH_MAP.put("40", 9); MAX_LENGTH_MAP.put("40", 9); // Romania
        MIN_LENGTH_MAP.put("7", 10); MAX_LENGTH_MAP.put("7", 10); // Russia/Kazakhstan
        MIN_LENGTH_MAP.put("381", 9); MAX_LENGTH_MAP.put("381", 9); // Serbia
        MIN_LENGTH_MAP.put("421", 9); MAX_LENGTH_MAP.put("421", 9); // Slovakia
        MIN_LENGTH_MAP.put("386", 8); MAX_LENGTH_MAP.put("386", 8); // Slovenia
        MIN_LENGTH_MAP.put("34", 9); MAX_LENGTH_MAP.put("34", 9); // Spain
        MIN_LENGTH_MAP.put("46", 9); MAX_LENGTH_MAP.put("46", 9); // Sweden
        MIN_LENGTH_MAP.put("41", 9); MAX_LENGTH_MAP.put("41", 9); // Switzerland
        MIN_LENGTH_MAP.put("380", 9); MAX_LENGTH_MAP.put("380", 9); // Ukraine
        MIN_LENGTH_MAP.put("44", 10); MAX_LENGTH_MAP.put("44", 10); // UK
        MIN_LENGTH_MAP.put("376", 6); MAX_LENGTH_MAP.put("376", 6); // Andorra
        MIN_LENGTH_MAP.put("387", 8); MAX_LENGTH_MAP.put("387", 8); // Bosnia and Herzegovina
        MIN_LENGTH_MAP.put("382", 8); MAX_LENGTH_MAP.put("382", 8); // Montenegro
        MIN_LENGTH_MAP.put("377", 8); MAX_LENGTH_MAP.put("377", 9); // Monaco
        MIN_LENGTH_MAP.put("389", 8); MAX_LENGTH_MAP.put("389", 8); // North Macedonia
        MIN_LENGTH_MAP.put("378", 10); MAX_LENGTH_MAP.put("378", 10); // San Marino
        MIN_LENGTH_MAP.put("381", 9); MAX_LENGTH_MAP.put("381", 9); // Serbia
        MIN_LENGTH_MAP.put("386", 8); MAX_LENGTH_MAP.put("386", 8); // Slovenia
        MIN_LENGTH_MAP.put("423", 7); MAX_LENGTH_MAP.put("423", 7); // Liechtenstein

        // Caribbean & Others
        MIN_LENGTH_MAP.put("501", 7); MAX_LENGTH_MAP.put("501", 7); // Belize
        MIN_LENGTH_MAP.put("590", 9); MAX_LENGTH_MAP.put("590", 9); // Guadeloupe
        MIN_LENGTH_MAP.put("594", 9); MAX_LENGTH_MAP.put("594", 9); // French Guiana
        MIN_LENGTH_MAP.put("596", 9); MAX_LENGTH_MAP.put("596", 9); // Martinique
        MIN_LENGTH_MAP.put("670", 7); MAX_LENGTH_MAP.put("670", 7); // Timor-Leste
        MIN_LENGTH_MAP.put("690", 4); MAX_LENGTH_MAP.put("690", 4); // Tokelau
        MIN_LENGTH_MAP.put("850", 9); MAX_LENGTH_MAP.put("850", 9); // North Korea

        // Oceania
        MIN_LENGTH_MAP.put("61", 9); MAX_LENGTH_MAP.put("61", 9); // Australia
        MIN_LENGTH_MAP.put("679", 7); MAX_LENGTH_MAP.put("679", 7); // Fiji
        MIN_LENGTH_MAP.put("688", 5); MAX_LENGTH_MAP.put("688", 5); // Tuvalu
        MIN_LENGTH_MAP.put("676", 5); MAX_LENGTH_MAP.put("676", 5); // Tonga
        MIN_LENGTH_MAP.put("685", 7); MAX_LENGTH_MAP.put("685", 7); // Samoa
        MIN_LENGTH_MAP.put("678", 7); MAX_LENGTH_MAP.put("678", 7); // Vanuatu
        MIN_LENGTH_MAP.put("687", 6); MAX_LENGTH_MAP.put("687", 6); // New Caledonia
        MIN_LENGTH_MAP.put("689", 6); MAX_LENGTH_MAP.put("689", 6); // French Polynesia
        MIN_LENGTH_MAP.put("64", 8); MAX_LENGTH_MAP.put("64", 10); // New Zealand
        MIN_LENGTH_MAP.put("672", 5); MAX_LENGTH_MAP.put("672", 5); // Australian External Territories

        // Others
        MIN_LENGTH_MAP.put("970", 9); MAX_LENGTH_MAP.put("970", 9); // Palestine
        MIN_LENGTH_MAP.put("373", 8); MAX_LENGTH_MAP.put("373", 8); // Moldova
        MIN_LENGTH_MAP.put("371", 8); MAX_LENGTH_MAP.put("371", 8); // Latvia
        MIN_LENGTH_MAP.put("376", 6); MAX_LENGTH_MAP.put("376", 6); // Andorra
        MIN_LENGTH_MAP.put("378", 10); MAX_LENGTH_MAP.put("378", 10); // San Marino
        MIN_LENGTH_MAP.put("39", 10); MAX_LENGTH_MAP.put("39", 10); // Vatican City (same as Italy)
        MIN_LENGTH_MAP.put("423", 7); MAX_LENGTH_MAP.put("423", 7); // Liechtenstein
        MIN_LENGTH_MAP.put("352", 9); MAX_LENGTH_MAP.put("352", 9); // Luxembourg (already listed)
    }

    public static String extractNumericCode(String displayCode) {
        if (displayCode == null) return "";
        String digits = displayCode.replaceAll("[^+\\d]", "");
        if (digits.startsWith("+")) {
            return digits.substring(1);
        }
        return digits;
    }

    public static boolean isValidPhoneNumber(Context context, String countryCodeStr, String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) return false;
        if (!phoneNumber.matches("\\d+")) return false;

        String numericCode = extractNumericCode(countryCodeStr);
        if (numericCode.isEmpty()) return false;

        Integer minLen = MIN_LENGTH_MAP.get(numericCode);
        Integer maxLen = MAX_LENGTH_MAP.get(numericCode);

        if (minLen == null || maxLen == null) {
            // Fallback for any missing country: 6–15 digits
            boolean isValid = phoneNumber.length() >= 6 && phoneNumber.length() <= 15;
            if (!isValid && context != null) {
                Toast.makeText(context, "Invalid phone number for " + countryCodeStr, Toast.LENGTH_SHORT).show();
            }
            return isValid;
        }

        int len = phoneNumber.length();
        boolean isValid = len >= minLen && len <= maxLen;

        // Show toast message only when validation fails
        if (!isValid && context != null) {
            Toast.makeText(context, "Invalid phone number for " + countryCodeStr, Toast.LENGTH_SHORT).show();
        }

        return isValid;
    }

    /**
     * Additional method to validate and restrict input length for specific countries
     * This can be used with TextWatcher to prevent entering more than allowed digits
     */
    public static int getMaxAllowedLength(String countryCodeStr) {
        String numericCode = extractNumericCode(countryCodeStr);
        if (numericCode.isEmpty()) return 15; // default max

        Integer maxLen = MAX_LENGTH_MAP.get(numericCode);
        return maxLen != null ? maxLen : 15;
    }

    /**
     * Check if a country has fixed length (min == max)
     */
    public static boolean hasFixedLength(String countryCodeStr) {
        String numericCode = extractNumericCode(countryCodeStr);
        if (numericCode.isEmpty()) return false;

        Integer minLen = MIN_LENGTH_MAP.get(numericCode);
        Integer maxLen = MAX_LENGTH_MAP.get(numericCode);

        return minLen != null && maxLen != null && minLen.equals(maxLen);
    }
}