package com.klinik.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtil {
  private PasswordUtil() {
  }

  public static String sha256(String password) {
    if (password == null) {
      throw new IllegalArgumentException("Password tidak boleh null.");
    }

    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
      StringBuilder result = new StringBuilder();

      for (byte value : hash) {
        int unsignedValue = value & 0xff;
        result.append(Character.forDigit(unsignedValue >>> 4, 16));
        result.append(Character.forDigit(unsignedValue & 0x0f, 16));
      }

      return result.toString();
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", exception);
    }
  }
}
