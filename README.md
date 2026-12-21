# CareAssay

CareAssay by CareCode is an on-premises laboratory information management system (LIMS) for laboratories that test food, water, environmental, toxicological and forensic samples. A sample does not need a patient.

Status: early development. Not ready for use in a laboratory.

## Built
With screens:
- Login, users, roles, temporary passwords, account lock, record of login attempts

Rules with automatic tests, no screens yet:
- Clients and batch requests
- Sample receipt, rejection with reason, unique sample numbers
- Storage locations and chain of custody
- Test methods with limits for each matrix
- Result entry, review and approval by different people, with a history of corrections

## Technology
Java 11, Java EE 8 (Payara 5), JPA, PrimeFaces, MySQL 8. Automatic tests use H2.

    mvn verify

## Run
1. Make an empty MySQL database (utf8mb4) and a JDBC resource named `jdbc/careassay` on Payara 5.
2. Deploy `target/careassay.war`. The tables are made at the first start.
3. On the server computer, open `/careassay/setup.xhtml` and make the first administrator.

`tools/smoke_test.py` checks a running server. Use an empty test database only.

## Licence
Copyright (C) 2026 CareCode (Private) Limited. GNU General Public License, version 3. See LICENSE.
