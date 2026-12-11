package com.pms.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * T.C. Kimlik Numarası algoritması:
 * <ol>
 *   <li>11 haneli olmalı ve ilk hane 0 olmamalı,</li>
 *   <li>10. hane = ((1,3,5,7,9. hanelerin toplamı * 7) - (2,4,6,8. hanelerin toplamı)) mod 10,</li>
 *   <li>11. hane = ilk 10 hanenin toplamı mod 10.</li>
 * </ol>
 * Not: ConstraintValidator sınıfları da Spring tarafından oluşturulur; istenirse
 * constructor'ına başka bean'ler enjekte edilebilir.
 */
public class TcKimlikNoValidator implements ConstraintValidator<TcKimlikNo, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // Boşluk kontrolü @NotBlank'in görevi
        }
        return isValidTcKimlikNo(value);
    }

    public static boolean isValidTcKimlikNo(String value) {
        if (!value.matches("[1-9][0-9]{10}")) {
            return false;
        }
        int[] d = value.chars().map(c -> c - '0').toArray();
        int oddSum = d[0] + d[2] + d[4] + d[6] + d[8];
        int evenSum = d[1] + d[3] + d[5] + d[7];
        int digit10 = Math.floorMod(oddSum * 7 - evenSum, 10);
        int digit11 = (oddSum + evenSum + d[9]) % 10;
        return d[9] == digit10 && d[10] == digit11;
    }
}
