# Battleship JavaFX + MySQL

Энэ project нь Java Maven, JavaFX, MySQL ашигласан **11x11 (0-10) онгоцны тулаан** тоглоом юм.

## Онгоцууд

Онгоц бүр шулуун шугам биш, олон нүдтэй дүрс (`PlaneShape`). Хамар `N`, далавч `W`, их бие `B`, сүүл `T`:

```
Тагнуулын (4)   Сөнөөгч (5)   Бөмбөгдөгч (8)   Тээврийн (10)
    .N.             .N.            .N.            ..N..
    WBW             WBW            WBW            WWBWW
                    .T.            .B.            ..B..
                                   TTT            .TTT.
```

`Чиглэл` товч онгоцыг ↑ → ↓ ← дөрвөн зүг рүү 90°-аар эргүүлнэ. Талбар дээр хулгана аваачихад
онгоцны сүүдэр харагдана: ногоон = тавьж болно, улаан = багтахгүй/давхцаж байна.

## Шаардлага

- Java 21+
- Maven 3.9+
- MySQL 8+

## Database setup

1. MySQL ажиллаж байгаа эсэхийг шалгана.
2. `database/schema.sql` файлыг MySQL дээр ажиллуулна.

```bash
mysql -u root -p < database/schema.sql
```

3. `src/main/java/mn/battleship/config/DatabaseConfig.java` файл дээр MySQL username/password тохируулна.

```java
public static final String USER = "root";
public static final String PASSWORD = "password";
```

## Run

```bash
mvn clean javafx:run
```

## Тоглох заавар

1. Main Menu → Тоглоом эхлүүлэх.
2. Player 1, Player 2 нэрээ оруулна.
3. Player 1 өөрийн зүүн талын board дээр онгоцоо байрлуулна.
4. `Чиглэл` товчоор онгоцыг 4 зүг рүү эргүүлнэ.
5. Player 1 дуусмагц Player 2 байрлуулна.
6. Бүх онгоц байрласан дараа тоглоом `playing` төлөвт орно.
7. Баруун талын board дээр дарж эсрэг тал руу буудна.
8. `miss` бол ээлж шилжинэ, `hit` эсвэл `sunk` бол дахин буудна.
9. Бүх онгоцыг сөнөөсөн тоглогч ялна.

## Тэмдэглэгээ

- O = Хоосон / miss
- X = Онссон / hit
- ✈ = өөрийн онгоцны хамар
- S = Сөнөсөн / sunk

## Project бүтэц

- `model` — entity болон enum class-ууд
- `dao` — MySQL CRUD query
- `service` — game logic
- `controller` — JavaFX controller
- `resources` — FXML UI файлууд
- `database/schema.sql` — MySQL schema
