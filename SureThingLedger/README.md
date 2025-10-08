# SureThingLedger
SureThing ledger, including monitor and auditor



# General Information
Before this work, the use of LCerts was usually short-lived and for a single purpose: the prover made a claim, verified by witnesses and checked by the verifier of that application.
To address the archival, and long-term reuse, of LCerts, we propose a tamper-protected data storage, based on Merkle Trees.
To address the reuse for other applications, we make the processes and the verification of the integrity and authenticity of the stored data, transparent to third parties.
The end-goal of location certificate transparency (LCT) is to allow LCerts to be stored for longer periods and to allow the same and new parties to recheck what was done, and make trust decisions for the reuse of LCerts for new applications.



# Built With
* [Java](https://www.java.com/pt-BR/download/ie_manual.jsp?locale=pt_BR) - Programming Language and Platform
* [Maven](https://maven.apache.org/download.cgi) - Build Tool and Dependency Management
* [IntelliJ](https://www.jetbrains.com/idea/download/#section=windows) - Recommended Integrated Development Environment
* [PostgreSQL](https://www.postgresql.org/download/) - Database
* [Spring](https://spring.io/projects/spring-framework) - Framework


# Getting Started
These instructions will get you a copy of the project up and running on your local machine for development and testing purposes.

# Prerequistes
* 8GB RAM Minimum -> 16GB Recommended
* OS -> Windows
* Try not to use a VM if you are using IntelliJ. Multiple instances of IntelliJ in a VM won't probably run


# Commands
* git clone "repository url"
* Open each project in a different IntelliJ instance
* Press the Run Button
* Note: Running the project in intelliJ helps because IntelliJ has a quick way to make REST calls to see if your endpoints are responding or not and also because you can access your database and see the content in real time all in one place.



# Demo
* Open the Auditor, Ca, CertificateRequester, Ledger, Monitor, Prover and Verifer projects
* Run the Ca project
* Run the CertificateRequester project(now you should have fresh certificates installed in each project)
* Run the Ledger, Verifier, Auditor and Monitor projects simultaneously(but use this specific order)  



# Additional Information



# Authors
* Pedro M. Carvalho
* Miguel Pardal
* Samih Eisa