# flyEurope

[![Tests](https://github.com/tothzola/flyEurope/actions/workflows/tests.yml/badge.svg)](https://github.com/tothzola/flyEurope/actions/workflows/tests.yml)

Demo Web Application which displays airports, airlines and flights from the European continent. 

----------------------------------------------------
 
 This is a demo project containing code used in the "Thymeleaf + Spring" tutorial.
 
 To learn more:
 
     http://www.thymeleaf.org

     
Quick start in the browser
--------------------------

 Choose Code, Codespaces, Create codespace on GitHub. When it is ready, run:

     ./mvnw spring-boot:run

 It has Java, PostgreSQL and sample data. Each start of the app loads the sample data again. Stop the codespace when
 you are done, because its running time counts against your free hours.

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


Releases
--------

 Pushing a version tag tests the app, publishes a GitHub release with the jar file, and publishes a container image:

     git switch main
     git pull
     git tag v1.1.0
     git push origin v1.1.0

 Use the next number each time: the last one for fixes, the middle one for new features, the first one for changes
 that break how people use the app.

 Run the image with your own PostgreSQL database:

     docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:postgresql://HOST:5432/fly_europe \
       -e DB_USERNAME=... -e DB_PASSWORD=... ghcr.io/tothzola/flyeurope:latest
