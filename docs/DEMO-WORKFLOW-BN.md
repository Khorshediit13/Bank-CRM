# Complaint, Service Request ও Officer Assignment — Demo Guide

এই guide ২১ নভেম্বর ২০২৬-এর assignment update-এর জন্য। Java 21, Spring Boot 3.x এবং local laptop demo রাখা হয়েছে।

## ১. তিনটি বিষয়ের পার্থক্য

| বিষয় | অর্থ | উদাহরণ | শেষ হওয়ার শর্ত |
|---|---|---|---|
| Complaint | কোনো সমস্যা, ভুল বা সেবা নিয়ে অসন্তোষ | Cheque book সময়মতো আসেনি, অপ্রত্যাশিত charge হয়েছে | Officer resolution লিখবেন; manager review করে close করবেন |
| Service Request | একটি নির্দিষ্ট সেবা চাওয়া | নতুন cheque book, account statement, address change | Officer service completion notes লিখবেন; manager close করবেন |
| Task / Follow-up | কর্মীর একটি নির্দিষ্ট করণীয় | Customer-কে phone করে delivery confirm করা | Assigned officer কাজ করে notes লিখে DONE করবেন |

একই customer-এর cheque book request থাকতে পারে; delivery দেরি হলে আলাদা complaint হতে পারে। এই সংস্করণে Task, Complaint ও Service Request আলাদা records। Task DONE করলেই অন্য record automatically CLOSED হয় না; complaint/request-এর নিজস্ব workflow সম্পন্ন করতে হবে। Actual cheque printing, statement generation বা টাকা transfer এখানে হয় না; CRM কাজের request ও progress record রাখে।

## ২. কেন dropdown-এ শুধু System Administrator দেখা যেতে পারে

Assigned officer dropdown শুধু ACTIVE এবং non-AUDITOR employee দেখায়। আগের shared-password demo users security upgrade-এ INACTIVE হতে পারে। নতুন employee না বানালে admin-ই একমাত্র eligible account হতে পারে। List প্রতিবার form খোলার সময় আবার load হয়।

Local demo setup-এ opt-in DemoTeamInitializer রাখা হয়েছে। `config/local-secrets.properties`-এ `bankcrm.demo-team.enabled=true` থাকলে পরবর্তী demo-profile startup-এ নিচের missing accounts তৈরি হবে। Existing account-এর password/status overwrite হবে না। Production/MySQL profile-এ এই initializer চলে না।

| Username | Role | Private file-এর password key |
|---|---|---|
| demo.cso | CUSTOMER_SERVICE | bankcrm.demo-team.cso-password |
| demo.officer | RELATIONSHIP_MANAGER | bankcrm.demo-team.officer-password |
| demo.manager | BRANCH_MANAGER | bankcrm.demo-team.manager-password |
| demo.auditor | AUDITOR | bankcrm.demo-team.auditor-password |

আপডেট করা স্থানীয় ডেটাবেসে admin এবং চারটি demo account-এর আলাদা temporary password আছে। মূল project-এর config/rotation-secrets.properties ফাইলে নিজের username-এর পাশে থাকা value দিয়ে login করো। প্রথম login-এ অন্তত ৬ অক্ষরের নতুন password দাও, তারপর সেটি দিয়ে আবার login করো। নতুন ডেটাবেসে প্রথমবার demo team তৈরি হলে উপরের config keys ব্যবহার করো।

## ৩. Run ও employee তৈরি

1. Eclipse-এ চলমান app Terminate করো।
2. Project right-click → Refresh → Maven → Update Project।
3. JDK 21 রেখে BankcrmApplication → Run As → Java Application। Working directory project root রাখো।
4. Default demo profile দিয়ে `http://localhost:8080` খোলো। App পুরো startup শেষ হতে দাও। H2 demo-তে MySQL চালাতে হয় না।
5. Admin login করে Employees & users-এ demo team এসেছে কি না দেখো।
6. নিজের employee বানাতে Add user → unique Employee ID, Name, Username, Branch, Department, Role, ACTIVE, Generate temporary password → value কপি করে Save changes। অনুমোদিত ব্যক্তিগত মাধ্যমে কর্মীকে দাও। Password ২৪ ঘণ্টা কার্যকর এবং প্রথম sign-in-এ বদলাতে হবে। Password ভুলে গেলে Admin Employees & users → Manage থেকে নতুন temporary password দিতে পারবেন।
7. Login করবে username দিয়ে; dropdown-এ employee name, username ও role দেখা যায়। Auditor operational assignment-এর জন্য selectable নয়।

একই browser-এর tab-গুলো session share করে। Role বদলানোর সময় logout করে login করো; একসঙ্গে দেখালে আলাদা browser/profile ব্যবহার করো।

## ৪. Customer, account ও interaction দেখানো

`demo.cso` login → Customers → Add customer। একটি কাল্পনিক customer তৈরি করো: Demo Rahim; unique CIF `DEMO-CIF-101`; identity `DEMO-ID-101`; mobile `01700000101`; address; Branch; ACTIVE। Save করে search box-এ নাম লিখে Enter চাপো। View profile দিয়ে তথ্য দেখো।

Accounts → Add account → ওই customer → unique account number → SAVINGS বা CURRENT → BDT → reference balance → Branch → opening date → ACTIVE → Save changes। দুটো type দেখাতে দুটো আলাদা account number ব্যবহার করো।

Interactions → Add interaction → ওই customer → officer → PHONE → subject/date/priority/status → Save changes। এরপর BRANCH_VISIT দিয়ে আরেকটি record করো। এগুলো যোগাযোগের history।

## ৫. Complaint: শুরু থেকে শেষ

