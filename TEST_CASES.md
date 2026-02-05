# Test Cases for Manual Verification

## Test Case 1: Simple JSON with Null-Safety ENABLED

### Input JSON:
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "age": 30,
  "isActive": true
}
```

### Model Name: `User`
### Null-Safety: ✅ ENABLED

### Expected Output:
```dart
class User {
  final String name;
  final String email;
  final int age;
  final bool isActive;

  User({
    required this.name,
    required this.email,
    required this.age,
    required this.isActive
  });

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      name: json['name'] as String,
      email: json['email'] as String,
      age: json['age'] as int,
      isActive: json['isActive'] as bool
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'email': email,
      'age': age,
      'isActive': isActive
    };
  }
}
```

---

## Test Case 2: JSON with Nullable Fields and Null-Safety ENABLED

### Input JSON:
```json
{
  "name": "Jane Smith",
  "email": null,
  "age": 25
}
```

### Model Name: `Profile`
### Null-Safety: ✅ ENABLED

### Expected Output:
```dart
class Profile {
  final String name;
  final String? email;     // ← Note the ? for nullable
  final int age;

  Profile({
    required this.name,
    this.email,              // ← No "required" for nullable
    required this.age
  });

  factory Profile.fromJson(Map<String, dynamic> json) {
    return Profile(
      name: json['name'] as String,
      email: json['email'] as String?,  // ← Nullable cast
      age: json['age'] as int
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'email': email,
      'age': age
    };
  }
}
```

---

## Test Case 3: Same JSON with Null-Safety DISABLED

### Input JSON:
```json
{
  "name": "Jane Smith",
  "email": null,
  "age": 25
}
```

### Model Name: `Profile`
### Null-Safety: ❌ DISABLED

### Expected Output:
```dart
class Profile {
  final String name;
  final String email;      // ← No ? even though it's nullable
  final int age;

  Profile({
    this.name,              // ← No "required" keyword
    this.email,
    this.age
  });

  factory Profile.fromJson(Map<String, dynamic> json) {
    return Profile(
      name: json['name'] as String,
      email: json['email'] as String,  // ← No nullable cast
      age: json['age'] as int
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'email': email,
      'age': age
    };
  }
}
```

---

## Test Case 4: Nested Objects with Null-Safety ENABLED

### Input JSON:
```json
{
  "name": "Bob Johnson",
  "address": {
    "street": "123 Main St",
    "city": "Springfield",
    "zipCode": "12345"
  }
}
```

### Model Name: `UserProfile`
### Null-Safety: ✅ ENABLED

### Expected Output:
```dart
class UserProfile {
  final String name;
  final Address address;

  UserProfile({
    required this.name,
    required this.address
  });

  factory UserProfile.fromJson(Map<String, dynamic> json) {
    return UserProfile(
      name: json['name'] as String,
      address: Address.fromJson(json['address'] as Map<String, dynamic>)
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'address': address.toJson()    // ← Calls toJson on nested object
    };
  }
}

class Address {
  final String street;
  final String city;
  final String zipCode;

  Address({
    required this.street,
    required this.city,
    required this.zipCode
  });

  factory Address.fromJson(Map<String, dynamic> json) {
    return Address(
      street: json['street'] as String,
      city: json['city'] as String,
      zipCode: json['zipCode'] as String
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'street': street,
      'city': city,
      'zipCode': zipCode
    };
  }
}
```

---

## Test Case 5: List of Objects with Null-Safety ENABLED

### Input JSON:
```json
{
  "name": "Shopping Cart",
  "items": [
    {"id": 1, "name": "Apple", "price": 1.99},
    {"id": 2, "name": "Banana", "price": 0.99}
  ]
}
```

### Model Name: `Cart`
### Null-Safety: ✅ ENABLED

### Expected Output:
```dart
class Cart {
  final String name;
  final List<Items> items;

  Cart({
    required this.name,
    required this.items
  });

  factory Cart.fromJson(Map<String, dynamic> json) {
    return Cart(
      name: json['name'] as String,
      items: (json['items'] as List<dynamic>).map((e) => Items.fromJson(e as Map<String, dynamic>)).toList()
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'items': items.map((e) => e.toJson()).toList()  // ← Maps each item to toJson
    };
  }
}

class Items {
  final int id;
  final String name;
  final double price;

  Items({
    required this.id,
    required this.name,
    required this.price
  });

  factory Items.fromJson(Map<String, dynamic> json) {
    return Items(
      id: json['id'] as int,
      name: json['name'] as String,
      price: (json['price'] as num).toDouble()
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'name': name,
      'price': price
    };
  }
}
```

---

## Test Case 6: Nullable Nested Object with Null-Safety ENABLED

### Input JSON:
```json
{
  "name": "Alice",
  "address": null
}
```

### Model Name: `Person`
### Null-Safety: ✅ ENABLED

### Expected Output:
```dart
class Person {
  final String name;
  final Address? address;    // ← Nullable nested object

  Person({
    required this.name,
    this.address               // ← Optional parameter
  });

  factory Person.fromJson(Map<String, dynamic> json) {
    return Person(
      name: json['name'] as String,
      address: json['address'] != null ? Address.fromJson(json['address'] as Map<String, dynamic>) : null
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'name': name,
      'address': address?.toJson()  // ← Safe-call operator
    };
  }
}

class Address {
  final String street;
  final String city;

  Address({
    required this.street,
    required this.city
  });

  factory Address.fromJson(Map<String, dynamic> json) {
    return Address(
      street: json['street'] as String,
      city: json['city'] as String
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'street': street,
      'city': city
    };
  }
}
```

---

## Verification Checklist

For each test case, verify:
- [ ] Dialog accepts JSON input without "empty" error
- [ ] Model name is validated (must be PascalCase)
- [ ] Null-safety checkbox state affects generated code
- [ ] Generated code includes `fromJson` factory
- [ ] Generated code includes `toJson` method ← **NEW**
- [ ] Nullable fields have `?` operator (when null-safety enabled)
- [ ] Non-nullable fields have `required` keyword (when null-safety enabled)
- [ ] Nested objects call `.toJson()` recursively ← **NEW**
- [ ] Lists of objects map to `.toJson()` ← **NEW**
- [ ] Nullable nested objects use `?.toJson()` ← **NEW**
- [ ] File is created successfully
- [ ] File is opened in editor
- [ ] Code is copied to clipboard

---

## How to Run These Tests

1. Start the plugin:
   ```bash
   ./gradlew runIde
   ```

2. For each test case:
   - Go to **Tools → Dartify → Generate Dart Model**
   - Paste the Input JSON
   - Enter the Model Name
   - Set Null-Safety checkbox as specified
   - Click **Generate**
   - Compare output with Expected Output

3. Verify all items in the checklist are working correctly
