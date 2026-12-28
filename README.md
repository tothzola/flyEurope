# flyEurope

[![Tests](https://github.com/tothzola/flyEurope/actions/workflows/tests.yml/badge.svg)](https://github.com/tothzola/flyEurope/actions/workflows/tests.yml)

Demo Web Application which displays airports, airlines and flights from the European continent. 

----------------------------------------------------
 
 This is a demo project containing code used in the "Thymeleaf + Spring" tutorial.
 
 To learn more:
 
     http://www.thymeleaf.org

     
Building
--------
 
 You need Java 21 and a PostgreSQL database named fly_europe. Give its login in the environment
 variables DB_USERNAME and DB_PASSWORD.

 To build this project you will need Maven 3. You can get it at:
 
     http://maven.apache.org

 Clean compilation products:
 
     mvn clean
     
 Compile:
 
     mvn compile
     
 Run:
 
     mvn spring-boot:run

 Once started, the application should be available at:
 
     http://localhost:8080

