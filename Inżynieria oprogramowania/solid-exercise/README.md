# Refaktoryzacja OrderService - C++

## Diagram

```text
OrderService -> PaymentList -> Payment
      |-> OrderRepository
      |-> Notifier

Payment: CardPayment / GiftCardPayment / PayPalPayment
OrderRepository: MemoryRepository / PostgreSQLRepository
Notifier: EmailNotifier / SmsNotifier
```

Strzałka oznacza „korzysta z”. Nowy sposób płatności, zapis lub powiadomienie można dodać jako klasę realizującą odpowiedni kontrakt i zarejestrować w `main`.

## SOLID

- **SRP:** `OrderService` obsługuje przebieg zamówienia. Płatności, zapis i powiadomienia mają osobne klasy.
- **OCP:** PayPal, PostgreSQL i SMS są osobnymi klasami. `OrderService` nie musi się zmieniać.
- **LSP:** klasy realizujące ten sam kontrakt można stosować zamiennie.
- **ISP:** kontrakty `Payment`, `OrderRepository` i `Notifier` są małe.
- **DIP:** `OrderService` korzysta z kontraktów przekazanych w konstruktorze.

## Uruchomienie

Wymagany jest kompilator C++17:

```bash
g++ -std=c++17 main.cpp -o order_service
./order_service
```

Program uruchamia cztery testy z atrapami, a następnie pokazuje symulację PayPal, PostgreSQL i SMS-a.
