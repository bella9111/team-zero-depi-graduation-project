# Team Zero - Selenium (Java)

Sites under test: Automation Exercise and BStackDemo.

## Setup
1. JDK 17 or newer, Google Chrome.
2. Test data lives in `src/test/resources/testdata.properties` (ignored by git). Copy `testdata.properties.example` to that name on a new machine and fill it in.
3. Run all tests with `mvn test`, or one class with `mvn -Dtest=automationexercise.AuthTests test`. In VS Code use the Testing view.

## Folder layout
`src/test/java/automationexercise` holds the Automation Exercise tests, `src/test/java/bstackdemo` holds the BStackDemo tests, `src/test/java/base` holds the shared helpers.

## Automation Exercise (26 official test cases + negatives)
| Class | Tests |
|---|---|
| AuthTests | TC01-TC05, NEG01-NEG04 |
| ContactAndSubscriptionTests | TC06, TC07, TC10, TC11, NEG05-NEG06 |
| ProductTests | TC08, TC09, TC18, TC19, TC21, TC22, NEG07-NEG09 |
| CartAndCheckoutTests | TC12-TC17, TC20, TC23, TC24, NEG10-NEG11 |
| ScrollTests | TC25, TC26 |

## BStackDemo
| Class | Tests |
|---|---|
| BStackAuthTests | BS-TC01 to BS-TC08 (sign in, all demo users, locked user, validation, logout) |
| BStackProductTests | BS-TC10 to BS-TC19 (listing, vendor filters, sorting, images), BS-BUG01 |
| BStackCartTests | BS-TC30 to BS-TC42 (add, quantity, remove, subtotal, empty cart, checkout rules) |
| BStackCheckoutTests | BS-TC50 to BS-TC57 (order flow, required fields, receipt, continue shopping) |
| BStackAccountPagesTests | BS-TC60 to BS-TC65 (orders, favourites, offers, protected pages) |

## Bug hunting
| Class | Focus |
|---|---|
| BugHuntTests | Automation Exercise: input validation, injection strings, direct URL access, mobile layout, images, session behaviour (BH01-BH23) |
| BStackBugHuntTests | BStackDemo: mobile layout, session, direct URL access, quantity limits, checkout validation (BSH01-BSH14) |

A failing test is either a locator that changed or a real defect. Reproduce it manually before logging a bug.
