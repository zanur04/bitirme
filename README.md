# Güvenli Spring Boot Uygulaması ve Otomatik Güvenlik Testi Hattı

Kayıt, giriş ve çıkış yapılabilen bir web uygulaması.

## Güvenlik özellikleri
- Parolalar BCrypt ile saklanır (en az 15 karakter).
- 5 hatalı girişte hesap 15 dakika kilitlenir.
- Güvenlik başlıkları ve SameSite çerez ayarı vardır.

## Güvenlik testi hattı (GitHub Actions)
- MockMvc testleri
- CodeQL (statik analiz)
- OSV-Scanner (bağımlılık taraması)
- Gitleaks (sır taraması)
- OWASP ZAP (dinamik tarama)

## Çalıştırma
JDK 21 veya üstü gerekir.

    .\mvnw.cmd spring-boot:run

Ardından http://localhost:8080/register adresini açın.