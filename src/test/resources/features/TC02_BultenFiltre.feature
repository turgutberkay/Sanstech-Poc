@TC02 @All
Feature: TC-02 Bulten Filtre Dogrulamasi

  Background:
    Given iddaa.com bulten sayfasina gidilir
    Then sayfanin basariyla yuklendigi gorulur
    When cookie pop-up kapatilir


  @TC02-01
  Scenario: Oyun turu filtresi uygulandiginda yalnizca secilen ture ait sutunlar gorunmeli
    When "Oyun Türü" dropdownindan "Alt Üst – Toplam Gol" secilir
    Then oran sutunlari yalnizca Alt Ust turune ait degerleri icerdigi gorulur

  @TC02-02
  Scenario: Lig filtresi uygulandiginda tum satirlar secilen ligi icermeli
    When "Lig Seçimi" filtresinden "Türkiye Kupası" secilir
    And filtrele butonuna basilir
    Then tüm satirlar "Türkiye Kupası" ligini icerdigi gorulur
    When mevcut mac sayisi kaydedilir
    And "Lig Seçimi" filtresi temizlenir
    And filtrele butonuna basilir
    Then mac sayisi filtre oncesi degere esit veya daha fazla oldugu gorulur
