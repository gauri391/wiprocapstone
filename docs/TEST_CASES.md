# Test Cases

Run all backend tests (no database needed, the repositories and the Workshop client are mocked):

```bash
cd auth-service && mvn test
cd ../workshop-service && mvn test
cd ../registration-service && mvn test
```

Paste the console output (BUILD SUCCESS, tests run) into `docs/screenshots/` as evidence for submission.

## Auth Service (8 tests)

| Class | Test | What it checks |
|---|---|---|
| AuthServiceTest | register_newEmail_createsStudentAndReturnsToken | New user is saved as STUDENT and gets a token |
| AuthServiceTest | register_existingEmail_throwsConflict | Duplicate email gives 409 |
| AuthServiceTest | login_correctCredentials_returnsTokenAndRole | **Successful login** |
| AuthServiceTest | login_wrongPassword_throwsUnauthorized | **Unsuccessful login** (wrong password) |
| AuthServiceTest | login_unknownEmail_throwsUnauthorized | **Unsuccessful login** (unknown email) |
| AuthControllerTest | login_success_returns200WithToken | Login API returns 200 and a token |
| AuthControllerTest | login_failure_returns401WithMessage | Login API returns 401 and a message |
| AuthControllerTest | register_invalidEmail_returns400 | **Validation** of the register form fields |

## Workshop Service (12 tests)

| Class | Test | What it checks |
|---|---|---|
| WorkshopServiceTest | create_savesWorkshopWithGivenFields | **Course (workshop) creation** |
| WorkshopServiceTest | getById_existing_returnsWorkshop | **Retrieval** by id |
| WorkshopServiceTest | getById_missing_throwsNotFound | 404 for unknown id |
| WorkshopServiceTest | search_usesKeywordForTitleAndCategory | Search by name or category |
| WorkshopServiceTest | update_existing_changesFields | Update |
| WorkshopServiceTest | delete_missing_throwsNotFound | Delete of unknown id gives 404 |
| WorkshopServiceTest | reserveSeat_whenSeatsLeft_returnsWorkshop | Seat can be taken |
| WorkshopServiceTest | reserveSeat_whenFull_throwsBadRequest | Full workshop gives 400 |
| WorkshopControllerTest | createWorkshop_validBody_returns201 | Create API |
| WorkshopControllerTest | createWorkshop_missingTitle_returns400 | **Validation** of workshop fields |
| WorkshopControllerTest | getAllWorkshops_returnsList | Retrieval API |
| WorkshopControllerTest | getWorkshopById_missing_returns404 | Error handling |

## Registration Service (10 tests)

| Class | Test | What it checks |
|---|---|---|
| RegistrationServiceTest | register_success_reservesSeatAndSavesRegistration | **Successful enrollment** (and the call to the Workshop Service) |
| RegistrationServiceTest | register_alreadyRegistered_throwsConflict | Duplicate registration gives 409 |
| RegistrationServiceTest | register_noSeatsLeft_throwsBadRequest | No seats gives 400 |
| RegistrationServiceTest | register_workshopNotFound_throwsNotFound | Workshop must exist (404) |
| RegistrationServiceTest | register_duplicateRaceOnSave_releasesSeat | Seat is given back if saving fails |
| RegistrationControllerTest | register_asStudent_returns201 | Register API |
| RegistrationControllerTest | register_duplicate_returns409 | Error handling |
| RegistrationControllerTest | register_asAdmin_returns403 | Only students can register |
| RegistrationControllerTest | getMyRegistrations_returnsList | "My Registrations" API |
| RegistrationControllerTest | getOtherStudentsRegistrations_returns403 | A student cannot read someone else's list |

## Frontend form validation (manual test cases)

| Screen | Input | Expected |
|---|---|---|
| Login | empty email / password | "Email is required", "Password is required" |
| Login | `abc` as email | "Enter a valid email address" |
| Login | wrong password | Red message: "Invalid email or password" |
| Register | password shorter than 6 characters | "Password must be at least 6 characters" |
| Register | confirm password different | "Passwords do not match" |
| Register | email already used | Red message: "This email is already registered" |
| Admin form | empty title / category / trainer / duration | Field errors shown, nothing is sent |
| Admin form | negative fee or seats, or decimal seats | Field errors shown |
| Workshop details | click Register twice | Second time shows "Already registered" |
| Workshop details | workshop with 0 seats | Button disabled: "No seats left" |
