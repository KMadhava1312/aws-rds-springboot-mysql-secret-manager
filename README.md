# Spring Boot + AWS RDS MySQL Integration

## 1. Project Overview

Developed an Employee Management REST API using Spring Boot and AWS RDS MySQL. AWS Secrets Manager is used to securely store and retrieve database credentials.

## 2. Technologies Used

- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- MySQL 8
- AWS RDS
- AWS Secrets Manager
- AWS SDK for Java 2.x
- HikariCP
- Maven
- Postman
- MySQL Workbench
- Git & GitHub

## 3. Project Development Steps

### Step 1: Create Spring Boot Application

Create a Maven project with:
- Spring Web MVC
- Spring Data JPA
- MySQL Driver
- AWS Secrets Manager SDK
- Jackson Databind

### Step 2: Develop Employee CRUD

Create the following layers:

- Entity
- Repository
- Service
- Controller

Implement Create, Read, Update, Delete and Bulk Insert operations.

### Step 3: Create AWS RDS MySQL

1. Open AWS Console.
2. Navigate to Amazon RDS.
3. Select Create Database.
4. Choose MySQL engine.
5. Select MySQL 8.
6. Configure DB identifier: `employee-db-rds`.
7. Select instance class: `db.t3.micro`.
8. Configure master username and password.
9. Select region: `ap-south-2`.
10. Configure VPC and security group.
11. Enable public access for development connectivity, if required.
12. Create the database and wait until status becomes Available.
13. Copy the RDS endpoint and port 3306.

### Step 4: Configure RDS Security Group

1. Open EC2 → Security Groups.
2. Select the security group associated with RDS.
3. Edit inbound rules.
4. Add MySQL/Aurora.
5. Port: `3306`.
6. Source: Your public IP address with `/32`.
7. Save rules.

Never allow unrestricted public database access in production.

### Step 5: Connect RDS Using MySQL Workbench

1. Open MySQL Workbench.
2. Create a new connection.
3. Enter RDS endpoint.
4. Port: `3306`.
5. Enter master username and password.
6. Test the connection.

Create the database:

```sql
CREATE DATABASE employee_db_aws;
USE employee_db_aws;
```

### Step 6: Create AWS Secrets Manager Secret

1. Open AWS Secrets Manager.
2. Select Store a new secret.
3. Select Other type of secret.
4. Add key-value properties:

```json
{
  "username": "YOUR_DB_USERNAME",
  "password": "YOUR_DB_PASSWORD",
  "engine": "mysql",
  "host": "YOUR_RDS_ENDPOINT",
  "port": 3306,
  "dbInstanceIdentifier": "employee-db-rds",
  "dbname": "employee_db_aws"
}
```

5. Select encryption key.
6. Enter secret name:

`dev/employee/rds/mysql`

7. Keep automatic rotation disabled for this development setup.
8. Review and store the secret.

### Step 7: Configure IAM Permissions

1. Open AWS IAM.
2. Select the IAM identity used by the application.
3. Attach a least-privilege policy.
4. Allow `secretsmanager:GetSecretValue` for the required secret ARN.
5. Ensure the identity can use the KMS key if a customer-managed key is configured.

### Step 8: Add AWS Dependencies

Add the required dependencies in `pom.xml`:

- AWS SDK Secrets Manager
- AWS SDK Auth
- Jackson Databind
- HikariCP

Configure the AWS SDK BOM to manage AWS SDK dependency versions.

### Step 9: Create MyDBConfig.java

Create:

`config/MyDBConfig.java`

Responsibilities:

1. Create Secrets Manager client.
2. Retrieve secret using secret name and region.
3. Parse secret JSON using ObjectMapper.
4. Extract username, password, host, port and database name.
5. Configure HikariDataSource.
6. Return DataSource bean to Spring Boot.

Use `DefaultCredentialsProvider` instead of hardcoding AWS access keys.

### Step 10: Configure application.properties

```properties
spring.application.name=aws-rds-springboot-mysql
server.port=8080

aws.region=ap-south-2
aws.secretsmanager.secret-name=dev/employee/rds/mysql

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

Database credentials are retrieved from Secrets Manager, not stored in this file.

### Step 11: Configure Environment Variables in STS

For local development:

1. Open Spring Tool Suite.
2. Right-click the main application.
3. Select Run As → Run Configurations.
4. Select Spring Boot App.
5. Open the Environment tab.
6. Add the following variables:

| Variable | Value |
|---|---|
| `AWS_ACCESS_KEY_ID` | Your IAM access key |
| `AWS_SECRET_ACCESS_KEY` | Your IAM secret key |
| `AWS_REGION` | `ap-south-2` |

7. Click Apply.
8. Click Run.

Use credentials from a dedicated IAM identity with limited permissions. Never share or commit these credentials.

For EC2 deployment, use an attached IAM role instead of access keys.

### Step 12: Run and Test Application

Build:

```bash
mvn clean package
```

Run the application from STS.

Test REST APIs using Postman:

| Method | Endpoint |
|---|---|
| POST | `/employees/create` |
| GET | `/employees/get` |
| GET | `/employees/{id}` |
| PUT | `/employees/update/{id}` |
| DELETE | `/employees/delete/{id}` |
| POST | `/employees/bulk-create` |

Verify inserted records in MySQL Workbench:

```sql
SELECT * FROM employee;
```

## 4. GitHub Push

Create a `.gitignore` file and exclude:

```gitignore
target/
.env
.env.*
.aws/
application-local.properties
application-secret.properties
*.log
```

Before committing, verify that no AWS credentials, database passwords or secret values are staged.

Execute:

```bash
git init
git status
git add .
git commit -m "Initial commit - AWS RDS MySQL integration"
git branch -M main
git remote add origin YOUR_GITHUB_URL
git push -u origin main
```

## 5. Future Enhancements

- Deploy Spring Boot application on AWS EC2.
- Connect EC2 to RDS using security groups.
- Use EC2 IAM role for Secrets Manager access.
- Configure GitHub Actions CI/CD.
- Add validation and global exception handling.
- Implement pagination and sorting.

## 6. Important Interview Topics

- AWS RDS and managed databases
- AWS Secrets Manager
- IAM users, roles and policies
- Environment variables
- AWS SDK DefaultCredentialsProvider
- Spring Boot DataSource configuration
- HikariCP connection pooling
- Spring Data JPA and Hibernate
- EC2 to RDS connectivity
- Database security groups
