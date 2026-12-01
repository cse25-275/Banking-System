Banking System - with database (JDBC + H2)
==========================================
Folders: banking/model, banking/controller, banking/view, banking/dao
Files next to Main.java: login.fxml, account.fxml, Style.css, account.css, h2.jar

Database
--------
H2 file database. First run creates bankdb.mv.db in the project folder.
banking/dao/DbConnector.java    connection + CREATE TABLE statements
banking/dao/*Dao.java           interfaces (GenericDao, CustomerDao, AccountDao)
banking/dao/*DaoImpl.java       the SQL (PreparedStatement)
banking/dao/DatabaseSeeder.java inserts 10 sample customers if the database is empty
Delete bankdb.mv.db to start again from scratch.

Screens: login.fxml, register.fxml (Create Account), account.fxml (Open Account, Deposit, Withdraw, Transactions)

Sample logins (password for all: password1)
  alice, bob, carol, david, esther, frank, grace, henry, irene, joseph

jGRASP
------
1. Settings > PATH/CLASSPATH > Workspace > CLASSPATH: add the full path of h2.jar
2. Compile and Run VM args: --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls,javafx.fxml
3. Compile all .java files, run Main.
