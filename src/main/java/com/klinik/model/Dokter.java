package com.klinik.model;

public class Dokter {
  private int idDokter;
  private Poli poli;
  private String namaDokter;
  private String spesialisasi;

  public Dokter() {
  }

  public Dokter(int idDokter, Poli poli, String namaDokter, String spesialisasi) {
    this.idDokter = idDokter;
    this.poli = poli;
    this.namaDokter = namaDokter;
    this.spesialisasi = spesialisasi;
  }

  public int getIdDokter() {
    return idDokter;
  }

  public void setIdDokter(int idDokter) {
    this.idDokter = idDokter;
  }

  public Poli getPoli() {
    return poli;
  }

  public void setPoli(Poli poli) {
    this.poli = poli;
  }

  public String getNamaDokter() {
    return namaDokter;
  }

  public void setNamaDokter(String namaDokter) {
    this.namaDokter = namaDokter;
  }

  public String getSpesialisasi() {
    return spesialisasi;
  }

  public void setSpesialisasi(String spesialisasi) {
    this.spesialisasi = spesialisasi;
  }

  @Override
  public String toString() {
    if (poli == null) {
      return namaDokter;
    }
    return namaDokter + " - " + poli.getNamaPoli();
  }
}
