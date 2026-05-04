@TC03 @All
Feature: TC-03 Populer Bahisler Sayfasi Dogrulama

  Background:
    Given iddaa.com populer bahisler sayfasina gidilir
    And cookie pop-up kapatilir
    And sayfanin basariyla yuklendigi gorulur

  @TC03-01
  Scenario: Populer bahisler sayfasi yuklenmeli ve icerik dogrulanmali
    Then en az 1 bahis ogesi listelenmis oldugu gorulur
    And en cok 20 bahis ogesi listelenmis oldugu gorulur
    And her bahis ogesinde mac adi mevcut oldugu gorulur
    And her bahis ogesinde oran 1.00'dan buyuk oldugu gorulur
    When bahis listesi tablo formatinda loglanir
