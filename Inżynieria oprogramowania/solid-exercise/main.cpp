#include <cassert>
#include <iostream>
#include <string>
#include <vector>
using namespace std;

struct Item {
    int price; // cena w groszach
    int amount;
};

struct Order {
    int id;
    vector<Item> items;
    string customerType;
    string email;
    string phone;
    string cardNumber;
    string giftCardCode;
    string paypalAccount;
};

struct SavedOrder {
    int id;
    int total;
};

// Każdy sposób płatności ma własną klasę z metodą pay().
class IPaymentMethod {
public:
    // = 0 => każda klasa płatności musi napisać własną metodę pay.
    virtual void pay(const Order& order, int total) = 0;
};

class IOrderRepository {
public:
    virtual void save(SavedOrder order) = 0;
};

class INotifier {
public:
    virtual void send(const Order& order, int total) = 0;
};

// Klasa z zadania
class OrderService {
public:
    OrderService(IOrderRepository& repository, INotifier& notifier)
        : repository(repository), notifier(notifier) {}

    int process(const Order& order, IPaymentMethod& payment) {
        int total = 0;
        for (const Item& item : order.items) {
            total += item.price * item.amount;
        }

        int discount = 0;
        if (order.customerType == "student") discount = 10;
        if (order.customerType == "vip") discount = 20;
        total = (total * (100 - discount) + 50) / 100;

        payment.pay(order, total);
        repository.save({order.id, total});
        notifier.send(order, total);
        return total;
    }

private:
    IOrderRepository& repository;
    INotifier& notifier;
};

// Symulowane płatności
class CardPayment : public IPaymentMethod {
public:
    void pay(const Order& order, int total) override {
        cout << "Zapłacono kartą " << order.cardNumber << ": " << total << " gr\n";
    }
};

class GiftCardPayment : public IPaymentMethod {
public:
    void pay(const Order& order, int total) override {
        cout << "Zapłacono kartą podarunkową " << order.giftCardCode
             << ": " << total << " gr\n";
    }
};

class PayPalPayment : public IPaymentMethod {
public:
    void pay(const Order& order, int total) override {
        cout << "Zapłacono przez PayPal " << order.paypalAccount
             << ": " << total << " gr\n";
    }
};

// Repozytorium testowe przechowuje zamówienia w pamięci.
class MemoryRepository : public IOrderRepository {
public:
    void save(SavedOrder order) override {
        orders.push_back(order);
    }
    vector<SavedOrder> orders;
};

// Symulowana baza PostgreSQL (niczego nie zapisuje)
class PostgreSQLRepository : public IOrderRepository {
public:
    void save(SavedOrder order) override {
        cout << "Zapisano zamówienie " << order.id << " w PostgreSQL (symulacja)\n";
    }
};

class EmailNotifier : public INotifier {
public:
    void send(const Order& order, int total) override {
        cout << "E-mail do " << order.email << ": zapłacono " << total << " gr\n";
    }
};

class SmsNotifier : public INotifier {
public:
    void send(const Order& order, int total) override {
        cout << "SMS do " << order.phone << ": zapłacono " << total << " gr\n";
    }
};

// Atrapa na potrzeby testów
class FakePayment : public IPaymentMethod {
public:
    void pay(const Order&, int total) override {
        called = true;
        paidAmount = total;
    }
    bool called = false;
    int paidAmount = 0;
};

class FakeNotifier : public INotifier {
public:
    void send(const Order&, int total) override {
        called = true;
        sentAmount = total;
    }
    bool called = false;
    int sentAmount = 0;
};

// 2 razy 50zł i 1 raz 25zł
Order exampleOrder(string customerType = "regular") {
    return {1, {{5000, 2}, {2500, 1}}, customerType,
            "klient@example.com", "500600700", "1111-2222",
            "GIFT-123", "klient@paypal.com"};
}

// 125 * 0.9 = 112.5
void testStudentDiscount() {
    MemoryRepository repository;
    FakeNotifier notifier;
    FakePayment payment;
    OrderService service(repository, notifier);

    assert(service.process(exampleOrder("student"), payment) == 11250);
    assert(payment.paidAmount == 11250);
}

// 125 * 0.8 = 100
void testVipDiscountAndSaving() {
    MemoryRepository repository;
    FakeNotifier notifier;
    FakePayment payment;
    OrderService service(repository, notifier);

    assert(service.process(exampleOrder("vip"), payment) == 10000);
    assert(repository.orders.size() == 1);
    assert(repository.orders[0].total == 10000);
}

// 125
void testRegularOrderAndNotification() {
    MemoryRepository repository;
    FakeNotifier notifier;
    FakePayment payment;
    OrderService service(repository, notifier);

    assert(service.process(exampleOrder(), payment) == 12500);
    assert(payment.called && payment.paidAmount == 12500);
    assert(notifier.called && notifier.sentAmount == 12500);
}

void runTests() {
    testStudentDiscount();
    testVipDiscountAndSaving();
    testRegularOrderAndNotification();
    cout << "Wszystkie 3 testy zakończyły się powodzeniem.\n";
}

void showExample() {
    PostgreSQLRepository repository;
    SmsNotifier notifier;
    PayPalPayment paypal;
    OrderService service(repository, notifier);

    Order order = exampleOrder("student");
    service.process(order, paypal);
}

int main() {
    runTests();
    showExample();
}
