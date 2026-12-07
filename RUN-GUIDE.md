# BankCRM চালানোর নির্দেশিকা

## Windows demo

1. GitHub থেকে clone বা ZIP download করে BankCRM folder খোলো। Java 21 দিয়ে project folder-এ `mvnw.cmd clean package` চালাও। আগে থেকেই runnable JAR থাকলে build ধাপটি বাদ দিতে পারো।
2. **Start-BankCRM.cmd** ডাবল-ক্লিক করো। নতুন database হলে launcher প্রথম admin password সেট করতে বলবে। আগের database থাকলে সেই account-এর password ব্যবহার করো।
3. Console-এ application start হলে browser-এ **http://localhost:8080/** খোলো। Username **admin**।
4. App বন্ধ করতে console-এ **Ctrl+C** চাপো।

Source দেখতে Eclipse-এ **File → Import → Maven → Existing Maven Projects** থেকে এই folder নির্বাচন করো। **Java 21** দিয়ে `com.bankcrm.BankcrmApplication` চালাও। Project folder-কে working directory রাখো।

## HTTPS ও MySQL

Docker Compose deployment-এর setup [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md)-এ আছে। Windows demo-তে H2 ব্যবহার হয়। Docker deployment-এ Spring Boot, MySQL ও NGINX ব্যবহার হয়। Deployment-এর certificate এবং credentials পরিবেশ অনুযায়ী সেট করতে হবে।

## Demo দেখানোর ক্রম

Admin থেকে employee role দেখাও। Customer Service Officer দিয়ে customer, account ও interaction তৈরি করো। Manager দিয়ে complaint assign করে Officer দিয়ে resolve করো। Manager notification দেখে close করবেন। Auditor দিয়ে Audit logs ও customer profile দেখাও। বিস্তারিত workflow [docs/DEMO-WORKFLOW-BN.md](docs/DEMO-WORKFLOW-BN.md)-এ আছে।
