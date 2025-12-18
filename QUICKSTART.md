# Quick Start Guide - Accurate Banking System

## ✅ Complete System Features

Your banking system NOW includes:

### ✨ **Working Features:**
1. **User Authentication** - BCrypt password hashing with login system
2. **Deposits** - Add money to accounts with validation
3. **Withdrawals** - Withdraw money with overdraft protection (cannot withdraw more than balance)
4. **Transfers** - Transfer money between accounts
5. **Loans** - Loan eligibility based on account balance (3x balance, minimum 100,000 RWF)
6. **Loan Payments** - Pay back loans
7. **Transaction History** - View all transactions for any account
8. **Account Management** - View all accounts with details

---

## 🚀 Setup Instructions

### Step 1: Setup Database

1. Make sure PostgreSQL is running
2. Create the database:
   ```bash
   psql -U postgres
   CREATE DATABASE accurate_banking;
   \q
   ```

3. Run the schema:
   ```bash
   psql -U postgres -d accurate_banking -f database\schema.sql
   ```

### Step 2: Generate Password Hashes

1. Generate BCrypt password hashes:
   ```bash
   mvn exec:java -Dexec.mainClass="com.accuratebank.util.PasswordHashGenerator"
   ```

2. Copy the SQL UPDATE statements from the output
3. Run them in PostgreSQL:
   ```bash
   psql -U postgres -d accurate_banking
   # Paste the UPDATE statements here
   ```

### Step 3: Update Database Configuration

Edit `src/main/resources/database.properties` and update your credentials:
```properties
db.url=jdbc:postgresql://localhost:5432/accurate_banking
db.user=postgres
db.password=YOUR_PASSWORD
```

### Step 4: Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn exec:java -Dexec.mainClass="com.accuratebank.Main"
```

---

## 🔑 Default Login Credentials

After running the password generator and updating the database:

- **Admin:** Username: `admin`, Password: `admin123`
- **Teller:** Username: `teller1`, Password: `teller123`
- **Manager:** Username: `manager1`, Password: `manager123`

---

## 📋 How to Use

### 1. Deposits
- Go to **Transactions** tab
- Enter Account ID (e.g., 1)
- Enter Amount (e.g., 50000)
- Enter Description (e.g., "Cash deposit")
- Click **Deposit**

### 2. Withdrawals
- Go to **Transactions** tab
- Enter Account ID
- Enter Amount (system will prevent overdraft)
- Enter Description
- Click **Withdraw**

### 3. Transfers
- Go to **Transactions** tab
- Enter Source Account ID
- Enter Amount
- Enter Description
- Click **Transfer**
- Enter Destination Account ID in the popup

### 4. Check Loan Eligibility
- Go to **Loans** tab
- Enter Customer ID (e.g., 1)
- Enter Loan Amount (e.g., 500000)
- Click **Check Eligibility**
- System will show if eligible and maximum loan amount

**Loan Rules:**
- Customer must have at least 100,000 RWF total balance
- Maximum loan = 3x total balance across all accounts
- Example: Balance 200,000 RWF → Max loan 600,000 RWF

### 5. Apply for Loan
- Go to **Loans** tab
- Enter Customer ID
- Enter Loan Amount (must be eligible)
- Enter Interest Rate (default 5.0%)
- Click **Apply for Loan**

### 6. Make Loan Payment
- Go to **Loans** tab → Loan Payment section
- Enter Loan Account ID
- Enter Payment Amount
- Click **Make Payment**

### 7. View Transaction History
- Go to **Transactions** tab
- Enter Account ID
- Click **View Transaction History**

---

## 🎯 Test Scenarios

### Scenario 1: Basic Banking
1. Login as teller1
2. Deposit 100,000 RWF to Account 1
3. Withdraw 30,000 RWF from Account 1
4. Transfer 20,000 RWF from Account 1 to Account 2
5. View transaction history for Account 1

### Scenario 2: Loan Application
1. Login as manager1
2. Check that Customer 1 has sufficient balance
3. Check eligibility for 400,000 RWF loan
4. If eligible, apply for the loan
5. Make a payment of 50,000 RWF on the loan

### Scenario 3: Overdraft Protection Test
1. Try to withdraw more than available balance
2. System will reject the transaction
3. Error message: "Insufficient balance"

---

## 🐛 Troubleshooting

### Database Connection Failed
- Check PostgreSQL is running: `pg_ctl status`
- Verify database exists: `psql -U postgres -l`
- Check credentials in `database.properties`

### Login Failed
- Make sure you ran PasswordHashGenerator
- Make sure you updated the database with the generated hashes
- Check that users exist: `SELECT * FROM users;`

### No Accounts Showing
- Check database has sample data: `SELECT * FROM accounts;`
- Refresh the accounts tab

---

## 📊 Sample Data

The schema creates:
- 3 users (admin, teller1, manager1)
- 2 customers (Alice Mukamana, Bob Nkunda)
- 3 accounts with initial balances
- 3 initial transactions

---

## 🎓 Business Rules Implemented

1. ✅ **No Overdrafts** - Cannot withdraw more than balance
2. ✅ **Unique Account Numbers** - Each account has unique ID
3. ✅ **Branch-Specific Transactions** - Tracked by branch code
4. ✅ **Role-Based Access** - ADMIN, TELLER, MANAGER roles
5. ✅ **Positive Amount Check** - All deposits must be positive
6. ✅ **Loan Eligibility** - Based on total account balance (NEW!)
7. ✅ **Transaction Tracking** - All operations are logged

---

## 💡 Tips

- Account IDs start from 1 (use 1, 2, 3 for testing)
- Customer IDs start from 1
- All amounts are in RWF (Rwandan Franc)
- Check console output for detailed error messages
- Use "Refresh" button to see updated balances

---

**🎉 Your complete banking system is ready to use!**
