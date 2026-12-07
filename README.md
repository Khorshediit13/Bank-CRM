# BankCRM

BankCRM is a small banking CRM for keeping track of customers, their accounts, and the work a branch does for them. An officer can record a customer call, and a manager can assign a complaint or service request and follow it through to closure. Auditors can review the history of those changes.

The app uses Java 21 and Spring Boot for the REST API, with HTML, CSS, and vanilla JavaScript in the browser. The quick local demo uses H2. The deployment setup uses MySQL and NGINX.

## Run it on Windows

1. Install Java 21 and open a terminal in the project folder.
2. Build the project:

   ```powershell
   .\mvnw.cmd clean package
   ```

3. Open `Start-BankCRM.cmd`. On the first run, set an admin password when prompted.
4. Open [http://localhost:8080](http://localhost:8080) and sign in as `admin`.

For Eclipse setup and a Bangla walkthrough, see [RUN-GUIDE.md](RUN-GUIDE.md).

## A quick demo

Add a sample customer and link an account. Create a complaint, assign it to an officer, and take it through resolution and closure. Then open **Audit logs** to see who changed each status.

## More details

- [Database, HTTPS and deployment](docs/DEPLOYMENT.md)
- [Project requirements](docs/REQUIREMENTS.md)
- [API endpoints](docs/API.md)
- [Running the tests](docs/TESTING.md)
