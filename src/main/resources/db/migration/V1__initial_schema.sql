create table branches (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 code varchar(255) not null unique,
 name varchar(255) not null,
 address varchar(255),
 status varchar(255) not null
);
create table departments (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 name varchar(255) not null unique
);
create table users (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 employee_id varchar(255) not null unique,
 name varchar(255) not null,
 username varchar(255) not null unique,
 email varchar(255),
 branch_id bigint not null,
 department_id bigint not null,
 role varchar(255) not null,
 status varchar(255) not null,
 password_hash varchar(255) not null,
 last_login timestamp(6)
);
create table customers (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 cif varchar(255) not null unique,
 name varchar(255) not null,
 identity_number varchar(255) not null unique,
 date_of_birth date,
 gender varchar(255),
 mobile varchar(255) not null,
 email varchar(255),
 address varchar(4000) not null,
 occupation varchar(255),
 customer_type varchar(255) not null,
 risk_category varchar(255) not null,
 branch_id bigint not null,
 status varchar(255) not null
);
create table accounts (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 customer_id bigint not null,
 account_number varchar(255) not null unique,
 account_type varchar(255) not null,
 balance decimal(19,2) not null,
 currency varchar(255) not null,
 status varchar(255) not null,
 branch_id bigint not null,
 opening_date date not null
);
create table interactions (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 customer_id bigint not null,
 employee_id bigint not null,
 interaction_type varchar(255) not null,
 subject varchar(255) not null,
 description varchar(4000),
 interaction_date date not null,
 follow_up_date date,
 priority varchar(255) not null,
 status varchar(255) not null
);
create table complaints (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 reference varchar(255) not null unique,
 customer_id bigint not null,
 category varchar(255) not null,
 subject varchar(255) not null,
 description varchar(4000) not null,
 priority varchar(255) not null,
 assigned_officer_id bigint,
 status varchar(255) not null,
 due_date date not null,
 resolution varchar(4000)
);
create table service_requests (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 reference varchar(255) not null unique,
 customer_id bigint not null,
 request_type varchar(255) not null,
 subject varchar(255) not null,
 description varchar(4000),
 priority varchar(255) not null,
 assigned_officer_id bigint,
 status varchar(255) not null,
 due_date date not null,
 resolution varchar(4000)
);
create table tasks (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 customer_id bigint,
 assigned_officer_id bigint not null,
 subject varchar(255) not null,
 description varchar(4000),
 due_date date not null,
 priority varchar(255) not null,
 status varchar(255) not null
);
create table customer_documents (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 customer_id bigint not null,
 name varchar(255) not null,
 storage_key varchar(255) not null,
 content_type varchar(255) not null,
 size bigint not null,
 uploaded_by varchar(255) not null
);
create table audit_logs (
 id bigint auto_increment primary key,
 version bigint,
 created_at timestamp(6) not null,
 updated_at timestamp(6) not null,
 actor varchar(255) not null,
 action varchar(255) not null,
 module varchar(255) not null,
 record_id bigint,
 old_value varchar(4000),
 new_value varchar(4000),
 ip_address varchar(255),
 user_agent varchar(4000)
);
alter table users add constraint fk_users_branch_id foreign key (branch_id) references branches(id);
create index ix_users_branch_id on users(branch_id);
alter table users add constraint fk_users_department_id foreign key (department_id) references departments(id);
create index ix_users_department_id on users(department_id);
alter table customers add constraint fk_customers_branch_id foreign key (branch_id) references branches(id);
create index ix_customers_branch_id on customers(branch_id);
alter table accounts add constraint fk_accounts_customer_id foreign key (customer_id) references customers(id);
create index ix_accounts_customer_id on accounts(customer_id);
alter table accounts add constraint fk_accounts_branch_id foreign key (branch_id) references branches(id);
create index ix_accounts_branch_id on accounts(branch_id);
alter table interactions add constraint fk_interactions_customer_id foreign key (customer_id) references customers(id);
create index ix_interactions_customer_id on interactions(customer_id);
alter table interactions add constraint fk_interactions_employee_id foreign key (employee_id) references users(id);
create index ix_interactions_employee_id on interactions(employee_id);
alter table complaints add constraint fk_complaints_customer_id foreign key (customer_id) references customers(id);
create index ix_complaints_customer_id on complaints(customer_id);
alter table complaints add constraint fk_complaints_assigned_officer_id foreign key (assigned_officer_id) references users(id);
create index ix_complaints_assigned_officer_id on complaints(assigned_officer_id);
alter table service_requests add constraint fk_service_requests_customer_id foreign key (customer_id) references customers(id);
create index ix_service_requests_customer_id on service_requests(customer_id);
alter table service_requests add constraint fk_service_requests_assigned_officer_id foreign key (assigned_officer_id) references users(id);
create index ix_service_requests_assigned_officer_id on service_requests(assigned_officer_id);
alter table tasks add constraint fk_tasks_customer_id foreign key (customer_id) references customers(id);
create index ix_tasks_customer_id on tasks(customer_id);
alter table tasks add constraint fk_tasks_assigned_officer_id foreign key (assigned_officer_id) references users(id);
create index ix_tasks_assigned_officer_id on tasks(assigned_officer_id);
alter table customer_documents add constraint fk_customer_documents_customer_id foreign key (customer_id) references customers(id);
create index ix_customer_documents_customer_id on customer_documents(customer_id);
create index ix_customer_name on customers(name);
create index ix_complaint_status_due on complaints(status,due_date);
create index ix_request_status_due on service_requests(status,due_date);
create index ix_task_status_due on tasks(status,due_date);
create index ix_audit_created on audit_logs(created_at);
