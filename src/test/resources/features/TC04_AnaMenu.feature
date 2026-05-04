@TC04 @All
Feature: TC-04 Ana Sayfa Menu ve Section Dogrulamasi

  Background:
    Given iddaa.com ana sayfasına gidildi
    And cookie pop-up kapatilir
    And sayfanin basariyla yuklendigi gorulur

  @TC04-01
  Scenario Outline: Nav linkleri tıklanabilir ve dogru URL'e yonlendirilmeli
    Then "<link>" nav linki gorunur ve tiklanabilir oldugu dogrulanir
    When "<link>" nav linkine tiklanir
    Then mevcut URL "<urlParca>" ifadesini icerdigi gorulur

    Examples:
      | link              | urlParca         |
      | Bülten            | program          |
      | Canlı Sonuçlar    | canli-skor       |
      | Yazar Yorumları   | yazar-yorumlari  |
      | Popüler Bahisler  | populer-bahisler |
      | Kolay Kuponlar    | kolay-kuponlar   |
      | Spor Toto         | spor-toto        |

  @TC04-02
  Scenario: Populer Bahisler Tumunu Gor butonu dogru sayfaya yonlendirilmeli
    Then Tumunu Gor butonu gorunur ve tiklanabilir olmalidir
    When Tumunu Gor butonuna tiklanir
    Then mevcut URL "populer-bahisler" ifadesini icerdigi gorulur

  @TC04-03
  Scenario Outline: Canlı ve Bulten section sport kartlari render edilmeli
    Then "<spor>" karti Canli ve Bulten section'inda gorunur olmalidir
    Examples:
      | spor         |
      | CANLI        |
      | FUTBOL       |
      | BASKETBOL    |
      | E-FUTBOL     |
      | E-BASKETBOL  |
      | VOLEYBOL     |
      | TENİS        |
      | BUZ HOKEYİ   |
      | HENTBOL      |
      | ÖZEL ETKİNLİKLER |
