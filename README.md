# Battleship JavaFX + MySQL

Энэ project нь Java Maven, JavaFX, MySQL ашигласан 10x10 Battleship тоглоом юм.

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
4. Direction товчоор horizontal/vertical сольж болно.
5. Player 1 дуусмагц Player 2 байрлуулна.
6. Бүх онгоц байрласан дараа тоглоом `playing` төлөвт орно.
7. Баруун талын board дээр дарж эсрэг тал руу буудна.
8. `miss` бол ээлж шилжинэ, `hit` эсвэл `sunk` бол дахин буудна.
9. Бүх онгоцыг сөнөөсөн тоглогч ялна.

## Тэмдэглэгээ

- O = Хоосон / miss
- X = Шархдсан / hit
- S = Сөнөсөн / sunk

## Project бүтэц

- `model` — entity болон enum class-ууд
- `dao` — MySQL CRUD query
- `service` — game logic
- `controller` — JavaFX controller
- `resources` — FXML UI файлууд
- `database/schema.sql` — MySQL schema
