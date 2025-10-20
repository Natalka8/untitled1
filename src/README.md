# Hibernate Movie Project

## Problems in the database structure

### 1. Absence of a Foreign Key in film_text
**Таблица:** film_text
**Поле:** film_id
**Проблема:** Нет foreign key на film.film_id
**Риск:** Возможность существования film_text без соответствующего film

### 2.Lack of a Foreign Key in rental
**Таблица:** rental  
**Поле:** inventory_id
**Проблема:** Нет foreign key на inventory.inventory_id
**Риск:** Возможность ссылки на несуществующий инвентарь

### 3. Problems with data types
**Таблица:** film
**Поле:** film_id (SMALLINT UNSIGNED)
**Проблема:** Несоответствие с ожидаемым INTEGER в Hibernate

## Implemented functionality

1. ✅ Создание нового покупателя
2. ✅ Возврат арендованного фильма
3. ✅ Аренда фильма с оплатой
4. ✅ Добавление нового фильма