1. `demo.manager` login → Complaints → Add complaint। Customer, category, subject, description, priority, due date দাও। Auto-generated complaint number রাখতে পারো।
2. Assigned officer-এ **Demo Relationship Officer / demo.officer** নির্বাচন করো। প্রথম status OPEN রেখে Save changes।
3. Manage → status ASSIGNED → Save changes। Officer-এর notification তৈরি হবে।
4. Logout → `demo.officer` login → Complaints। Default **My assigned work** filter-এ নিজের কাজ দেখাবে। চাইলে Notifications → Open work দিয়েও খুলবে।
5. Manage → IN_PROGRESS → Save changes। এটি কাজ শুরু হয়েছে বোঝায়।
6. কাজ শেষে Resolution-এ কীভাবে সমস্যা সমাধান হয়েছে লেখো → RESOLVED → Save changes। Resolution ছাড়া resolve হবে না।
7. `demo.manager` login → Notifications → completed-work notice → Open work। Resolution দেখে সন্তুষ্ট হলে CLOSED → Save changes।
8. `demo.cso` দিয়ে একই complaint দেখলে Details দেখা যাবে; অন্য officer-এর assigned work edit করার অনুমতি নেই। Backend-ও অনুমতি যাচাই করে।

Workflow: **OPEN → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED**। ধাপ বাদ দেওয়া বা পিছিয়ে দেওয়া অনুমোদিত নয়। Assigned officer reassignment করতে পারেন না; manager পারেন। এটি manager-review closure, পূর্ণ approval/reopen module নয়।

## ৬. Service Request: শুরু থেকে শেষ

1. Manager বা permitted service employee → Service requests → Add service request।
2. Customer নির্বাচন; Request type CHEQUE_BOOK; subject/due date/priority; Assigned officer demo.cso; প্রথম status CREATED → Save changes।
3. Manager → Manage → ASSIGNED → Save changes।
4. `demo.cso` login → Service requests → My assigned work → Manage → IN_PROGRESS।
5. কাজ শেষে Completion notes-এ কী দেওয়া হয়েছে লেখো → COMPLETED → Save changes। Notes ছাড়া complete হবে না।
6. Manager notification থেকে খুলে review করবেন → CLOSED।
7. STATEMENT request type দিয়ে দ্বিতীয় record বানিয়ে একইভাবে track করতে পারো।

Workflow: **CREATED → ASSIGNED → IN_PROGRESS → COMPLETED → CLOSED**। Request সেবা চায়; Complaint সমস্যার প্রতিকার চায়—এই পার্থক্য স্যারকে বোঝাবে।

## ৭. Task দেওয়া এবং কাজ শেষ করা

1. Manager → Tasks & follow-ups → Add task।
2. Task title `Confirm customer received cheque book`; customer; assigned officer demo.officer; due date; priority; notes; status TODO → Save changes।
3. Officer login → Tasks & follow-ups → My assigned work অথবা Notifications → Open work।
4. IN_PROGRESS করে save; phone/follow-up শেষ হলে Notes-এ ফল লিখে DONE করে save।
5. Manager completion notification পাবেন। Task-এর DONE-ই final state; আলাদা CLOSED নেই।
6. Manager officer বদলে save করলে নতুন officer notification ও My assigned work-এ কাজ পাবেন। আগের officer-এর My assigned work থেকে সরে যাবে এবং তিনি আর update করতে পারবেন না।

## ৮. Save করার পর পুরো process-এ কী বদলায়

- Backend role, owner, workflow ও required notes যাচাই করে database-এ record save করে।
- Assignment/update notification সংশ্লিষ্ট officer-এর জন্য তৈরি হয়। RESOLVED/COMPLETED/DONE হলে active managers-ও notification পান।
- Audit log-এ actor ও পরিবর্তন থাকে; status পরিবর্তনের আলাদা STATUS_CHANGE event থাকে।
- Current page save-এর পরে reload হয়। অন্য browser/session-এ Refresh চাপতে বা menu আবার খুলতে হবে; WebSocket/live push নেই।
- Dashboard-এর Open complaints count থেকে RESOLVED/CLOSED বাদ যায়। Service requests pending count থেকে COMPLETED/CLOSED বাদ যায়। Manager review-এর কাজ notification-এ থাকবে, যদিও pending service count কমে গেছে।
- Pending task count থেকে DONE বাদ যায়। Dashboard summary পুরো workspace-এর; branch-only হিসাব নয়।
- Notification-এর Mark read শুধু notice পড়া হয়েছে বোঝায়; কাজের status পরিবর্তন করে না।
- All workspace work দিয়ে permitted shared records দেখা যায়; এটি নিজের assigned-work filter থেকে আলাদা। অন্যের work দেখা মানেই edit permission নয়।

## ৯. Auditor দেখানো

`demo.auditor` login → Audit logs → create/update/status-change/closure দেখাও। Customers → View profile-এ customer দেখা যায়, কিন্তু Edit profile নেই। Auditor update API-ও ব্যবহার করতে পারবেন না।

## ১০. Supervisor demo-এর ক্রম

Admin employee ও role দেখাবেন → CSO customer/search/accounts/interactions → Manager complaint/request/task assign → Officer নিজের work list ও notification থেকে progress/finish → Manager review/close ও dashboard → Auditor audit এবং read-only access।

অভ্যাসের সময় unique CIF, identity, username, employee ID ও account number ব্যবহার করো। Stale update error হলে record আবার খুলে latest version নিয়ে save করো। Test কৃত্রিম data-তে করা হয়েছে; actual document printing বা banking transaction সম্পন্ন হয়েছে বলে উপস্থাপন করবে না।
