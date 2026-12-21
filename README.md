# CareAssay

CareAssay by CareCode is an on-premises laboratory information management system (LIMS) for laboratories that test food, water, environmental, toxicological and forensic samples. A sample does not need a patient.

Status: early development. Not ready for use in a laboratory.

## Built (service layer with automatic tests; no screens yet)
- Clients and batch requests
- Sample receipt, rejection with reason, unique sample numbers
- Storage locations and chain of custody
- Test methods with limits for each matrix
- Result entry, review and approval by different people, with a history of corrections

## Technology
Java 11, Java EE 8 (Payara 5), JPA, PrimeFaces, MySQL 8. Automatic tests use H2.

    mvn verify

## Licence
Copyright (C) 2026 CareCode (Private) Limited. GNU General Public License, version 3. See LICENSE.
