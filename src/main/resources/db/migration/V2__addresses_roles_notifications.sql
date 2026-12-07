create table roles (id bigint auto_increment primary key, name varchar(80) not null unique);
create table permissions (id bigint auto_increment primary key, name varchar(80) not null unique);
create table user_roles (user_id bigint not null, role_id bigint not null, primary key(user_id,role_id), foreign key(user_id) references users(id), foreign key(role_id) references roles(id));
create table role_permissions (role_id bigint not null, permission_id bigint not null, primary key(role_id,permission_id), foreign key(role_id) references roles(id), foreign key(permission_id) references permissions(id));
insert into roles(name) values ('SUPER_ADMIN');
insert into roles(name) values ('ADMIN');
insert into roles(name) values ('BRANCH_MANAGER');
insert into roles(name) values ('RELATIONSHIP_MANAGER');
insert into roles(name) values ('CUSTOMER_SERVICE');
insert into roles(name) values ('AUDITOR');
insert into permissions(name) values ('ACCOUNT_MANAGE');
insert into permissions(name) values ('AUDIT_VIEW');
insert into permissions(name) values ('COMPLAINT_MANAGE');
insert into permissions(name) values ('CUSTOMER_CREATE');
insert into permissions(name) values ('CUSTOMER_DELETE');
insert into permissions(name) values ('CUSTOMER_UPDATE');
insert into permissions(name) values ('CUSTOMER_VIEW');
insert into permissions(name) values ('DOCUMENT_MANAGE');
insert into permissions(name) values ('INTERACTION_MANAGE');
insert into permissions(name) values ('ORG_MANAGE');
insert into permissions(name) values ('REPORT_VIEW');
insert into permissions(name) values ('REQUEST_MANAGE');
insert into permissions(name) values ('TASK_MANAGE');
insert into permissions(name) values ('USER_MANAGE');
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='ACCOUNT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='AUDIT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='COMPLAINT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='CUSTOMER_CREATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='CUSTOMER_DELETE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='CUSTOMER_UPDATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='DOCUMENT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='INTERACTION_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='ORG_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='REPORT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='REQUEST_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='TASK_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='SUPER_ADMIN' and p.name='USER_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='ACCOUNT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='AUDIT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='COMPLAINT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='CUSTOMER_CREATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='CUSTOMER_DELETE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='CUSTOMER_UPDATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='DOCUMENT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='INTERACTION_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='ORG_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='REPORT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='REQUEST_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='TASK_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='ADMIN' and p.name='USER_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='ACCOUNT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='AUDIT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='COMPLAINT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='CUSTOMER_CREATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='CUSTOMER_UPDATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='DOCUMENT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='INTERACTION_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='REPORT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='REQUEST_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='BRANCH_MANAGER' and p.name='TASK_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='ACCOUNT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='COMPLAINT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='CUSTOMER_CREATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='CUSTOMER_UPDATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='DOCUMENT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='INTERACTION_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='REPORT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='REQUEST_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='RELATIONSHIP_MANAGER' and p.name='TASK_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='ACCOUNT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='COMPLAINT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='CUSTOMER_CREATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='CUSTOMER_UPDATE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='DOCUMENT_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='INTERACTION_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='REPORT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='REQUEST_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='CUSTOMER_SERVICE' and p.name='TASK_MANAGE';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='AUDITOR' and p.name='AUDIT_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='AUDITOR' and p.name='CUSTOMER_VIEW';
insert into role_permissions select r.id,p.id from roles r,permissions p where r.name='AUDITOR' and p.name='REPORT_VIEW';
insert into user_roles select u.id,r.id from users u join roles r on r.name=u.role;
create table account_types (code varchar(255) primary key, name varchar(255) not null);
insert into account_types values ('SAVINGS','Savings');
insert into account_types values ('CURRENT','Current');
insert into account_types values ('DPS','Dps');
insert into account_types values ('FDR','Fdr');
insert into account_types values ('LOAN','Loan');
create table interaction_types (code varchar(255) primary key, name varchar(255) not null);
insert into interaction_types values ('PHONE','Phone');
insert into interaction_types values ('EMAIL','Email');
insert into interaction_types values ('BRANCH_VISIT','Branch Visit');
insert into interaction_types values ('SMS','Sms');
insert into interaction_types values ('MEETING','Meeting');
create table complaint_categories (code varchar(255) primary key, name varchar(255) not null);
insert into complaint_categories values ('Card services','Card Services');
insert into complaint_categories values ('Service quality','Service Quality');
insert into complaint_categories values ('Account services','Account Services');
insert into complaint_categories values ('Digital banking','Digital Banking');
insert into complaint_categories values ('Other','Other');
create table service_request_types (code varchar(255) primary key, name varchar(255) not null);
insert into service_request_types values ('CHEQUE_BOOK','Cheque Book');
insert into service_request_types values ('ADDRESS_CHANGE','Address Change');
insert into service_request_types values ('MOBILE_CHANGE','Mobile Change');
insert into service_request_types values ('STATEMENT','Statement');
insert into service_request_types values ('DEBIT_CARD','Debit Card');
insert into service_request_types values ('CREDIT_CARD','Credit Card');
insert into service_request_types values ('INTERNET_BANKING','Internet Banking');
insert into service_request_types values ('CERTIFICATE','Certificate');
insert into service_request_types values ('OTHER','Other');
alter table accounts add constraint fk_accounts_type foreign key(account_type) references account_types(code);
alter table interactions add constraint fk_interactions_type foreign key(interaction_type) references interaction_types(code);
alter table complaints add constraint fk_complaints_type foreign key(category) references complaint_categories(code);
alter table service_requests add constraint fk_service_requests_type foreign key(request_type) references service_request_types(code);
create table customer_addresses (
 id bigint auto_increment primary key, version bigint, created_at timestamp(6) not null, updated_at timestamp(6) not null,
 customer_id bigint not null, address_type varchar(255) not null, address_line varchar(2000) not null,
 city varchar(255) not null, postal_code varchar(255), country varchar(255) not null,
 foreign key(customer_id) references customers(id));
create table notifications (
 id bigint auto_increment primary key, version bigint, created_at timestamp(6) not null, updated_at timestamp(6) not null,
 user_id bigint not null, message varchar(255) not null, module varchar(255) not null, record_id bigint,
 read_at timestamp(6), foreign key(user_id) references users(id));
create index ix_notifications_user on notifications(user_id,read_at);
alter table audit_logs add column user_id bigint;
alter table audit_logs add column customer_id bigint;
alter table audit_logs add constraint fk_audit_user foreign key(user_id) references users(id);
create index ix_audit_customer on audit_logs(customer_id,created_at);
