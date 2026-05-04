@TC01 @All
Feature: TC-01 Bulten Listeleme ve Oran Dogrulama

  Background:
    Given iddaa.com bulten sayfasina gidilir
    Then sayfanin basariyla yuklendigi gorulur
    When cookie pop-up kapatilir

  @TC01-01
  Scenario: Sayfa yuklenmeli ve birden fazla mac listelenmeli
    Then listelenen mac sayisinin 1 den fazla oldugu gorulur

  @TC01-02
  Scenario: Ilk 5 macta takim isimleri ve sayisal oranlar dogrulanmali
    Then ilk 5 mac icin takim isimlerinin bos olmadigi gorulur
    And ilk 5 mac icin en az 1 sayisal oran gorunur oldugu gorulur
    And ilk 5 mac icin gecersiz oran degerleri "0.00" veya "--" ise loglandigi ve fail etmedigi gorulur
