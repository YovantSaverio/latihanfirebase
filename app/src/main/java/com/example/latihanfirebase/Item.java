package com.example.latihanfirebase;

public class Item {
    private String kode;
    private String nama;
    private String satuan;
    private int harga;

    public Item(){}

    public Item(String kode, String nama, String satuan, int harga){
        this.kode = kode;
        this.nama = nama;
        this.satuan = satuan;
        this.harga = harga;
    }

    public String getKode() {
        return kode;
    }

    public String getSatuan() {
        return satuan;
    }

    public int getHarga() {
        return harga;
    }

    public String getNama() {
        return nama;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }
}