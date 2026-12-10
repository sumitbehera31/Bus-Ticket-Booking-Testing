# BusEasy: Bus Ticket Booking Automation (Java + Selenium + TestNG)

Tests run against the demo site `app/buseasy.html` (opened from the project folder).

## Run
```
mvn test -DsuiteXml=smoke.xml -Dheaded=true
mvn test -DsuiteXml=sanity.xml
mvn test -DsuiteXml=regression.xml
```
Eclipse: right click `smoke.xml` > Run As > TestNG Suite (VM argument `-Dheaded=true` to watch the browser).
Report: `target/surefire-reports/index.html`, failure screenshots: `reports/screenshots/`.

## Structure
```
app/            demo bus booking website (buseasy.html)
src/main/java   pages (Page Objects) + utils (Config, TestUser)
src/test/java   base (BaseTest), listeners, tests
smoke.xml / sanity.xml / regression.xml
```
## Test classes
RegistrationTests (TC-001..011), LoginTests (TC-012..017), SearchTests (TC-021..030),
FareTests (TC-019, 031..039), BookingAndCancellationTests (TC-043..054),
SeatSelectionTests (40 seats and 30 sleeper berths on one page, booked seat unavailable for next user, Back buttons).
