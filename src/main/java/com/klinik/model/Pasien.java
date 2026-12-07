package com.klinik.model;

public class Pasien {
  private int idPasien;
  private String namaPasien;
  private int umur;
  private String jenisKelamin;
  private String noTelepon;
  private String alamat;

  public Pasien() {
  }

  public Pasien(
      int idPasien,
      String namaPasien,
      int umur,
      String jenisKelamin,
      String noTelepon,
      String alamat
  ) {
    this.idPasien = idPasien;
    this.namaPasien = namaPasien;
    this.umur = umur;
    this.jenisKelamin = jenisKelamin;
    this.noTelepon = noTelepon;
    this.alamat = alamat;
  }

  public int getIdPasien() {
    return idPasien;
  }

  public void setIdPasien(int idPasien) {
    this.idPasien = idPasien;
  }

  public String getNamaPasien() {
    return namaPasien;
  }

  public void setNamaPasien(String namaPasien) {
    this.namaPasien = namaPasien;
  }

  public int getUmur() {
    return umur;
  }

  public void setUmur(int umur) {
    this.umur = umur;
  }

  public String getJenisKelamin() {
    return jenisKelamin;
  }

  public void setJenisKelamin(String jenisKelamin) {
    this.jenisKelamin = jenisKelamin;
  }

  public String getNoTelepon() {
    return noTelepon;
  }

  public void setNoTelepon(String noTelepon) {
    this.noTelepon = noTelepon;
  }

  public String getAlamat() {
    return alamat;
  }

  public void setAlamat(String alamat) {
    this.alamat = alamat;
  }
}
