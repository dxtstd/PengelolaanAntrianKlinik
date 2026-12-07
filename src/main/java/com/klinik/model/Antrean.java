package com.klinik.model;

import java.time.LocalDate;

public class Antrean {
  private int idAntrean;
  private Pasien pasien;
  private Dokter dokter;
  private Petugas petugas;
  private int nomorAntrean;
  private LocalDate tanggalAntrean;
  private String status;

  public Antrean() {
  }

  public Antrean(
      int idAntrean,
      Pasien pasien,
      Dokter dokter,
      Petugas petugas,
      int nomorAntrean,
      LocalDate tanggalAntrean,
      String status
  ) {
    this.idAntrean = idAntrean;
    this.pasien = pasien;
    this.dokter = dokter;
    this.petugas = petugas;
    this.nomorAntrean = nomorAntrean;
    this.tanggalAntrean = tanggalAntrean;
    this.status = status;
  }

  public int getIdAntrean() {
    return idAntrean;
  }

  public void setIdAntrean(int idAntrean) {
    this.idAntrean = idAntrean;
  }

  public Pasien getPasien() {
    return pasien;
  }

  public void setPasien(Pasien pasien) {
    this.pasien = pasien;
  }

  public Dokter getDokter() {
    return dokter;
  }

  public void setDokter(Dokter dokter) {
    this.dokter = dokter;
  }

  public Petugas getPetugas() {
    return petugas;
  }

  public void setPetugas(Petugas petugas) {
    this.petugas = petugas;
  }

  public int getNomorAntrean() {
    return nomorAntrean;
  }

  public void setNomorAntrean(int nomorAntrean) {
    this.nomorAntrean = nomorAntrean;
  }

  public LocalDate getTanggalAntrean() {
    return tanggalAntrean;
  }

  public void setTanggalAntrean(LocalDate tanggalAntrean) {
    this.tanggalAntrean = tanggalAntrean;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }
}
