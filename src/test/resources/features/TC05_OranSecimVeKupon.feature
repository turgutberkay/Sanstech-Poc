@TC05 @All
Feature: TC-05 Oran Seçimi ve Kupon Hesaplama Doğrulaması

  Background:
    Given iddaa.com bulten sayfasina gidilir
    And cookie pop-up kapatilir
    And sayfanin basariyla yuklendigi gorulur

  @TC05-01
  Scenario: Kupon oranlari adim adim matematiksel olarak dogrulanmali
    When birinci macin MS 1 oranina tiklanir
    Then kupon adedi 1 oldugu gorulur
    And toplam oran secilen MS 1 oranina esit oldugu gorulur
    When ikinci macin MS 2 oranina tiklanir
    Then kupon adedi 2 oldugu gorulur
    And toplam oran oran1 ile oran2 carpimina esit oldugu gorulur
    When ucuncu macin MS X oranina tiklanir
    Then kupon adedi 3 oldugu gorulur
    And toplam oran oran1 ile oran2 ve oran3 carpimina esit oldugu gorulur
    And maksimum kazanc toplam oran carpi 50 TL degerine esit oldugu gorulur
    When kupondan ikinci secim kaldirilir
    Then kupon adedi 2 oldugu gorulur
    And toplam oran oran1 ile oran3 carpimina esit oldugu gorulur
