package com.klinik.util;

import com.klinik.model.Petugas;

public final class Session {
  private static Petugas petugasAktif;

  private Session() {
  }

  public static Petugas getPetugasAktif() {
    return petugasAktif;
  }

  public static void setPetugasAktif(Petugas petugas) {
    petugasAktif = petugas;
  }

  public static void logout() {
    petugasAktif = null;
  }
}
