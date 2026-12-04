# Preemptive EDF Chicken Farm Simulation

## Projenin Amacı

Bu proje, Gerçek Zamanlı Sistemler dersi kapsamında Java programlama dili kullanılarak geliştirilmiştir. Projenin amacı eşzamanlılık, iş parçacığı senkronizasyonu, kritik alan yönetimi ve kesintili EDF (Earliest Deadline First) algoritmasının çalışma mantığını bir tavuk çiftliği simülasyonu üzerinden göstermektir.

## Sistemin Çalışma Mantığı

- Sistemde 10 tavuk bulunmaktadır.
- Her tavuk bağımsız bir Thread olarak çalışmaktadır.
- Yemlik kapasitesi 3 tavuk ile sınırlıdır.
- Ölüm eşiğine en yakın olan tavuğa öncelik verilir.
- Daha acil bir tavuk geldiğinde gerekli durumlarda yemlikteki tavuklardan biri kovulur.
- Kovulan tavuk, yediği süreye göre kısmi tokluk kazanır.
- Bir tavuğun ölmesi diğer tavukların çalışmasını engellemez.
- Simülasyon 90 saniye boyunca devam eder.

## Kullanılan Teknolojiler

- Java 21
- Java Swing
- Thread
- ReentrantLock
- Condition
- Preemptive EDF algoritması
- Visual Studio Code
- Git ve GitHub

## Proje Dosyaları

| Dosya | Açıklama |
| --- | --- |
| Chicken.java | Tavukların durumlarını ve yaşam döngülerini yönetir. |
| FeederMonitor.java | Yemlik erişimini, EDF algoritmasını ve senkronizasyonu yönetir. |
| Dashboard.java | Gerçek zamanlı simülasyon arayüzünü oluşturur. |
| GraphPanel.java | Doygunluk grafiğini oluşturur. |
| SimulationMain.java | Programın başlangıç noktasıdır. |

## Zaman Parametreleri

- C: Tam doyma süresi
- T: Tam tok kalma süresi
- S: Açlığa dayanma süresi ve ölüm eşiği

## Test Veri Seti

| Tavuk | C | T | S |
| --- | --- | --- | --- |
| Tavuk 0 | 15 | 20 | 25 |
| Tavuk 1 | 4 | 15 | 6 |
| Tavuk 2 | 12 | 25 | 22 |
| Tavuk 3 | 5 | 12 | 7 |
| Tavuk 4 | 15 | 30 | 28 |
| Tavuk 5 | 6 | 18 | 8 |
| Tavuk 6 | 10 | 22 | 15 |
| Tavuk 7 | 3 | 10 | 4 |
| Tavuk 8 | 14 | 28 | 24 |
| Tavuk 9 | 7 | 19 | 10 |

Zorlayıcı senaryoda Tavuk 0 için S=10, Tavuk 2 için S=11 ve Tavuk 8 için S=12 olarak değiştirilmiştir.

## Simülasyon Arayüzü

Java Swing kullanılarak geliştirilen arayüzde her tavuk için üç ayrı ilerleme çubuğu bulunmaktadır.

Tavukların durumları farklı renklerle gösterilmektedir:

- Mavi: Tok (FULL)
- Yeşil: Yiyor (EATING)
- Turuncu: Acıktı (HUNGRY)
- Kırmızı: Ölü (DEAD)

Simülasyon sonunda her tavuğun 90 saniyelik doygunluk değişimi farklı renklerle çizilen bir grafik üzerinde gösterilmektedir.

## Kurulum ve Çalıştırma

Bilgisayarda Java JDK 21 kurulu olmalıdır.

Proje klasöründe terminal açılarak aşağıdaki komutlar çalıştırılır.

Derleme:

```bash
javac -encoding UTF-8 *.java
```

Çalıştırma:

```bash
java SimulationMain
```

Açılan arayüzden normal veya zorlayıcı veri seti seçilerek simülasyon başlatılabilir.

## Test Sonuçları

| Test Senaryosu | Hayatta Kalan | Ölen |
| --- | --- | --- |
| Normal veri seti | 10 | 0 |
| Zorlayıcı veri seti | 6 | 4 |

Gerçekleştirilen testlerde normal veri setinde bütün tavuklar hayatta kalmıştır. Zorlayıcı veri setinde ise Tavuk 0, Tavuk 2, Tavuk 6 ve Tavuk 8 ölmüştür.

Tavuk 6'nın S değeri değiştirilmemesine rağmen ölmesi, tavukların öncelik sıralamalarındaki değişikliklerin sistemin tamamını etkileyebildiğini göstermektedir.

## Yapay Zekâ Kullanımı

Projenin kod geliştirme, hata ayıklama ve dokümantasyon aşamalarında ChatGPT desteğinden yararlanılmıştır.

## Simülasyon Görselleri

### Canlı Simülasyon Arayüzü

10 tavuğun yeme, tokluk ve açlık sürelerinin gerçek zamanlı olarak takip edildiği simülasyon ekranı.

![Simülasyon Arayüzü](simulasyon.png)

### Normal Veri Seti Grafiği

90 saniyelik simülasyon sonucunda 10 tavuğun tamamı hayatta kalmıştır.

![Normal Veri Seti](grafik_normal.png)

### Zorlayıcı Veri Seti Grafiği

Açlığa dayanma süreleri değiştirildiğinde 4 tavuk ölmüş, 6 tavuk hayatta kalmıştır.

![Zorlayıcı Veri Seti](grafik_zor.png)
